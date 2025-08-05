package Evercare_CafeteriaApp.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;

@Entity
@Table(name = "order_status")
public class OrderStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String statusType;

    public OrderStatus() {}

    public OrderStatus(Long id, String statusType) {
        this.id = id;
        this.statusType = statusType;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStatusType() {
        return this.statusType;
    }

    public void setStatusType(String statusType) {
        this.statusType = statusType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderStatus that = (OrderStatus)o;
        return (Objects.equals(this.id, that.id) &&
                Objects.equals(this.statusType, that.statusType));
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.statusType);
    }

    @Override
    public String toString() {
        return "OrderStatus{id=" + this.id + ", statusType='" + this.statusType + "'}";
    }

    // --- Inner Static Class for OrderStatusBuilder ---
    public static class OrderStatusBuilder {
        private Long id;
        private String statusType;

        public OrderStatusBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public OrderStatusBuilder statusType(String statusType) {
            this.statusType = statusType;
            return this;
        }

        public OrderStatus build() {
            return new OrderStatus(this.id, this.statusType);
        }
    }
}