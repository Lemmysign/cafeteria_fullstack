package Evercare_CafeteriaApp.DTO.CustomerDtoPackage;

import java.util.Objects; // Import for Objects.hash and Objects.equals

public class CustomerRegisterDTO {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String password;

    public CustomerRegisterDTO() {
        // Default constructor
    }

    public CustomerRegisterDTO(Long id, String name, String email, String phone, String password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.password = password;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // --- hashCode, equals, toString (Recommended for DTOs) ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CustomerRegisterDTO that = (CustomerRegisterDTO) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(name, that.name) &&
                Objects.equals(email, that.email) &&
                Objects.equals(phone, that.phone) &&
                Objects.equals(password, that.password);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, email, phone, password);
    }

    @Override
    public String toString() {
        return "CustomerRegisterDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                // It's generally not recommended to include password in toString for security reasons
                // ", password='" + password + '\'' +
                '}';
    }
}