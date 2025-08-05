package Evercare_CafeteriaApp.Controller;

import Evercare_CafeteriaApp.DTO.OrderDtoPackage.CustomerOrdersResponseDTO;
import Evercare_CafeteriaApp.DTO.OrderDtoPackage.OrderDTO;
import Evercare_CafeteriaApp.Exceptions.CustomerBlockedException;
import Evercare_CafeteriaApp.Exceptions.ResourceNotFoundException;
import Evercare_CafeteriaApp.Model.Customer;
import Evercare_CafeteriaApp.Model.Server;
import Evercare_CafeteriaApp.Repository.CustomerRepoPackage.CustomerRepository;
import Evercare_CafeteriaApp.Repository.OrderRepoPackage.OrderRepository;
import Evercare_CafeteriaApp.Repository.OrderRepoPackage.OrderStatusRepository;
import Evercare_CafeteriaApp.ServiceImplementation.OrderServiceImpl;
import Evercare_CafeteriaApp.Services.ServerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/servers")
public class ServerRestController {

    private final ServerService serverService;
    private final CustomerRepository customerRepository;
    private final OrderStatusRepository orderStatusRepository;
    private final OrderRepository orderRepository;
    private OrderServiceImpl orderService;

    public ServerRestController(ServerService serverService, CustomerRepository customerRepository,
                                OrderStatusRepository orderStatusRepository, OrderRepository orderRepository) {
        this.serverService = serverService;
        this.customerRepository = customerRepository;
        this.orderStatusRepository = orderStatusRepository;
        this.orderRepository = orderRepository;
    }

    public void setOrderService(OrderServiceImpl orderService) {
        this.orderService = orderService;
    }

    /**
     * Helper method to check if server is authenticated
     * @param request HttpServletRequest to check session
     * @return true if authenticated, false otherwise
     */
    private boolean isAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("serverEmail") != null;
    }

    /**
     * Helper method to get authenticated server from session
     * @param request HttpServletRequest to get session
     * @return Server object if authenticated
     * @throws ResponseStatusException if not authenticated
     */
    private Server getAuthenticatedServer(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("serverEmail") == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required. Please login first.");
        }

        String email = (String) session.getAttribute("serverEmail");
        try {
            return this.serverService.findByEmail(email);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid session. Please login again.");
        }
    }

    /**
     * Handles server login.
     * Invalidates any old session and creates a new one, storing server ID and email.
     */
    @PostMapping("/serverLogin")
    public ResponseEntity<Map<String, Object>> login(@RequestParam String email, @RequestParam String password, HttpServletRequest request) {
        try {
            // Invalidate any old session for security
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            Server server = this.serverService.login(email, password);

            // Create a new session and store server details
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute("serverId", server.getServerId());
            newSession.setAttribute("serverEmail", server.getServerEmail());

            // Prepare response map
            Map<String, Object> response = new HashMap<>();
            response.put("name", server.getServerName());
            response.put("id", server.getServerId());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Handles server logout.
     * Invalidates the current session and clears the JSESSIONID cookie.
     */
    @PostMapping("/serverLogout")
    public ResponseEntity<String> logout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        response.setHeader("Set-Cookie", "JSESSIONID=; Path=/; HttpOnly; Max-Age=0");
        return ResponseEntity.ok("Logged out successfully.");
    }

    /**
     * Retrieves the current logged-in server's details.
     * REQUIRES AUTHENTICATION
     */
    @GetMapping("/serverDetails")
    public ResponseEntity<?> getCurrentServer(HttpServletRequest request) {
        try {
            Server server = getAuthenticatedServer(request);

            Map<String, Object> response = new HashMap<>();
            response.put("id", server.getServerId());
            response.put("name", server.getServerName());
            response.put("email", server.getServerEmail());

            return ResponseEntity.ok(response);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Retrieves all pending orders for a specific customer.
     * REQUIRES AUTHENTICATION - Only authenticated servers can view customer orders
     */
    @GetMapping("/customer/{customerId}/orders")
    public ResponseEntity<?> getCustomerPendingOrders(@PathVariable Long customerId, HttpServletRequest request) {
        try {
            // CHECK AUTHENTICATION FIRST
            Server authenticatedServer = getAuthenticatedServer(request);

            Customer customer = this.customerRepository.findById(customerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

            List<OrderDTO> pendingOrders = this.serverService.getCustomerPendingOrders(customerId);

            CustomerOrdersResponseDTO response = new CustomerOrdersResponseDTO(
                    customer.getId(),
                    customer.getName(),
                    customer.isLocked(),
                    customer.isBlocked(),
                    pendingOrders
            );

            return ResponseEntity.ok(response);
        } catch (ResponseStatusException e) {
            // This handles the authentication error
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("error", e.getReason()));
        } catch (ResourceNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (CustomerBlockedException e) {
            Customer customer = this.customerRepository.findById(customerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

            CustomerOrdersResponseDTO response = new CustomerOrdersResponseDTO(
                    customer.getId(),
                    customer.getName(),
                    customer.isLocked(),
                    customer.isBlocked(),
                    List.of()
            );

            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error retrieving customer orders", e);
        }
    }

    /**
     * Marks a specific customer order as "served".
     * REQUIRES AUTHENTICATION - Only authenticated servers can serve orders
     */
    @PutMapping("/customer/{customerId}/orders/{orderId}/serve")
    public ResponseEntity<?> serveCustomerOrder(@PathVariable Long customerId, @PathVariable Long orderId, HttpServletRequest request) {
        try {
            // CHECK AUTHENTICATION FIRST
            Server authenticatedServer = getAuthenticatedServer(request);

            OrderDTO servedOrder = this.serverService.serveCustomerOrder(orderId, customerId);
            return ResponseEntity.ok(servedOrder);
        } catch (ResponseStatusException e) {
            // This handles the authentication error
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("error", e.getReason()));
        } catch (ResourceNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (CustomerBlockedException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error serving customer order", e);
        }
    }

    public OrderStatusRepository getOrderStatusRepository() {
        return this.orderStatusRepository;
    }

    public OrderRepository getOrderRepository() {
        return this.orderRepository;
    }
}