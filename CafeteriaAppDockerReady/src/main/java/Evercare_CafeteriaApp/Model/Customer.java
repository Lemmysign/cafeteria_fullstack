package Evercare_CafeteriaApp.Model;

import Evercare_CafeteriaApp.Model.EmailVerificationToken;
import Evercare_CafeteriaApp.Model.Order;
import Evercare_CafeteriaApp.Model.Role;
import Evercare_CafeteriaApp.Model.Transaction;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "customers")
public class Customer {
    @Id
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false)
    private String phone;
    @Column(nullable = false)
    private String password;
    @Column(nullable = false)
    private boolean verified;
    @Version
    private Long version;
    private LocalDateTime lastActionTime;
    private BigDecimal balance;
    private boolean isLocked;
    private boolean isBlocked;
    private boolean hideBalance;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdDate;
    @OneToOne(mappedBy = "customer", cascade = {CascadeType.ALL}, orphanRemoval = true)
    private EmailVerificationToken emailVerificationToken;
    @ManyToOne
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;
    @OneToMany(mappedBy = "customer", cascade = {CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<Order> orders = new HashSet<>();

    @OneToMany(mappedBy = "customer", cascade = {CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<Transaction> transactions = new HashSet<>();

    public Customer() {
        this.createdDate = LocalDateTime.now();
        this.lastActionTime = LocalDateTime.now();
    }

    public Customer(Long id, Role role, String name, String email, String password, String phone, BigDecimal balance, boolean isLocked, boolean isBlocked, boolean hideBalance, boolean verified, LocalDateTime createdDate) {
        this.id = id;
        this.role = role;
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.balance = balance;
        this.isLocked = isLocked;
        this.isBlocked = isBlocked;
        this.hideBalance = hideBalance;
        this.verified = verified;
        this.createdDate = (createdDate != null) ? createdDate : LocalDateTime.now();
        this.lastActionTime = LocalDateTime.now();
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Role getRole() {
        return this.role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return this.phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public BigDecimal getBalance() {
        return this.balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public boolean isLocked() {
        return this.isLocked;
    }

    public void setLocked(boolean isLocked) {
        this.isLocked = isLocked;
    }

    public boolean isBlocked() {
        return this.isBlocked;
    }

    public void setBlocked(boolean isBlocked) {
        this.isBlocked = isBlocked;
    }

    public boolean isHideBalance() {
        return this.hideBalance;
    }

    public void setHideBalance(boolean hideBalance) {
        this.hideBalance = hideBalance;
    }

    public Long getVersion() {
        return this.version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public boolean isVerified() {
        return this.verified; // Corrected: original was !this.verified
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public LocalDateTime getLastActionTime() {
        return this.lastActionTime;
    }

    public void setLastActionTime(LocalDateTime lastActionTime) {
        this.lastActionTime = lastActionTime;
    }

    public LocalDateTime getCreatedDate() {
        return this.createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public Set<Order> getOrders() {
        return this.orders;
    }

    public void setOrders(Set<Order> orders) {
        this.orders = orders;
    }

    public Set<Transaction> getTransactions() {
        return this.transactions;
    }

    public void setTransactions(Set<Transaction> transactions) {
        this.transactions = transactions;
    }

    public EmailVerificationToken getEmailVerificationToken() {
        return this.emailVerificationToken;
    }

    public void setEmailVerificationToken(EmailVerificationToken emailVerificationToken) {
        this.emailVerificationToken = emailVerificationToken;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Customer customer = (Customer)o;
        return (this.isLocked == customer.isLocked && this.isBlocked == customer.isBlocked && this.hideBalance == customer.hideBalance && this.verified == customer.verified &&
                Objects.equals(this.id, customer.id) &&
                Objects.equals(this.role, customer.role) &&
                Objects.equals(this.name, customer.name) &&
                Objects.equals(this.email, customer.email) &&
                Objects.equals(this.password, customer.password) &&
                Objects.equals(this.phone, customer.phone) &&
                Objects.equals(this.balance, customer.balance) &&
                Objects.equals(this.lastActionTime, customer.lastActionTime) &&
                Objects.equals(this.createdDate, customer.createdDate) &&
                Objects.equals(this.orders, customer.orders) &&
                Objects.equals(this.transactions, customer.transactions));
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.role, this.name, this.email, this.password, this.phone, this.balance, Boolean.valueOf(this.isLocked), Boolean.valueOf(this.isBlocked), Boolean.valueOf(this.hideBalance), Boolean.valueOf(this.verified), this.lastActionTime, this.createdDate, this.orders, this.transactions);
    }

    @Override
    public String toString() {
        return "Customer{id='" + this.id + "', role=" + this.role + ", name='" + this.name + "', email='" + this.email + "', password='" + this.password + "', phone='" + this.phone + "', balance=" + this.balance + ", isLocked=" + this.isLocked + ", isBlocked=" + this.isBlocked + ", hideBalance=" + this.hideBalance + ", verified=" + this.verified + ", lastActionTime=" + this.lastActionTime + ", createdDate=" + this.createdDate + ", orders=" + this.orders + ", transactions=" + this.transactions + "}";
    }


    public static class CustomerBuilder {
        private Long id;
        private Role role;
        private String name;
        private String email;
        private String password;
        private String phone;
        private BigDecimal balance;
        private boolean isLocked;
        private boolean isBlocked;
        private boolean hideBalance;
        private boolean verified;
        private LocalDateTime createdDate;
        private LocalDateTime lastActionTime;
        private Set<Order> orders = new HashSet<>();
        private Set<Transaction> transactions = new HashSet<>();

        public CustomerBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public CustomerBuilder role(Role role) {
            this.role = role;
            return this;
        }

        public CustomerBuilder name(String name) {
            this.name = name;
            return this;
        }

        public CustomerBuilder email(String email) {
            this.email = email;
            return this;
        }

        public CustomerBuilder password(String password) {
            this.password = password;
            return this;
        }

        public CustomerBuilder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public CustomerBuilder balance(BigDecimal balance) {
            this.balance = balance;
            return this;
        }

        public CustomerBuilder locked(boolean isLocked) {
            this.isLocked = isLocked;
            return this;
        }

        public CustomerBuilder blocked(boolean isBlocked) {
            this.isBlocked = isBlocked;
            return this;
        }

        public CustomerBuilder hideBalance(boolean hideBalance) {
            this.hideBalance = hideBalance;
            return this;
        }

        public CustomerBuilder verified(boolean verified) {
            this.verified = verified;
            return this;
        }

        public CustomerBuilder createdDate(LocalDateTime createdDate) {
            this.createdDate = createdDate;
            return this;
        }

        public CustomerBuilder lastActionTime(LocalDateTime lastActionTime) {
            this.lastActionTime = lastActionTime;
            return this;
        }

        public CustomerBuilder orders(Set<Order> orders) {
            this.orders = orders;
            return this;
        }

        public CustomerBuilder transactions(Set<Transaction> transactions) {
            this.transactions = transactions;
            return this;
        }

        public Customer build() {
            Customer customer = new Customer(this.id, this.role, this.name, this.email, this.password, this.phone, this.balance, this.isLocked, this.isBlocked, this.hideBalance, this.verified, this.createdDate);
            if (this.lastActionTime != null) {
                customer.setLastActionTime(this.lastActionTime);
            }
            customer.setOrders(this.orders); // Ensure orders are set from builder
            customer.setTransactions(this.transactions); // Ensure transactions are set from builder
            return customer;
        }
    }
}