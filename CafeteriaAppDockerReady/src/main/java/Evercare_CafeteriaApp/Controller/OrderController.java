package Evercare_CafeteriaApp.Controller;

import Evercare_CafeteriaApp.DTO.OrderDtoPackage.CreateOrderRequest;
import Evercare_CafeteriaApp.DTO.OrderDtoPackage.OrderDTO;
import Evercare_CafeteriaApp.Exceptions.CustomerBlockedException;
import Evercare_CafeteriaApp.Exceptions.InsufficientFundsException;
import Evercare_CafeteriaApp.Exceptions.ResourceNotFoundException;
import Evercare_CafeteriaApp.Model.Order;
import Evercare_CafeteriaApp.Services.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    // @Autowired is redundant on constructor since Spring 4.3 if there's only one constructor
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Creates a new order for the authenticated customer.
     *
     * @param request The CreateOrderRequest DTO containing the order items.
     * @param servletRequest The HttpServletRequest to access the HttpSession for customer ID.
     * @return ResponseEntity indicating the success or failure of the order creation.
     */
    @PostMapping("/create")
    public ResponseEntity<?> createOrder(@RequestBody CreateOrderRequest request, HttpServletRequest servletRequest) {
        try {
            HttpSession session = servletRequest.getSession(false);
            if (session == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "You must be logged in to place an order"));
            }

            Long customerId = (Long) session.getAttribute("customerId");
            if (customerId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "You must be logged in to place an order"));
            }

            Order createdOrder = this.orderService.createOrder(customerId, request.getOrderItems());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("orderId", createdOrder.getOrderId());
            response.put("message", "Order placed successfully");

            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            System.err.println("ResourceNotFoundException: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (CustomerBlockedException e) {
            System.err.println("CustomerBlockedException: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", e.getMessage()));
        } catch (InsufficientFundsException e) {
            System.err.println("InsufficientFundsException: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            // Better error logging
            System.err.println("Exception Type: " + e.getClass().getSimpleName());
            System.err.println("Exception Message: " + e.getMessage());
            e.printStackTrace(); // This will show the full stack trace

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to create order: " +
                            (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName())));
        }
    }

    /**
     * Cancels an existing order for the authenticated customer.
     *
     * @param orderId The ID of the order to cancel.
     * @param servletRequest The HttpServletRequest to access the HttpSession for customer ID.
     * @return ResponseEntity indicating the success or failure of the order cancellation.
     */
    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long orderId, HttpServletRequest servletRequest) {
        try {
            HttpSession session = servletRequest.getSession(false);
            if (session == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "You must be logged in to cancel an order"));
            }

            Long customerId = (Long) session.getAttribute("customerId");
            if (customerId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "You must be logged in to cancel an order"));
            }

            Order cancelledOrder = this.orderService.cancelOrder(orderId, customerId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true); // Boolean.valueOf(true) is redundant
            response.put("orderId", cancelledOrder.getOrderId());
            response.put("message", "Order cancelled successfully");

            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            // Catch-all for any other unexpected errors
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to cancel order: " + e.getMessage()));
        }
    }

    /**
     * Retrieves all orders for the authenticated customer.
     *
     * @param servletRequest The HttpServletRequest to access the HttpSession for customer ID.
     * @return ResponseEntity with a list of OrderDTOs or an error message.
     */
    @GetMapping("/my-orders")
    public ResponseEntity<?> getMyOrders(HttpServletRequest servletRequest) {
        try {
            HttpSession session = servletRequest.getSession(false);
            if (session == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "You must be logged in to view your orders"));
            }

            Long customerId = (Long) session.getAttribute("customerId");
            if (customerId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "You must be logged in to view your orders"));
            }

            List<OrderDTO> orders = this.orderService.getCustomerOrders(customerId);

            return ResponseEntity.ok(orders);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            // Catch-all for any other unexpected errors
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to get orders: " + e.getMessage()));
        }
    }

    /**
     * Retrieves the total number of orders placed today.
     *
     * @return The total count of orders for the current day.
     */
    @GetMapping("/total-today")
    public Long getTotalOrdersToday() {
        return this.orderService.getTotalOrdersToday();
    }

    /**
     * Retrieves the total number of served orders for today.
     *
     * @return The total count of served orders for the current day.
     */
    @GetMapping("/served-total-today")
    public Long getTotalServedOrdersToday() {
        return this.orderService.getTotalServedOrdersToday();
    }
}