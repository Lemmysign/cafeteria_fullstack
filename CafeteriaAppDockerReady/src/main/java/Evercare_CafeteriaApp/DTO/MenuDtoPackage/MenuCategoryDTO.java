package Evercare_CafeteriaApp.DTO.MenuDtoPackage;

import java.util.List;
import java.util.Objects; // Import for Objects.hash and Objects.equals

// Ensure MenuItemDTO is correctly imported or in the same package
import Evercare_CafeteriaApp.DTO.MenuDtoPackage.MenuItemDTO;

public class MenuCategoryDTO {
    private Long id;
    private String name;
    private List<MenuItemDTO> menuItems;

    public MenuCategoryDTO() {
        // Default constructor
    }

    public MenuCategoryDTO(Long id, String name, List<MenuItemDTO> menuItems) {
        this.id = id;
        this.name = name;
        this.menuItems = menuItems;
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

    public List<MenuItemDTO> getMenuItems() {
        return menuItems;
    }

    public void setMenuItems(List<MenuItemDTO> menuItems) {
        this.menuItems = menuItems;
    }

    // --- hashCode, equals, toString (Recommended for DTOs) ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MenuCategoryDTO that = (MenuCategoryDTO) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(name, that.name) &&
                Objects.equals(menuItems, that.menuItems);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, menuItems);
    }

    @Override
    public String toString() {
        return "MenuCategoryDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", menuItems=" + menuItems +
                '}';
    }
}