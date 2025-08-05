package Evercare_CafeteriaApp.Model;

import Evercare_CafeteriaApp.Model.MenuCategory;
import Evercare_CafeteriaApp.Model.MenuItem;
import Evercare_CafeteriaApp.Model.MenuType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "staff_menu_list")
public class StaffMenuList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long foodId;
    @Column(nullable = false)
    private String foodName;
    @Column(nullable = false)
    private boolean isAvailable;
    @ManyToOne
    @JoinColumn(name = "menu_item_id")
    private MenuItem menuItem;
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private MenuCategory menuCategory;
    @ManyToOne
    @JoinColumn(name = "menu_type_id", nullable = false)
    private MenuType menuType;

    public StaffMenuList() {}

    public StaffMenuList(Long foodId, String foodName, boolean isAvailable, MenuItem menuItem, MenuCategory menuCategory, MenuType menuType) {
        this.foodId = foodId;
        this.foodName = foodName;
        this.isAvailable = isAvailable;
        this.menuItem = menuItem;
        this.menuCategory = menuCategory;
        this.menuType = menuType;
    }

    public Long getFoodId() {
        return this.foodId;
    }

    public void setFoodId(Long foodId) {
        this.foodId = foodId;
    }

    public String getFoodName() {
        return this.foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public boolean isAvailable() {
        return this.isAvailable;
    }

    public void setAvailable(boolean available) {
        this.isAvailable = available;
    }

    public MenuItem getMenuItem() {
        return this.menuItem;
    }

    public void setMenuItem(MenuItem menuItem) {
        this.menuItem = menuItem;
    }

    public MenuCategory getMenuCategory() {
        return this.menuCategory;
    }

    public void setMenuCategory(MenuCategory menuCategory) {
        this.menuCategory = menuCategory;
    }

    public MenuType getMenuType() {
        return this.menuType;
    }

    public void setMenuType(MenuType menuType) {
        this.menuType = menuType;
    }

    @Override
    public String toString() {
        return "StaffMenuList{foodId=" + this.foodId + ", foodName='" + this.foodName + "', isAvailable=" + this.isAvailable + ", menuItem=" + this.menuItem + ", menuCategory=" + this.menuCategory + ", menuType=" + this.menuType + "}";
    }
}