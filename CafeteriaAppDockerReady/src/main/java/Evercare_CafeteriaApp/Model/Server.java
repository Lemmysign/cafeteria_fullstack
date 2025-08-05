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
@Table(name = "servers")
public class Server {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "server_id")
    private Long serverId;
    @Column(nullable = false)
    private String serverName;
    @NaturalId
    @Column(nullable = false, unique = true)
    private String serverEmail;
    @Column(nullable = false)
    private String serverPassword;
    @Column(nullable = false)
    private String serverPhone;
    private boolean isServerBlocked;
    @ManyToOne
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    public Server() {}

    public Server(Long serverId, String serverName, String serverEmail, String serverPassword, String serverPhone, boolean isServerBlocked, Role role) {
        this.serverId = serverId;
        this.serverName = serverName;
        this.serverEmail = serverEmail;
        this.serverPassword = serverPassword;
        this.serverPhone = serverPhone;
        this.isServerBlocked = isServerBlocked;
        this.role = role;
    }

    public Long getServerId() {
        return this.serverId;
    }

    public void setServerId(Long serverId) {
        this.serverId = serverId;
    }

    public String getServerName() {
        return this.serverName;
    }

    public void setServerName(String serverName) {
        this.serverName = serverName;
    }

    public String getServerEmail() {
        return this.serverEmail;
    }

    public void setServerEmail(String serverEmail) {
        this.serverEmail = serverEmail;
    }

    public String getServerPassword() {
        return this.serverPassword;
    }

    public void setServerPassword(String serverPassword) {
        this.serverPassword = serverPassword;
    }

    public String getServerPhone() {
        return this.serverPhone;
    }

    public void setServerPhone(String serverPhone) {
        this.serverPhone = serverPhone;
    }

    public boolean isServerBlocked() {
        return this.isServerBlocked;
    }

    public void setServerBlocked(boolean serverBlocked) {
        this.isServerBlocked = serverBlocked;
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
        Server server = (Server)o;
        return (this.isServerBlocked == server.isServerBlocked &&
                Objects.equals(this.serverId, server.serverId) &&
                Objects.equals(this.serverName, server.serverName) &&
                Objects.equals(this.serverEmail, server.serverEmail) &&
                Objects.equals(this.serverPassword, server.serverPassword) &&
                Objects.equals(this.serverPhone, server.serverPhone) &&
                Objects.equals(this.role, server.role));
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.serverId, this.serverName, this.serverEmail, this.serverPassword, this.serverPhone, Boolean.valueOf(this.isServerBlocked), this.role);
    }

    @Override
    public String toString() {
        return "Server{serverId=" + this.serverId + ", serverName='" + this.serverName + "', serverEmail='" + this.serverEmail + "', serverPassword='" + this.serverPassword + "', serverPhone='" + this.serverPhone + "', isServerBlocked=" + this.isServerBlocked + ", role=" + this.role + "}";
    }

    public static class ServerBuilder {
        private Long serverId;
        private String serverName;
        private String serverEmail;
        private String serverPassword;
        private String serverPhone;
        private boolean isServerBlocked;
        private Role role;

        public ServerBuilder serverId(Long serverId) {
            this.serverId = serverId;
            return this;
        }

        public ServerBuilder serverName(String serverName) {
            this.serverName = serverName;
            return this;
        }

        public ServerBuilder serverEmail(String serverEmail) {
            this.serverEmail = serverEmail;
            return this;
        }

        public ServerBuilder serverPassword(String serverPassword) {
            this.serverPassword = serverPassword;
            return this;
        }

        public ServerBuilder serverPhone(String serverPhone) {
            this.serverPhone = serverPhone;
            return this;
        }

        public ServerBuilder isServerBlocked(boolean isServerBlocked) {
            this.isServerBlocked = isServerBlocked;
            return this;
        }

        public ServerBuilder role(Role role) {
            this.role = role;
            return this;
        }

        public Server build() {
            return new Server(this.serverId, this.serverName, this.serverEmail, this.serverPassword, this.serverPhone, this.isServerBlocked, this.role);
        }
    }
}