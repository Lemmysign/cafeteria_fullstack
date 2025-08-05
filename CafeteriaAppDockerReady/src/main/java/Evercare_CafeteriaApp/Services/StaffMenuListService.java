package Evercare_CafeteriaApp.Services;

import Evercare_CafeteriaApp.Model.StaffMenuList;
import java.util.List;
import java.util.Optional;

public interface StaffMenuListService {

    List<StaffMenuList> getAllFoods();

    List<StaffMenuList> getAvailableFoods();

    Optional<StaffMenuList> getFoodById(Long id);

    List<StaffMenuList> getFoodsByCategory(Long categoryId);

    List<StaffMenuList> getFoodsByType(Long typeId);

    StaffMenuList toggleFoodAvailability(Long foodId);

    StaffMenuList updateFoodAvailability(Long foodId, boolean isAvailable);

    void batchUpdateAvailability(List<Long> foodIds, boolean isAvailable);
}