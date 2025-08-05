package Evercare_CafeteriaApp.DTO.OrderDtoPackage;

import Evercare_CafeteriaApp.DTO.OrderDtoPackage.OrderItemDTO;
import java.util.List;
import java.util.Objects; // Import for Objects.hash and Objects.equals

public class CreateOrderRequest {
    private Long customerId;
    private List<OrderItemDTO> orderItems;

    public CreateOrderRequest() {
        // Default constructor
    }

    public CreateOrderRequest(Long customerId, List<OrderItemDTO> orderItems) {
        this.customerId = customerId;
        this.orderItems = orderItems;
    }

    // --- Getters and Setters ---

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public List<OrderItemDTO> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItemDTO> orderItems) {
        this.orderItems = orderItems;
    }

    // --- hashCode, equals, toString (Recommended for DTOs) ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CreateOrderRequest that = (CreateOrderRequest) o;
        return Objects.equals(customerId, that.customerId) &&
                Objects.equals(orderItems, that.orderItems);
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerId, orderItems);
    }

    @Override
    public String toString() {
        return "CreateOrderRequest{" +
                "customerId=" + customerId +
                ", orderItems=" + orderItems +
                '}';
    }
}