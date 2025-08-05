package Evercare_CafeteriaApp.DTO.AdminDtoPackage;

import java.util.Objects; // Import for Objects.hash and Objects.equals

public class AdminDTO {
    private Long adminId;
    private String adminName;
    private String adminEmail;
    private String adminPhone;
    private String roleName;

    public AdminDTO() {
        // Default constructor
    }

    public AdminDTO(Long adminId, String adminName, String adminEmail, String adminPhone, String roleName) {
        this.adminId = adminId;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.adminPhone = adminPhone;
        this.roleName = roleName;
    }

    // --- Getters and Setters ---

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public String getAdminEmail() {
        return adminEmail;
    }

    public void setAdminEmail(String adminEmail) {
        this.adminEmail = adminEmail;
    }

    public String getAdminPhone() {
        return adminPhone;
    }

    public void setAdminPhone(String adminPhone) {
        this.adminPhone = adminPhone;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    // --- hashCode, equals, toString (Recommended for DTOs) ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AdminDTO adminDTO = (AdminDTO) o;
        return Objects.equals(adminId, adminDTO.adminId) &&
                Objects.equals(adminName, adminDTO.adminName) &&
                Objects.equals(adminEmail, adminDTO.adminEmail) &&
                Objects.equals(adminPhone, adminDTO.adminPhone) &&
                Objects.equals(roleName, adminDTO.roleName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(adminId, adminName, adminEmail, adminPhone, roleName);
    }

    @Override
    public String toString() {
        return "AdminDTO{" +
                "adminId=" + adminId +
                ", adminName='" + adminName + '\'' +
                ", adminEmail='" + adminEmail + '\'' +
                ", adminPhone='" + adminPhone + '\'' +
                ", roleName='" + roleName + '\'' +
                '}';
    }
}