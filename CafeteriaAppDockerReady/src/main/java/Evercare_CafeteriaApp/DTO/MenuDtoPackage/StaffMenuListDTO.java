package Evercare_CafeteriaApp.DTO.MenuDtoPackage;

import Evercare_CafeteriaApp.Model.StaffMenuList;
import java.util.Objects; // Import for Objects.hash and Objects.equals

public class StaffMenuListDTO {
    private Long foodId;
    private String foodName;
    private boolean isAvailable;
    private Long menuItemId;
    private String menuItemName;
    private Long categoryId;
    private String categoryName;
    private Long typeId;
    private String typeName;

    public StaffMenuListDTO() {
        // Default constructor
    }

    public StaffMenuListDTO(StaffMenuList staffMenuList) {
        this.foodId = staffMenuList.getFoodId();
        this.foodName = staffMenuList.getFoodName();
        this.isAvailable = staffMenuList.isAvailable();

        if (staffMenuList.getMenuItem() != null) {
            this.menuItemId = staffMenuList.getMenuItem().getId();
            this.menuItemName = staffMenuList.getMenuItem().getName();
        }

        if (staffMenuList.getMenuCategory() != null) {
            this.categoryId = staffMenuList.getMenuCategory().getId();
            this.categoryName = staffMenuList.getMenuCategory().getName();
        }

        if (staffMenuList.getMenuType() != null) {
            this.typeId = staffMenuList.getMenuType().getId();
            this.typeName = staffMenuList.getMenuType().getMenuType();
        }
    }

    // All-args constructor for direct DTO creation if needed
    public StaffMenuListDTO(Long foodId, String foodName, boolean isAvailable,
                            Long menuItemId, String menuItemName, Long categoryId,
                            String categoryName, Long typeId, String typeName) {
        this.foodId = foodId;
        this.foodName = foodName;
        this.isAvailable = isAvailable;
        this.menuItemId = menuItemId;
        this.menuItemName = menuItemName;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.typeId = typeId;
        this.typeName = typeName;
    }


    // --- Getters and Setters ---

    public Long getFoodId() {
        return foodId;
    }

    public void setFoodId(Long foodId) {
        this.foodId = foodId;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public Long getMenuItemId() {
        return menuItemId;
    }

    public void setMenuItemId(Long menuItemId) {
        this.menuItemId = menuItemId;
    }

    public String getMenuItemName() {
        return menuItemName;
    }

    public void setMenuItemName(String menuItemName) {
        this.menuItemName = menuItemName;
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

    public Long getTypeId() {
        return typeId;
    }

    public void setTypeId(Long typeId) {
        this.typeId = typeId;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    // --- hashCode, equals, toString (Recommended for DTOs) ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StaffMenuListDTO that = (StaffMenuListDTO) o;
        return isAvailable == that.isAvailable &&
                Objects.equals(foodId, that.foodId) &&
                Objects.equals(foodName, that.foodName) &&
                Objects.equals(menuItemId, that.menuItemId) &&
                Objects.equals(menuItemName, that.menuItemName) &&
                Objects.equals(categoryId, that.categoryId) &&
                Objects.equals(categoryName, that.categoryName) &&
                Objects.equals(typeId, that.typeId) &&
                Objects.equals(typeName, that.typeName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(foodId, foodName, isAvailable, menuItemId, menuItemName,
                categoryId, categoryName, typeId, typeName);
    }

    @Override
    public String toString() {
        return "StaffMenuListDTO{" +
                "foodId=" + foodId +
                ", foodName='" + foodName + '\'' +
                ", isAvailable=" + isAvailable +
                ", menuItemId=" + menuItemId +
                ", menuItemName='" + menuItemName + '\'' +
                ", categoryId=" + categoryId +
                ", categoryName='" + categoryName + '\'' +
                ", typeId=" + typeId +
                ", typeName='" + typeName + '\'' +
                '}';
    }
}