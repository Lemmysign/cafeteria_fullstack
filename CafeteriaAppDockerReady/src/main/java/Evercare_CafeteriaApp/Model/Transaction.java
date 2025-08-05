package Evercare_CafeteriaApp.Model;

import Evercare_CafeteriaApp.Model.Customer;
import Evercare_CafeteriaApp.Model.PaymentMethod;
import Evercare_CafeteriaApp.Model.TransactionStatus;
import Evercare_CafeteriaApp.Model.TransactionType;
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
import java.util.Objects;

@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long transactionId;
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType;
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus transactionStatus;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;
    @Column(nullable = false)
    private boolean refundStatus;
    @Column(nullable = false)
    private boolean balanceUpdated;
    @Column(nullable = false)
    private LocalDateTime transactionDate;

    public Transaction() {}

    public Transaction(Long transactionId, TransactionType transactionType, BigDecimal amount, LocalDateTime transactionDate, boolean refundStatus, String description, TransactionStatus transactionStatus, PaymentMethod paymentMethod, Customer customer, boolean balanceUpdated) {
        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.transactionDate = (transactionDate != null) ? transactionDate : LocalDateTime.now();
        this.refundStatus = refundStatus;
        this.description = description;
        this.transactionStatus = transactionStatus;
        this.paymentMethod = paymentMethod;
        this.customer = customer;
        this.balanceUpdated = balanceUpdated;
    }

    public Long getTransactionId() {
        return this.transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public TransactionType getTransactionType() {
        return this.transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getTransactionDate() {
        return this.transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }

    public boolean isRefundStatus() {
        return this.refundStatus;
    }

    public void setRefundStatus(boolean refundStatus) {
        this.refundStatus = refundStatus;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Customer getCustomer() {
        return this.customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public TransactionStatus getTransactionStatus() {
        return this.transactionStatus;
    }

    public void setTransactionStatus(TransactionStatus transactionStatus) {
        this.transactionStatus = transactionStatus;
    }

    public PaymentMethod getPaymentMethod() {
        return this.paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public boolean isBalanceUpdated() {
        return this.balanceUpdated;
    }

    public void setBalanceUpdated(boolean balanceUpdated) {
        this.balanceUpdated = balanceUpdated;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return (this.refundStatus == that.refundStatus && this.balanceUpdated == that.balanceUpdated &&
                Objects.equals(this.transactionId, that.transactionId) && this.transactionType == that.transactionType &&
                Objects.equals(this.amount, that.amount) &&
                Objects.equals(this.transactionDate, that.transactionDate) && this.transactionStatus == that.transactionStatus && this.paymentMethod == that.paymentMethod &&
                Objects.equals(this.description, that.description) &&
                Objects.equals(this.customer, that.customer));
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.transactionId, this.transactionType, this.amount, this.transactionDate, this.transactionStatus, this.paymentMethod,
                Boolean.valueOf(this.refundStatus), Boolean.valueOf(this.balanceUpdated), this.description, this.customer);
    }

    @Override
    public String toString() {
        return "Transaction{transactionId=" + this.transactionId + ", transactionType=" + this.transactionType + ", amount=" + this.amount + ", transactionStatus=" + this.transactionStatus + ", paymentMethod=" + this.paymentMethod + ", transactionDate=" + this.transactionDate + ", refundStatus=" + this.refundStatus + ", balanceUpdated=" + this.balanceUpdated + ", description='" + this.description + "', customer=" + this.customer + "}";
    }

    public static class TransactionBuilder {
        private Long id;
        private TransactionType transactionType;
        private BigDecimal amount;
        private LocalDateTime transactionDate = LocalDateTime.now();
        private boolean refundStatus = false;
        private String description;
        private TransactionStatus transactionStatus;
        private PaymentMethod paymentMethod;
        private Customer customer;
        private boolean balanceUpdated = false;

        public TransactionBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public TransactionBuilder type(TransactionType transactionType) {
            this.transactionType = transactionType;
            return this;
        }

        public TransactionBuilder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public TransactionBuilder transactionDate(LocalDateTime transactionDate) {
            this.transactionDate = transactionDate;
            return this;
        }

        public TransactionBuilder refundStatus(boolean refundStatus) {
            this.refundStatus = refundStatus;
            return this;
        }

        public TransactionBuilder description(String description) {
            this.description = description;
            return this;
        }

        public TransactionBuilder transactionStatus(TransactionStatus transactionStatus) {
            this.transactionStatus = transactionStatus;
            return this;
        }

        public TransactionBuilder paymentMethod(PaymentMethod paymentMethod) {
            this.paymentMethod = paymentMethod;
            return this;
        }

        public TransactionBuilder customer(Customer customer) {
            this.customer = customer;
            return this;
        }

        public TransactionBuilder balanceUpdated(boolean balanceUpdated) {
            this.balanceUpdated = balanceUpdated;
            return this;
        }

        public Transaction build() {
            return new Transaction(this.id, this.transactionType, this.amount, this.transactionDate, this.refundStatus, this.description, this.transactionStatus, this.paymentMethod, this.customer, this.balanceUpdated);
        }
    }
}