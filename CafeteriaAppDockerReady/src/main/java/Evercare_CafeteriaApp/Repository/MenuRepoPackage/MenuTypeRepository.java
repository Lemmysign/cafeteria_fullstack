package Evercare_CafeteriaApp.Repository.MenuRepoPackage;

import Evercare_CafeteriaApp.Model.MenuType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MenuTypeRepository extends JpaRepository<MenuType, Long> {

    /**
     * Finds a MenuType by its name, ignoring case.
     *
     * @param menuType The name of the menu type to search for.
     * @return An Optional containing the MenuType if found, or empty otherwise.
     */
    @Query("SELECT c FROM MenuType c WHERE LOWER(c.menuType) = LOWER(:menuType)")
    Optional<MenuType> findByNameIgnoreCase(@Param("menuType") String menuType);
}