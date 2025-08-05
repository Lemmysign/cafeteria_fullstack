package Evercare_CafeteriaApp.DTO.ServerDtoPackage;

public class ServerDTO {
    private Long serverId;
    private String serverName;
    private String serverEmail;
    private String serverPhone;
    private boolean isServerBlocked;
    private String roleName;

    public ServerDTO() {}

    public ServerDTO(Long serverId, String serverName, String serverEmail, String serverPhone, boolean isServerBlocked, String roleName) {
        this.serverId = serverId;
        this.serverName = serverName;
        this.serverEmail = serverEmail;
        this.serverPhone = serverPhone;
        this.isServerBlocked = isServerBlocked;
        this.roleName = roleName;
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

    public String getRoleName() {
        return this.roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }
}