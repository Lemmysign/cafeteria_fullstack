package Evercare_CafeteriaApp.DTO.OrderDtoPackage;

import Evercare_CafeteriaApp.DTO.OrderDtoPackage.OrderDTO;
import java.util.List;
import java.util.Objects; // Import for Objects.hash and Objects.equals

public class CustomerOrdersResponseDTO {
    private Long customerId;
    private String customerName;
    private boolean isLocked;
    private boolean isBlocked;
    private List<OrderDTO> pendingOrders;

    public CustomerOrdersResponseDTO() {
        // Default constructor
    }

    public CustomerOrdersResponseDTO(Long customerId, String customerName, boolean isLocked, boolean isBlocked, List<OrderDTO> pendingOrders) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.isLocked = isLocked;
        this.isBlocked = isBlocked;
        this.pendingOrders = pendingOrders;
    }

    // --- Getters and Setters ---

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void setLocked(boolean locked) {
        isLocked = locked;
    }

    public boolean isBlocked() {
        return isBlocked;
    }

    public void setBlocked(boolean blocked) {
        isBlocked = blocked;
    }

    public List<OrderDTO> getPendingOrders() {
        return pendingOrders;
    }

    public void setPendingOrders(List<OrderDTO> pendingOrders) {
        this.pendingOrders = pendingOrders;
    }

    // --- hashCode, equals, toString (Recommended for DTOs) ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CustomerOrdersResponseDTO that = (CustomerOrdersResponseDTO) o;
        return isLocked == that.isLocked &&
                isBlocked == that.isBlocked &&
                Objects.equals(customerId, that.customerId) &&
                Objects.equals(customerName, that.customerName) &&
                Objects.equals(pendingOrders, that.pendingOrders);
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerId, customerName, isLocked, isBlocked, pendingOrders);
    }

    @Override
    public String toString() {
        return "CustomerOrdersResponseDTO{" +
                "customerId=" + customerId +
                ", customerName='" + customerName + '\'' +
                ", isLocked=" + isLocked +
                ", isBlocked=" + isBlocked +
                ", pendingOrders=" + pendingOrders +
                '}';
    }
}