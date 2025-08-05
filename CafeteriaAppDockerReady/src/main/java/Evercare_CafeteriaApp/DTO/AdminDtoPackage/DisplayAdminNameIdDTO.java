package Evercare_CafeteriaApp.DTO.AdminDtoPackage;

public class DisplayAdminNameIdDTO {
    private String name;
    private Long id;

    public DisplayAdminNameIdDTO() {}

    public DisplayAdminNameIdDTO(String name, Long id) {
        this.name = name;
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}