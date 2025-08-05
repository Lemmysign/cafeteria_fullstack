package Evercare_CafeteriaApp.DTO.CustomerDtoPackage;

import java.math.BigDecimal;
import java.util.Objects; // Import for Objects.hash and Objects.equals

public class CustomerSummaryDTO {
    private Long id;
    private String name;
    private BigDecimal balance;
    private boolean blocked;

    public CustomerSummaryDTO() {
        // Default constructor
    }

    public CustomerSummaryDTO(Long id, String name, BigDecimal balance, boolean blocked) {
        this.id = id;
        this.name = name;
        this.balance = balance;
        this.blocked = blocked;
    }

    // --- Getters and Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    // --- hashCode, equals, toString (Recommended for DTOs) ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CustomerSummaryDTO that = (CustomerSummaryDTO) o;
        return blocked == that.blocked &&
                Objects.equals(id, that.id) &&
                Objects.equals(name, that.name) &&
                Objects.equals(balance, that.balance);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, balance, blocked);
    }

    @Override
    public String toString() {
        return "CustomerSummaryDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", balance=" + balance +
                ", blocked=" + blocked +
                '}';
    }
}