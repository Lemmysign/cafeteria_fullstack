package Evercare_CafeteriaApp.Model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    private LocalDateTime time;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne
    @JoinColumn(name = "menu_item_id", nullable = false)
    private MenuItem menuItem;

    public OrderItem() {}

    public OrderItem(Long id, int quantity, BigDecimal unitPrice, BigDecimal subtotal,
                     LocalDateTime time, Order order, MenuItem menuItem) {
        this.id = id;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
        this.time = time;
        this.order = order;
        this.menuItem = menuItem;
    }

    private OrderItem(OrderItemBuilder builder) {
        this.id = builder.id;
        this.quantity = builder.quantity;
        this.unitPrice = builder.unitPrice;
        this.subtotal = builder.subtotal;
        this.time = builder.time;
        this.order = builder.order;
        this.menuItem = builder.menuItem;
    }

    // --- Getters and Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public LocalDateTime getTime() { return time; }
    public void setTime(LocalDateTime time) { this.time = time; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public MenuItem getMenuItem() { return menuItem; }
    public void setMenuItem(MenuItem menuItem) { this.menuItem = menuItem; }

    // --- equals and hashCode based only on id ---
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderItem orderItem = (OrderItem) o;
        return Objects.equals(id, orderItem.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // --- toString ---
    @Override
    public String toString() {
        return "OrderItem{" +
                "id=" + id +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", subtotal=" + subtotal +
                ", time=" + time +
                ", orderId=" + (order != null ? order.getOrderId() : "null") +
                ", menuItemId=" + (menuItem != null ? menuItem.getId() : "null") +
                '}';
    }

    // --- Static Builder Class ---
    public static class OrderItemBuilder {
        private Long id;
        private int quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;
        private LocalDateTime time;
        private Order order;
        private MenuItem menuItem;

        public OrderItemBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public OrderItemBuilder quantity(int quantity) {
            this.quantity = quantity;
            return this;
        }

        public OrderItemBuilder unitPrice(BigDecimal unitPrice) {
            this.unitPrice = unitPrice;
            return this;
        }

        public OrderItemBuilder subtotal(BigDecimal subtotal) {
            this.subtotal = subtotal;
            return this;
        }

        public OrderItemBuilder time(LocalDateTime time) {
            this.time = time;
            return this;
        }

        public OrderItemBuilder order(Order order) {
            this.order = order;
            return this;
        }

        public OrderItemBuilder menuItem(MenuItem menuItem) {
            this.menuItem = menuItem;
            return this;
        }

        public OrderItem build() {
            if (this.subtotal == null && this.unitPrice != null) {
                this.subtotal = this.unitPrice.multiply(BigDecimal.valueOf(this.quantity));
            }
            if (this.time == null) {
                this.time = LocalDateTime.now();
            }
            return new OrderItem(this);
        }
    }
}
