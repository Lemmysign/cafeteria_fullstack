package Evercare_CafeteriaApp.Controller;

import Evercare_CafeteriaApp.Model.StaffMenuList;
import Evercare_CafeteriaApp.Services.StaffMenuListService;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/menu")
public class StaffMenuListController {

    private final StaffMenuListService staffMenuListService;

    // @Autowired is redundant on constructor since Spring 4.3 if there's only one constructor
    public StaffMenuListController(StaffMenuListService staffMenuListService) {
        this.staffMenuListService = staffMenuListService;
    }

    /**
     * Retrieves all food items from the staff menu.
     *
     * @return ResponseEntity with a list of all StaffMenuList items.
     */
    @GetMapping("/all")
    public ResponseEntity<List<StaffMenuList>> getAllFoods() {
        return ResponseEntity.ok(this.staffMenuListService.getAllFoods());
    }

    /**
     * Retrieves all available food items from the staff menu.
     *
     * @return ResponseEntity with a list of available StaffMenuList items.
     */
    @GetMapping("/available")
    public ResponseEntity<List<StaffMenuList>> getAvailableFoods() {
        return ResponseEntity.ok(this.staffMenuListService.getAvailableFoods());
    }

    /**
     * Retrieves a single food item by its ID.
     *
     * @param id The ID of the food item to retrieve.
     * @return ResponseEntity with the StaffMenuList item if found, or 404 Not Found.
     */
    @GetMapping("/{id}")
    public ResponseEntity<StaffMenuList> getFoodById(@PathVariable Long id) {
        Optional<StaffMenuList> food = this.staffMenuListService.getFoodById(id);
        return food.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Retrieves food items belonging to a specific category.
     *
     * @param categoryId The ID of the category.
     * @return ResponseEntity with a list of StaffMenuList items in the specified category.
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<StaffMenuList>> getFoodsByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(this.staffMenuListService.getFoodsByCategory(categoryId));
    }

    /**
     * Toggles the availability status of a food item.
     * If the food item is available, it becomes unavailable, and vice versa.
     *
     * @param id The ID of the food item to toggle availability.
     * @return ResponseEntity with the updated StaffMenuList item if found, or 404 Not Found.
     */
    @PutMapping("/{id}/toggle-availability")
    public ResponseEntity<StaffMenuList> toggleFoodAvailability(@PathVariable Long id) {
        try {
            StaffMenuList updatedFood = this.staffMenuListService.toggleFoodAvailability(id);
            return ResponseEntity.ok(updatedFood);
        } catch (RuntimeException e) {
            // Assuming RuntimeException indicates "not found" or similar business logic error
            // It's generally better to have custom exceptions for specific error types (e.g., FoodNotFoundException)
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Updates the availability status of a specific food item.
     *
     * @param id The ID of the food item to update.
     * @param requestBody A map containing the "isAvailable" boolean value.
     * @return ResponseEntity with the updated StaffMenuList item if successful, 400 Bad Request if input is invalid, or 404 Not Found.
     */
    @PutMapping("/{id}/availability")
    public ResponseEntity<StaffMenuList> updateFoodAvailability(@PathVariable Long id, @RequestBody Map<String, Boolean> requestBody) {
        Boolean isAvailable = requestBody.get("isAvailable");
        if (isAvailable == null) {
            return ResponseEntity.badRequest().build(); // Missing "isAvailable" in request body
        }

        try {
            // isAvailable.booleanValue() is redundant as auto-unboxing handles it
            StaffMenuList updatedFood = this.staffMenuListService.updateFoodAvailability(id, isAvailable);
            return ResponseEntity.ok(updatedFood);
        } catch (RuntimeException e) {
            // Assuming RuntimeException indicates "not found" or similar
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Performs a batch update of availability for multiple food items.
     *
     * @param requestBody A map containing "foodIds" (List of Long) and "isAvailable" (Boolean).
     * @return ResponseEntity with a success message or an error message.
     */
    @PutMapping("/batch-availability")
    public ResponseEntity<String> batchUpdateAvailability(@RequestBody Map<String, Object> requestBody) {
        try {
            // Casting unchecked: Consider adding type safety checks if input is not guaranteed
            List<Long> foodIds = (List<Long>) requestBody.get("foodIds");
            Boolean isAvailable = (Boolean) requestBody.get("isAvailable");

            if (foodIds == null || isAvailable == null) {
                return ResponseEntity.badRequest().body("Missing required fields: 'foodIds' or 'isAvailable'");
            }

            // isAvailable.booleanValue() is redundant
            this.staffMenuListService.batchUpdateAvailability(foodIds, isAvailable);
            return ResponseEntity.ok("Batch update successful");
        } catch (ClassCastException e) {
            // Handle cases where requestBody values are not of expected types
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid data format for 'foodIds' or 'isAvailable'. Please check input types.");
        } catch (Exception e) {
            // Catch any other exceptions during processing
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing batch update: " + e.getMessage());
        }
    }
}