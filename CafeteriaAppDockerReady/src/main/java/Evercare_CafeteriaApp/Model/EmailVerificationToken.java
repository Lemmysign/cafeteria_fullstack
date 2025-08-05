package Evercare_CafeteriaApp.Model;

import Evercare_CafeteriaApp.Model.Customer;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "email_verification_tokens")
public class EmailVerificationToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String token;

    public EmailVerificationToken(String token, Customer customer) {
        this.token = token;
        this.customer = customer;
        this.expiryDate = LocalDateTime.now().plusHours(24L);
    }

    @OneToOne
    @JoinColumn(name = "customer_id", nullable = true)
    private Customer customer;

    public Long getId() {
        return this.id;
    } private LocalDateTime expiryDate;
    public EmailVerificationToken() {}
    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getExpiryDate() {
        return this.expiryDate;
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Customer getCustomer() {
        return this.customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public String getToken() {
        return this.token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}