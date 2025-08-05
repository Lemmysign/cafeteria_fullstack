package Evercare_CafeteriaApp.Model;

import Evercare_CafeteriaApp.Model.Customer;
import Evercare_CafeteriaApp.Model.OrderItem;
import Evercare_CafeteriaApp.Model.OrderStatus;
import Evercare_CafeteriaApp.Model.Server;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    @ManyToOne
    @JoinColumn(name = "server_id")
    private Server server;
    @Column(nullable = false)
    private LocalDateTime orderDate;
    @OneToMany(mappedBy = "order", cascade = {CascadeType.ALL}, orphanRemoval = true)
    private Set<OrderItem> orderItems = new HashSet<>();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "order_status_id", nullable = false)
    private OrderStatus orderStatus;

    @Column(nullable = true)
    private LocalDateTime cancelledAt;
    @Column(nullable = true)
    private LocalDateTime servedAt;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    public Order() {}

    public Order(Long orderId, Customer customer, Server server, LocalDateTime orderDate, OrderStatus orderStatus, LocalDateTime cancelledAt, LocalDateTime servedAt, BigDecimal totalAmount, Set<OrderItem> orderItems) {
        this.orderId = orderId;
        this.customer = customer;
        this.server = server;
        this.orderDate = orderDate;
        this.orderStatus = orderStatus;
        this.cancelledAt = cancelledAt;
        this.servedAt = servedAt;
        this.totalAmount = totalAmount;
        this.orderItems = orderItems;
    }

    public void addOrderItem(OrderItem orderItem) {
        this.orderItems.add(orderItem);
        orderItem.setOrder(this);
    }

    public void removeOrderItem(OrderItem orderItem) {
        this.orderItems.remove(orderItem);
        orderItem.setOrder(null);
    }

    public Long getOrderId() {
        return this.orderId;
    }

    public Long getId() {
        return this.orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Customer getCustomer() {
        return this.customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Server getServer() {
        return this.server;
    }

    public void setServer(Server server) {
        this.server = server;
    }

    public LocalDateTime getOrderDate() {
        return this.orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public OrderStatus getOrderStatus() {
        return this.orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public BigDecimal getTotalAmount() {
        return this.totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Set<OrderItem> getOrderItems() {
        return this.orderItems;
    }

    public LocalDateTime getCancelledAt() {
        return this.cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public LocalDateTime getServedAt() {
        return this.servedAt;
    }

    public void setServedAt(LocalDateTime servedAt) {
        this.servedAt = servedAt;
    }

    public void setOrderItems(Set<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order)o;
        return (Objects.equals(this.orderId, order.orderId) &&
                Objects.equals(this.orderDate, order.orderDate));
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.orderId, this.orderDate);
    }

    @Override
    public String toString() {
        return "Order{orderId=" + this.orderId + ", customer=" + this.customer
                .getId() + ", serverId=" + (
                (this.server != null) ? this.server.getServerId() : null) + ", orderDate=" + this.orderDate + ", orderStatus=" + this.orderStatus + ", totalAmount=" + this.totalAmount + ", orderItems=" + this.orderItems
                .size() + "}";
    }

    public static class OrderBuilder {
        private Long orderId;
        private Customer customer;
        private Server server;
        private LocalDateTime orderDate;
        private OrderStatus orderStatus;
        private LocalDateTime cancelledAt;
        private LocalDateTime servedAt;
        private BigDecimal totalAmount;
        private Set<OrderItem> orderItems = new HashSet<>();

        public OrderBuilder orderId(Long orderId) {
            this.orderId = orderId;
            return this;
        }

        public OrderBuilder customer(Customer customer) {
            this.customer = customer;
            return this;
        }

        public OrderBuilder server(Server server) {
            this.server = server;
            return this;
        }

        public OrderBuilder orderDate(LocalDateTime orderDate) {
            this.orderDate = orderDate;
            return this;
        }

        public OrderBuilder orderStatus(OrderStatus orderStatus) {
            this.orderStatus = orderStatus;
            return this;
        }

        public OrderBuilder cancelledAt(LocalDateTime cancelledAt) {
            this.cancelledAt = cancelledAt;
            return this;
        }

        public OrderBuilder servedAt(LocalDateTime servedAt) {
            this.servedAt = servedAt;
            return this;
        }

        public OrderBuilder totalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
            return this;
        }

        public OrderBuilder orderItems(Set<OrderItem> orderItems) {
            this.orderItems = orderItems;
            return this;
        }

        public Order build() {
            return new Order(this.orderId, this.customer, this.server, this.orderDate, this.orderStatus, this.cancelledAt, this.servedAt, this.totalAmount, this.orderItems);
        }
    }
}