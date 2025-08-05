package Evercare_CafeteriaApp.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;

@Entity
@Table(name = "menu_category")
public class MenuCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String name;

    public MenuCategory() {}

    public MenuCategory(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MenuCategory that = (MenuCategory)o;
        return (Objects.equals(this.id, that.id) &&
                Objects.equals(this.name, that.name));
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.name);
    }

    @Override
    public String toString() {
        return "FoodCategory{id=" + this.id + ", name='" + this.name + "'}";
    }


    public static class MenuCategoryBuilder {
        private Long id;
        private String name;

        public MenuCategoryBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public MenuCategoryBuilder name(String name) {
            this.name = name;
            return this;
        }

        public MenuCategory build() {
            return new MenuCategory(this.id, this.name);
        }
    }
}