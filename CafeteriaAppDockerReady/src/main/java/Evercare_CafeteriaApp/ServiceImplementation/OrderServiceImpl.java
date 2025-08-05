package Evercare_CafeteriaApp.ServiceImplementation;

import Evercare_CafeteriaApp.DTO.OrderDtoPackage.OrderDTO;
import Evercare_CafeteriaApp.DTO.OrderDtoPackage.OrderItemDTO;
import Evercare_CafeteriaApp.Exceptions.CustomerBlockedException;
import Evercare_CafeteriaApp.Exceptions.InsufficientFundsException;
import Evercare_CafeteriaApp.Exceptions.ResourceNotFoundException;
import Evercare_CafeteriaApp.Model.Customer;
import Evercare_CafeteriaApp.Model.MenuItem;
import Evercare_CafeteriaApp.Model.Order;
import Evercare_CafeteriaApp.Model.OrderItem;
import Evercare_CafeteriaApp.Model.OrderStatus;
import Evercare_CafeteriaApp.Repository.CustomerRepoPackage.CustomerRepository;
import Evercare_CafeteriaApp.Repository.MenuRepoPackage.MenuItemRepository;
import Evercare_CafeteriaApp.Repository.OrderRepoPackage.OrderItemRepository;
import Evercare_CafeteriaApp.Repository.OrderRepoPackage.OrderRepository;
import Evercare_CafeteriaApp.Repository.OrderRepoPackage.OrderStatusRepository;
import Evercare_CafeteriaApp.Services.OrderService;
import jakarta.persistence.OptimisticLockException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final MenuItemRepository menuItemRepository;
    private final OrderStatusRepository orderStatusRepository;
    private final OrderItemRepository orderItemRepository;
    private final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository,
                            CustomerRepository customerRepository,
                            MenuItemRepository menuItemRepository,
                            OrderStatusRepository orderStatusRepository,
                            OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.menuItemRepository = menuItemRepository;
        this.orderStatusRepository = orderStatusRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional
    public Order createOrder(Long customerId, List<OrderItemDTO> orderItemDTOs) {
        int maxAttempts = 3;
        int attempt = 0;

        while (true) {
            try {
                return attemptToCreateOrder(customerId, orderItemDTOs);
            } catch (OptimisticLockException e) {
                if (++attempt >= maxAttempts) {
                    throw new IllegalStateException("Unable to place order due to concurrent activity. Please try again.");
                }
            }
        }
    }

    @Transactional
    public Order attemptToCreateOrder(Long customerId, List<OrderItemDTO> orderItemDTOs) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

        if (customer.isBlocked()) {
            throw new CustomerBlockedException("Customer is blocked and cannot place orders");
        }

        OrderStatus pendingStatus = orderStatusRepository.findByStatusType("PENDING")
                .orElseThrow(() -> new ResourceNotFoundException("Pending order status not found"));

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Get all menu items in batch
        List<Long> itemIds = orderItemDTOs.stream()
                .map(OrderItemDTO::getMenuItemId)
                .collect(Collectors.toList());

        List<MenuItem> menuItems = menuItemRepository.findAllById(itemIds);

        Map<Long, MenuItem> menuItemMap = menuItems.stream()
                .collect(Collectors.toMap(MenuItem::getId, Function.identity()));

        for (OrderItemDTO itemDTO : orderItemDTOs) {
            MenuItem menuItem = menuItemMap.get(itemDTO.getMenuItemId());

            if (menuItem == null) {
                throw new ResourceNotFoundException("Menu item not found with id: " + itemDTO.getMenuItemId());
            }

            if (!menuItem.isAvailable()) {
                throw new IllegalArgumentException("Menu item is not available: " + menuItem.getName());
            }

            BigDecimal itemSubtotal = menuItem.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity()));
            totalAmount = totalAmount.add(itemSubtotal);
        }

        // Check if customer has sufficient funds
        if (customer.getBalance() == null || customer.getBalance().compareTo(totalAmount) < 0) {
            throw new InsufficientFundsException("Insufficient funds for this order");
        }

        // Deduct amount from customer balance
        customer.setBalance(customer.getBalance().subtract(totalAmount));
        customerRepository.save(customer);

        logger.info("Customer ID: {} - Balance deducted for order. New balance: {}", customerId, customer.getBalance());

        // Create order
        Order order = new Order.OrderBuilder()
                .customer(customer)
                .orderDate(LocalDateTime.now())
                .orderStatus(pendingStatus)
                .totalAmount(totalAmount)
                .build();

        // Save order first
        order = orderRepository.save(order);

        // Create order items without adding to Set initially
        List<OrderItem> orderItemsList = new ArrayList<>();
        for (OrderItemDTO itemDTO : orderItemDTOs) {
            MenuItem menuItem = menuItemMap.get(itemDTO.getMenuItemId());

            OrderItem orderItem = new OrderItem.OrderItemBuilder()
                    .quantity(itemDTO.getQuantity())
                    .unitPrice(menuItem.getPrice())
                    .subtotal(menuItem.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())))
                    .time(LocalDateTime.now())
                    .order(order)
                    .menuItem(menuItem)
                    .build();

            orderItemsList.add(orderItem);
        }

        // Save all order items in batch
        List<OrderItem> savedOrderItems = orderItemRepository.saveAll(orderItemsList);

        // Convert to Set after saving to avoid concurrent modification
        Set<OrderItem> orderItemsSet = new HashSet<>(savedOrderItems);
        order.setOrderItems(orderItemsSet);

        return order;
    }

    public BigDecimal calculatePendingOrdersAmount(Customer customer) {
        OrderStatus pendingStatus = orderStatusRepository.findByStatusType("PENDING")
                .orElseThrow(() -> new ResourceNotFoundException("Pending order status not found"));

        List<Order> pendingOrders = orderRepository.findByCustomerAndOrderStatus(customer, pendingStatus);

        return pendingOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public Order cancelOrder(Long orderId, Long customerId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        // Verify order belongs to customer
        if (!order.getCustomer().getId().equals(customerId)) {
            throw new IllegalArgumentException("Order does not belong to this customer");
        }

        // Check if order can be cancelled
        if (!"PENDING".equals(order.getOrderStatus().getStatusType())) {
            throw new IllegalArgumentException("Only pending orders can be canceled");
        }

        // Get cancelled status
        OrderStatus cancelledStatus = orderStatusRepository.findByStatusType("CANCELLED")
                .orElseThrow(() -> new ResourceNotFoundException("Cancelled order status not found"));

        // Refund customer
        Customer customer = order.getCustomer();
        BigDecimal refundAmount = order.getTotalAmount();
        BigDecimal newBalance = customer.getBalance().add(refundAmount);
        customer.setBalance(newBalance);
        customerRepository.save(customer);

        // Update order status
        order.setOrderStatus(cancelledStatus);
        order.setCancelledAt(LocalDateTime.now());

        return orderRepository.save(order);
    }

    @Transactional
    public List<OrderDTO> getCustomerOrders(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

        List<Order> orders = orderRepository.findByCustomerOrderByOrderDateDesc(customer);

        return orders.stream()
                .map(this::convertToOrderDTO)
                .collect(Collectors.toList());
    }

    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void cleanupCancelledOrders() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(7L);

        OrderStatus cancelledStatus = orderStatusRepository.findByStatusType("CANCELLED")
                .orElseThrow(() -> new ResourceNotFoundException("Cancelled order status not found"));

        List<Order> oldCancelledOrders = orderRepository.findByCancelledAtBeforeAndOrderStatus(cutoffDate, cancelledStatus);

        if (!oldCancelledOrders.isEmpty()) {
            orderRepository.deleteAll(oldCancelledOrders);
            logger.info("Deleted {} cancelled orders older than 7 days", oldCancelledOrders.size());
        }
    }

    public Long getTotalOrdersToday() {
        return orderRepository.getTotalOrdersToday();
    }

    public Long getTotalServedOrdersToday() {
        return orderRepository.getTotalServedOrdersToday();
    }

    public OrderDTO convertToOrderDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setOrderId(order.getOrderId());
        dto.setOrderDate(order.getOrderDate());
        dto.setStatus(order.getOrderStatus().getStatusType());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setCancelledAt(order.getCancelledAt());
        dto.setServedAt(order.getServedAt());

        List<OrderItemDTO> itemDTOs = order.getOrderItems().stream()
                .map(item -> {
                    OrderItemDTO itemDTO = new OrderItemDTO();
                    itemDTO.setId(item.getId());
                    itemDTO.setMenuItemId(item.getMenuItem().getId());
                    itemDTO.setMenuItemName(item.getMenuItem().getName());
                    itemDTO.setQuantity(item.getQuantity());
                    itemDTO.setUnitPrice(item.getUnitPrice());
                    itemDTO.setSubtotal(item.getSubtotal());
                    itemDTO.setTime(item.getTime());
                    return itemDTO;
                })
                .collect(Collectors.toList());

        dto.setOrderItems(itemDTOs);

        return dto;
    }
}
