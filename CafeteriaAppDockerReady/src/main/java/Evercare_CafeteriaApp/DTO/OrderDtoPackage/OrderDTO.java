package Evercare_CafeteriaApp.DTO.OrderDtoPackage;

import Evercare_CafeteriaApp.DTO.OrderDtoPackage.OrderItemDTO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects; // Import for Objects.hash and Objects.equals

public class OrderDTO {
    private Long orderId;
    private LocalDateTime orderDate;
    private String status;
    private BigDecimal totalAmount;
    private LocalDateTime cancelledAt;
    private LocalDateTime servedAt;
    private List<OrderItemDTO> orderItems;

    public OrderDTO() {
        // Default constructor
    }

    public OrderDTO(Long orderId, LocalDateTime orderDate, String status, BigDecimal totalAmount,
                    LocalDateTime cancelledAt, LocalDateTime servedAt, List<OrderItemDTO> orderItems) {
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.status = status;
        this.totalAmount = totalAmount;
        this.cancelledAt = cancelledAt;
        this.servedAt = servedAt;
        this.orderItems = orderItems;
    }

    // --- Getters and Setters ---

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public LocalDateTime getServedAt() {
        return servedAt;
    }

    public void setServedAt(LocalDateTime servedAt) {
        this.servedAt = servedAt;
    }

    public List<OrderItemDTO> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItemDTO> orderItems) {
        this.orderItems = orderItems;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderDTO orderDTO = (OrderDTO) o;
        return Objects.equals(orderId, orderDTO.orderId) &&
                Objects.equals(orderDate, orderDTO.orderDate) &&
                Objects.equals(status, orderDTO.status) &&
                Objects.equals(totalAmount, orderDTO.totalAmount) &&
                Objects.equals(cancelledAt, orderDTO.cancelledAt) &&
                Objects.equals(servedAt, orderDTO.servedAt) &&
                Objects.equals(orderItems, orderDTO.orderItems);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, orderDate, status, totalAmount, cancelledAt, servedAt, orderItems);
    }

    @Override
    public String toString() {
        return "OrderDTO{" +
                "orderId=" + orderId +
                ", orderDate=" + orderDate +
                ", status='" + status + '\'' +
                ", totalAmount=" + totalAmount +
                ", cancelledAt=" + cancelledAt +
                ", servedAt=" + servedAt +
                ", orderItems=" + orderItems +
                '}';
    }
}