package Evercare_CafeteriaApp.DTO.MenuDtoPackage;

import java.math.BigDecimal;
import java.util.Objects; // Import for Objects.hash and Objects.equals

public class MenuItemDTO {
    private Long id;
    private String name;
    private BigDecimal price;
    private boolean isAvailable;
    private Long categoryId;
    private String categoryName;
    private int quantity; // This field might be used for order items or temporary selection

    public MenuItemDTO() {
        // Default constructor
    }

    // All-args constructor for convenience
    public MenuItemDTO(Long id, String name, BigDecimal price, boolean isAvailable,
                       Long categoryId, String categoryName, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.isAvailable = isAvailable;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.quantity = quantity;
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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // --- hashCode, equals, toString (Recommended for DTOs) ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MenuItemDTO that = (MenuItemDTO) o;
        return isAvailable == that.isAvailable &&
                quantity == that.quantity &&
                Objects.equals(id, that.id) &&
                Objects.equals(name, that.name) &&
                Objects.equals(price, that.price) &&
                Objects.equals(categoryId, that.categoryId) &&
                Objects.equals(categoryName, that.categoryName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, price, isAvailable, categoryId, categoryName, quantity);
    }

    @Override
    public String toString() {
        return "MenuItemDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", isAvailable=" + isAvailable +
                ", categoryId=" + categoryId +
                ", categoryName='" + categoryName + '\'' +
                ", quantity=" + quantity +
                '}';
    }
}