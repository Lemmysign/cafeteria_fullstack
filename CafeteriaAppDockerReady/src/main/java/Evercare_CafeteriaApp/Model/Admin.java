package Evercare_CafeteriaApp.Model;

import Evercare_CafeteriaApp.Model.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.Objects;
import org.hibernate.annotations.NaturalId;

@Entity
@Table(name = "admins")
public class Admin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long adminId;
    @Column(nullable = false)
    private String adminName;
    @NaturalId
    @Column(nullable = false, unique = true)
    private String adminEmail;
    @Column(nullable = false)
    private String adminPassword;
    @Column(nullable = false)
    private String adminPhone;
    @ManyToOne
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    public Admin() {}

    public Admin(Long adminId, String adminName, String adminEmail, String adminPassword, String adminPhone, Role role) {
        this.adminId = adminId;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.adminPhone = adminPhone;
        this.role = role;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getAdminName() {
        return this.adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public String getAdminEmail() {
        return this.adminEmail;
    }

    public void setAdminEmail(String adminEmail) {
        this.adminEmail = adminEmail;
    }

    public String getAdminPassword() {
        return this.adminPassword;
    }

    public void setAdminPassword(String adminPassword) {
        this.adminPassword = adminPassword;
    }

    public String getAdminPhone() {
        return this.adminPhone;
    }

    public void setAdminPhone(String adminPhone) {
        this.adminPhone = adminPhone;
    }

    public Role getRole() {
        return this.role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Admin admin = (Admin)o;
        return (Objects.equals(this.adminId, admin.adminId) &&
                Objects.equals(this.adminName, admin.adminName) &&
                Objects.equals(this.adminEmail, admin.adminEmail) &&
                Objects.equals(this.adminPassword, admin.adminPassword) &&
                Objects.equals(this.adminPhone, admin.adminPhone) &&
                Objects.equals(this.role, admin.role));
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.adminId, this.adminName, this.adminEmail, this.adminPassword, this.adminPhone, this.role);
    }

    @Override
    public String toString() {
        return "Admin{adminId=" + this.adminId + ", adminName='" + this.adminName + "', adminEmail='" + this.adminEmail + "', adminPassword='" + this.adminPassword + "', adminPhone='" + this.adminPhone + "', role=" + this.role + "}";
    }


    public static class AdminBuilder {
        private Long adminId;
        private String adminName;
        private String adminEmail;
        private String adminPassword;
        private String adminPhone;
        private Role role;

        public AdminBuilder adminId(Long adminId) {
            this.adminId = adminId;
            return this;
        }

        public AdminBuilder adminName(String adminName) {
            this.adminName = adminName;
            return this;
        }

        public AdminBuilder adminEmail(String adminEmail) {
            this.adminEmail = adminEmail;
            return this;
        }

        public AdminBuilder adminPassword(String adminPassword) {
            this.adminPassword = adminPassword;
            return this;
        }

        public AdminBuilder adminPhone(String adminPhone) {
            this.adminPhone = adminPhone;
            return this;
        }

        public AdminBuilder role(Role role) {
            this.role = role;
            return this;
        }

        public Admin build() {
            return new Admin(this.adminId, this.adminName, this.adminEmail, this.adminPassword, this.adminPhone, this.role);
        }
    }
}