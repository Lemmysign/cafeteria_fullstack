package Evercare_CafeteriaApp.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects; // Added for equals/hashCode/toString

// Import other model classes
import Evercare_CafeteriaApp.Model.Customer;
import Evercare_CafeteriaApp.Model.TransactionType;
import Evercare_CafeteriaApp.Model.PaymentStatus; // Explicitly import the standalone PaymentStatus enum

@Entity
@Table(name = "payment_transactions")
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column
    private BigDecimal feeAmount;

    @Column
    private BigDecimal totalAmount;

    @Column(nullable = false)
    private String reference;

    @Column(nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime completedAt;

    // --- Constructors ---

    public PaymentTransaction() {
        // Default constructor for JPA
    }

    public PaymentTransaction(Customer customer, TransactionType transactionType,
                              BigDecimal amount, BigDecimal feeAmount, BigDecimal totalAmount,
                              String reference, String email, PaymentStatus status) {
        this.customer = customer;
        this.transactionType = transactionType;
        this.amount = amount;
        this.feeAmount = feeAmount;
        this.totalAmount = totalAmount;
        this.reference = reference;
        this.email = email;
        this.status = status;
        this.createdAt = LocalDateTime.now(); // Set creation time upon construction
    }

    // --- Getters and Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getFeeAmount() {
        return feeAmount;
    }

    public void setFeeAmount(BigDecimal feeAmount) {
        this.feeAmount = feeAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    // --- equals(), hashCode(), toString() ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PaymentTransaction that = (PaymentTransaction) o;
        return Objects.equals(id, that.id); // For entities, typically compare by ID
    }

    @Override
    public int hashCode() {
        return Objects.hash(id); // For entities, typically hash by ID
    }

    @Override
    public String toString() {
        return "PaymentTransaction{" +
                "id=" + id +
                ", customerId=" + (customer != null ? customer.getId() : "null") +
                ", transactionType=" + transactionType +
                ", amount=" + amount +
                ", feeAmount=" + feeAmount +
                ", totalAmount=" + totalAmount +
                ", reference='" + reference + '\'' +
                ", email='" + email + '\'' +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", completedAt=" + completedAt +
                '}';
    }
}