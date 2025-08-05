package Evercare_CafeteriaApp.Controller;

import Evercare_CafeteriaApp.DTO.MenuDtoPackage.MenuCategoryDTO;
import Evercare_CafeteriaApp.DTO.MenuDtoPackage.MenuItemDTO;
import Evercare_CafeteriaApp.DTO.MenuDtoPackage.PageResponseDTO;
import Evercare_CafeteriaApp.Mapper.MenuMapper;
import Evercare_CafeteriaApp.Model.MenuCategory;
import Evercare_CafeteriaApp.Model.MenuItem;
import Evercare_CafeteriaApp.Services.MenuItemService;
import java.util.List;
import java.util.Objects; // Explicitly import Objects for clarity
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/menu")
public class MenuRestController {

    private final MenuItemService menuItemService;
    private final MenuMapper menuMapper;

    // @Autowired is redundant on constructor since Spring 4.3 if there's only one constructor
    public MenuRestController(MenuItemService menuItemService, MenuMapper menuMapper) {
        this.menuItemService = menuItemService;
        this.menuMapper = menuMapper;
    }

    /**
     * Retrieves all available menu categories.
     *
     * @return ResponseEntity with a list of MenuCategoryDTOs.
     */
    @GetMapping("/categories")
    public ResponseEntity<List<MenuCategoryDTO>> getAllCategories() {
        List<MenuCategory> categories = this.menuItemService.getAllMenuCategories();

        // Convert MenuCategory entities to MenuCategoryDTOs using the mapper.
        // The original code passed 'null' for menu items in toMenuCategoryDTO, which might be a partial DTO.
        // If categories should include menu items here, fetch them; otherwise, keep it simple.
        List<MenuCategoryDTO> categoryDTOs = categories.stream()
                .map(category -> this.menuMapper.toMenuCategoryDTO(category, null)) // Assuming null is acceptable for this endpoint
                .collect(Collectors.toList());

        return ResponseEntity.ok(categoryDTOs);
    }

    /**
     * Retrieves all available menu items with pagination and sorting.
     *
     * @param page The page number (default: 0).
     * @param size The number of items per page (default: 10).
     * @param sort The sorting property (default: "name").
     * @return ResponseEntity with a PageResponseDTO of MenuItemDTOs.
     */
    @GetMapping("/items")
    public ResponseEntity<PageResponseDTO<MenuItemDTO>> getAllMenuItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sort) {

        Pageable pageRequest = PageRequest.of(page, size, Sort.by(sort)); // Directly use Sort.by(String)
        Page<MenuItem> menuItems = this.menuItemService.getAllAvailableMenuItems(pageRequest);
        PageResponseDTO<MenuItemDTO> response = this.menuMapper.toMenuItemPageDTO(menuItems);

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves menu items belonging to a specific category by category name, with pagination and sorting.
     *
     * @param categoryName The name of the category.
     * @param page The page number (default: 0).
     * @param size The number of items per page (default: 10).
     * @param sort The sorting property (default: "name").
     * @return ResponseEntity with a PageResponseDTO of MenuItemDTOs.
     */
    @GetMapping("/categories/{categoryName}/items")
    public ResponseEntity<PageResponseDTO<MenuItemDTO>> getMenuItemsByCategory(
            @PathVariable String categoryName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sort) {

        Pageable pageRequest = PageRequest.of(page, size, Sort.by(sort));
        Page<MenuItem> menuItems = this.menuItemService.getMenuItemsByCategory(categoryName, pageRequest);
        PageResponseDTO<MenuItemDTO> response = this.menuMapper.toMenuItemPageDTO(menuItems);

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves menu items belonging to a specific category by category ID, with pagination and sorting.
     *
     * @param categoryId The ID of the category.
     * @param page The page number (default: 0).
     * @param size The number of items per page (default: 10).
     * @param sort The sorting property (default: "name").
     * @return ResponseEntity with a PageResponseDTO of MenuItemDTOs.
     */
    @GetMapping("/categories/id/{categoryId}/items")
    public ResponseEntity<PageResponseDTO<MenuItemDTO>> getMenuItemsByCategoryId(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sort) {

        Pageable pageRequest = PageRequest.of(page, size, Sort.by(sort));
        Page<MenuItem> menuItems = this.menuItemService.getMenuItemsByCategoryId(categoryId, pageRequest);
        PageResponseDTO<MenuItemDTO> response = this.menuMapper.toMenuItemPageDTO(menuItems);

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves menu categories specifically for "STAFFMENU" and "ALACARTE" types, including their menu items.
     * This endpoint fetches a limited set of items (100) per category for these specific categories.
     *
     * @return ResponseEntity with a list of MenuCategoryDTOs, each containing relevant menu items.
     */
    @GetMapping("/categories/staff-alacarte")
    public ResponseEntity<List<MenuCategoryDTO>> getStaffAndAlaCarteMenu() {
        List<MenuCategory> categories = this.menuItemService.getAllMenuCategories().stream()
                .filter(category -> "STAFFMENU".equals(category.getName()) || "ALACARTE".equals(category.getName()))
                .toList(); // Using toList() for immutable list

        // Map categories to DTOs, fetching a subset of menu items for each.
        // The page size of 100 for menu items seems arbitrary; consider if a more dynamic approach or a separate endpoint is better.
        List<MenuCategoryDTO> categoryDTOs = categories.stream()
                .map(category -> {
                    // Fetch menu items for the current category, with pagination (0, 100)
                    Page<MenuItem> menuItems = this.menuItemService.getMenuItemsByCategory(category.getName(), PageRequest.of(0, 100));
                    return this.menuMapper.toMenuCategoryDTO(category, menuItems.getContent());
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(categoryDTOs);
    }

    /**
     * Retrieves a single menu item by its ID.
     *
     * @param id The ID of the menu item to retrieve.
     * @return ResponseEntity with the MenuItemDTO if found, or 404 Not Found.
     */
    @GetMapping("/item/{id}")
    public ResponseEntity<MenuItemDTO> getMenuItemById(@PathVariable Long id) {
        // Objects.requireNonNull(this.menuMapper); is unnecessary here as menuMapper is injected via constructor
        return this.menuItemService.getMenuItemById(id)
                .map(this.menuMapper::toMenuItemDTO) // Map MenuItem to MenuItemDTO
                .map(ResponseEntity::ok) // Wrap DTO in an OK ResponseEntity
                .orElse(ResponseEntity.notFound().build()); // Return 404 if item not found
    }
}