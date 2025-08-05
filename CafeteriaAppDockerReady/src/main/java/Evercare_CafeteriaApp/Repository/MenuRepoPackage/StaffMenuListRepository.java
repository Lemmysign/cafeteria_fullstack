package Evercare_CafeteriaApp.Repository.MenuRepoPackage;

import Evercare_CafeteriaApp.Model.StaffMenuList;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StaffMenuListRepository extends JpaRepository<StaffMenuList, Long> {

    /**
     * Finds all staff menu items that are currently available.
     *
     * @return A list of available StaffMenuList items.
     */
    List<StaffMenuList> findByIsAvailableTrue();

    /**
     * Finds all staff menu items belonging to a specific menu category.
     *
     * @param categoryId The ID of the menu category.
     * @return A list of StaffMenuList items for the given category.
     */
    @Query("SELECT s FROM StaffMenuList s WHERE s.menuCategory.id = :categoryId")
    List<StaffMenuList> findByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * Finds all staff menu items of a specific menu type.
     *
     * @param typeId The ID of the menu type.
     * @return A list of StaffMenuList items for the given type.
     */
    @Query("SELECT s FROM StaffMenuList s WHERE s.menuType.id = :typeId")
    List<StaffMenuList> findByTypeId(@Param("typeId") Long typeId);

    /**
     * Finds all staff menu items, eagerly fetching their associated menu category and menu type,
     * ordered by food name.
     *
     * @return A list of StaffMenuList items with their categories and types loaded.
     */
    @Query("SELECT s FROM StaffMenuList s LEFT JOIN FETCH s.menuCategory LEFT JOIN FETCH s.menuType ORDER BY s.foodName")
    List<StaffMenuList> findAllWithCategoryAndType();
}