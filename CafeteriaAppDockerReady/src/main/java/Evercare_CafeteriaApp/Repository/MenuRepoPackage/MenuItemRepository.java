package Evercare_CafeteriaApp.Repository.MenuRepoPackage;

import Evercare_CafeteriaApp.Model.MenuCategory;
import Evercare_CafeteriaApp.Model.MenuItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    Optional<MenuItem> findById(Long id);

    List<MenuItem> findByMenuCategory(MenuCategory menuCategory);

    Page<MenuItem> findByMenuCategory(MenuCategory menuCategory, Pageable pageable);

    List<MenuItem> findByMenuCategoryId(Long categoryId);

    Page<MenuItem> findByMenuCategoryId(Long categoryId, Pageable pageable);

    List<MenuItem> findByIsAvailable(boolean isAvailable);

    Page<MenuItem> findByIsAvailable(boolean isAvailable, Pageable pageable);

    List<MenuItem> findByMenuCategoryAndIsAvailable(MenuCategory menuCategory, boolean isAvailable);

    Page<MenuItem> findByMenuCategoryAndIsAvailable(MenuCategory menuCategory, boolean isAvailable, Pageable pageable);

    List<MenuItem> findByMenuCategoryIdAndIsAvailable(Long categoryId, boolean isAvailable);

    Page<MenuItem> findByMenuCategoryIdAndIsAvailable(Long categoryId, boolean isAvailable, Pageable pageable);

    List<MenuItem> findByNameContainingIgnoreCase(String name);

    Page<MenuItem> findByNameContainingIgnoreCase(String name, Pageable pageable);
}