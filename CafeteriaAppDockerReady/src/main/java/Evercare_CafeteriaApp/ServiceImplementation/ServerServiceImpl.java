package Evercare_CafeteriaApp.ServiceImplementation;

import Evercare_CafeteriaApp.DTO.OrderDtoPackage.OrderDTO;
import Evercare_CafeteriaApp.DTO.ServerDtoPackage.DisplayServerNameIdDTO;
import Evercare_CafeteriaApp.Exceptions.CustomerBlockedException;
import Evercare_CafeteriaApp.Exceptions.ResourceNotFoundException;
import Evercare_CafeteriaApp.Mapper.CustomerMapper;
import Evercare_CafeteriaApp.Mapper.ServerMapper;
import Evercare_CafeteriaApp.Model.Customer;
import Evercare_CafeteriaApp.Model.Order;
import Evercare_CafeteriaApp.Model.OrderStatus;
import Evercare_CafeteriaApp.Model.Role;
import Evercare_CafeteriaApp.Model.Server;
import Evercare_CafeteriaApp.Repository.CustomerRepoPackage.CustomerRepository;
import Evercare_CafeteriaApp.Repository.OrderRepoPackage.OrderRepository;
import Evercare_CafeteriaApp.Repository.OrderRepoPackage.OrderStatusRepository;
import Evercare_CafeteriaApp.Repository.RoleRepository;
import Evercare_CafeteriaApp.Repository.ServiceRepoPackage.ServerRepository;
import Evercare_CafeteriaApp.ServiceImplementation.OrderServiceImpl;
import Evercare_CafeteriaApp.Services.ServerService;
import Evercare_CafeteriaApp.Services.EmailService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ServerServiceImpl implements ServerService {

    private final ServerRepository serverRepository;
    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;
    private final ServerMapper serverMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final OrderStatusRepository orderStatusRepository;
    private final OrderRepository orderRepository;
    private final OrderServiceImpl orderService;
    private final EmailService emailService;
    private final Logger logger = LoggerFactory.getLogger(ServerServiceImpl.class);

    @Autowired
    public ServerServiceImpl(ServerRepository serverRepository, CustomerRepository customerRepository,
                             CustomerMapper customerMapper, ServerMapper serverMapper, PasswordEncoder passwordEncoder,
                             RoleRepository roleRepository, OrderStatusRepository orderStatusRepository,
                             OrderRepository orderRepository, OrderServiceImpl orderService, EmailService emailService) {
        this.serverRepository = serverRepository;
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
        this.serverMapper = serverMapper;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.orderStatusRepository = orderStatusRepository;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
        this.emailService = emailService;
    }

    public Server login(String email, String password) {
        Server server = this.serverRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new RuntimeException("Invalid email or password!"));

        Role serverRole = this.roleRepository.findByRoleName("SERVER").orElseThrow(() -> new RuntimeException("Default role SERVER not found!"));

        if (!server.getServerPassword().startsWith("$2a$")) {
            if (server.getServerPassword().equals(password)) {
                server.setServerPassword(this.passwordEncoder.encode(password));
                this.serverRepository.save(server);
            } else {
                throw new SecurityException("Invalid email or password!");
            }
        }

        if (!this.passwordEncoder.matches(password, server.getServerPassword())) {
            if (server.getServerPassword().equals(password)) {
                server.setServerPassword(this.passwordEncoder.encode(password));
                this.serverRepository.save(server);
            } else {
                throw new RuntimeException("Invalid email or password!");
            }
        }

        if (Boolean.TRUE.equals(Boolean.valueOf(server.isServerBlocked()))) {
            throw new RuntimeException("Account is Blocked. Please contact support.");
        }
        this.serverMapper.toDTO(server);
        return server;
    }

    public void logout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public DisplayServerNameIdDTO getCustomerBasicInfoByEmail(String email) {
        Server server = this.serverRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new RuntimeException("Server not found"));
        return new DisplayServerNameIdDTO(server.getServerName(), server.getServerId());
    }

    public Server findByEmail(String email) {
        return this.serverRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RuntimeException("Server not found"));
    }

    @Transactional
    public List<OrderDTO> getCustomerPendingOrders(Long customerId) {
        Customer customer = this.customerRepository.findById(customerId).orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

        OrderStatus pendingStatus = this.orderStatusRepository.findByStatusType("PENDING").orElseThrow(() -> new ResourceNotFoundException("Pending order status not found"));

        List<Order> pendingOrders = this.orderRepository.findByCustomerAndOrderStatusWithItems(customer, pendingStatus);

        Objects.requireNonNull(this.orderService);
        return pendingOrders.stream().map(this.orderService::convertToOrderDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderDTO serveCustomerOrder(Long orderId, Long customerId) {
        Customer customer = this.customerRepository.findById(customerId).orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

        if (customer.isLocked()) {
            throw new CustomerBlockedException("Customer account is locked and cannot be served");
        }

        if (customer.isBlocked()) {
            throw new CustomerBlockedException("Customer account is blocked and cannot be served");
        }

        Order order = this.orderRepository.findByOrderIdAndCustomerId(orderId, customerId).orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId + " for customer id: " + customerId));

        if (!"PENDING".equals(order.getOrderStatus().getStatusType())) {
            throw new IllegalArgumentException("Only pending orders can be served. Current status: " + order.getOrderStatus().getStatusType());
        }

        OrderStatus servedStatus = this.orderStatusRepository.findByStatusType("SERVED").orElseThrow(() -> new ResourceNotFoundException("Served order status not found"));

        order.setOrderStatus(servedStatus);
        order.setServedAt(LocalDateTime.now());

        customer.setLastActionTime(LocalDateTime.now());
        this.customerRepository.save(customer);

        order = this.orderRepository.save(order);

        this.logger.info("Order ID: {} for Customer ID: {} has been served", orderId, customerId);

        // Send email notification to customer
        try {
            this.emailService.sendOrderServedNotification(customer.getEmail(), orderId, customer.getName());
            this.logger.info("Order served notification email sent to customer: {}", customer.getEmail());
        } catch (Exception e) {
            this.logger.error("Failed to send order served notification email to customer: {} for order: {}",
                    customer.getEmail(), orderId, e);
            // Don't throw the exception - email failure shouldn't break the order serving process
        }

        return this.orderService.convertToOrderDTO(order);
    }

    public CustomerRepository getCustomerRepository() {
        return this.customerRepository;
    }

    public CustomerMapper getCustomerMapper() {
        return this.customerMapper;
    }

    public OrderServiceImpl getOrderService() {
        return this.orderService;
    }
}