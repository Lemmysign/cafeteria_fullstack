package Evercare_CafeteriaApp.ServiceImplementation;

import Evercare_CafeteriaApp.Model.StaffMenuList;
import Evercare_CafeteriaApp.Repository.MenuRepoPackage.StaffMenuListRepository;
import Evercare_CafeteriaApp.Services.StaffMenuListService;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StaffMenuListServiceImpl implements StaffMenuListService {

    private final StaffMenuListRepository staffMenuListRepository;

    @Autowired
    public StaffMenuListServiceImpl(StaffMenuListRepository staffMenuListRepository) {
        this.staffMenuListRepository = staffMenuListRepository;
    }

    @Cacheable("allFoods")
    public List<StaffMenuList> getAllFoods() {
        return this.staffMenuListRepository.findAllWithCategoryAndType();
    }

    @Cacheable("availableFoods")
    public List<StaffMenuList> getAvailableFoods() {
        return this.staffMenuListRepository.findByIsAvailableTrue();
    }

    public Optional<StaffMenuList> getFoodById(Long id) {
        return this.staffMenuListRepository.findById(id);
    }

    public List<StaffMenuList> getFoodsByCategory(Long categoryId) {
        return this.staffMenuListRepository.findByCategoryId(categoryId);
    }

    public List<StaffMenuList> getFoodsByType(Long typeId) {
        return this.staffMenuListRepository.findByTypeId(typeId);
    }

    @Transactional
    @CacheEvict(cacheNames = {"allFoods", "availableFoods"}, allEntries = true)
    public StaffMenuList toggleFoodAvailability(Long foodId) {
        Optional<StaffMenuList> foodOptional = this.staffMenuListRepository.findById(foodId);

        if (foodOptional.isPresent()) {
            StaffMenuList food = foodOptional.get();
            food.setAvailable(!food.isAvailable());
            return this.staffMenuListRepository.save(food);
        }
        throw new RuntimeException("Food not found with id: " + foodId);
    }

    @Transactional
    @CacheEvict(cacheNames = {"allFoods", "availableFoods"}, allEntries = true)
    public StaffMenuList updateFoodAvailability(Long foodId, boolean isAvailable) {
        Optional<StaffMenuList> foodOptional = this.staffMenuListRepository.findById(foodId);

        if (foodOptional.isPresent()) {
            StaffMenuList food = foodOptional.get();
            food.setAvailable(isAvailable);
            return this.staffMenuListRepository.save(food);
        }
        throw new RuntimeException("Food not found with id: " + foodId);
    }

    @Transactional
    @CacheEvict(cacheNames = {"allFoods", "availableFoods"}, allEntries = true)
    public void batchUpdateAvailability(List<Long> foodIds, boolean isAvailable) {
        for (Long id : foodIds) {
            Optional<StaffMenuList> foodOptional = this.staffMenuListRepository.findById(id);
            foodOptional.ifPresent(food -> {
                food.setAvailable(isAvailable);
                this.staffMenuListRepository.save(food);
            });
        }
    }
}