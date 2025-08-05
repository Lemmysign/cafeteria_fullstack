package Evercare_CafeteriaApp.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;

@Entity
@Table(name = "roles")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long roleId;
    @Column(nullable = false, unique = true)
    private String roleName;

    public Role() {}

    public Role(Long roleId, String roleName) {
        this.roleId = roleId;
        this.roleName = roleName;
    }

    public Long getRoleId() {
        return this.roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return this.roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Role role = (Role) o; // Cast directly since we've already checked the class
        return (Objects.equals(this.roleId, role.roleId) && Objects.equals(this.roleName, role.roleName));
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.roleId, this.roleName); // Simpler call to Objects.hash
    }

    @Override
    public String toString() {
        return "Role{roleId=" + this.roleId + ", statusType='" + this.roleName + "'}";
    }


    public static class RoleBuilder {
        private Long roleId;
        private String roleName;

        public RoleBuilder roleId(Long roleId) {
            this.roleId = roleId;
            return this;
        }

        public RoleBuilder roleName(String roleName) {
            this.roleName = roleName;
            return this;
        }

        public Role build() {
            return new Role(this.roleId, this.roleName);
        }
    }
}