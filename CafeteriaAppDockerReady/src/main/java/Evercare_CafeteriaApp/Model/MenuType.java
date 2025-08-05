package Evercare_CafeteriaApp.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;

@Entity
@Table(name = "menu_type")
public class MenuType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "menu_type", nullable = false, unique = true)
    private String menuType;

    public MenuType() {}

    public MenuType(Long id, String menuType) {
        this.id = id;
        this.menuType = menuType;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMenuType() {
        return this.menuType;
    }

    public void setMenuType(String menuType) {
        this.menuType = menuType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MenuType)) return false;
        MenuType that = (MenuType)o;
        return (Objects.equals(this.id, that.id) &&
                Objects.equals(this.menuType, that.menuType));
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.menuType);
    }

    @Override
    public String toString() {
        return "MenuType{id=" + this.id + ", menuType='" + this.menuType + "'}";
    }


    public static class Builder {
        private Long id;
        private String menuType;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder menuType(String menuType) {
            this.menuType = menuType;
            return this;
        }

        public MenuType build() {
            return new MenuType(this.id, this.menuType);
        }
    }
}