package com.nutritrack.app.service;

import android.util.Log;

import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.NewFoodListEntry;
import com.nutritrack.app.repository.FoodRepository;

import java.util.ArrayList;
import java.util.List;

public class SheetsImportService {

    private static final String TAG = "SheetsImportService";
    private static final double CALORIES_PER_GRAM_FAT = 9.0;

    private final FoodRepository sheetsRepo;
    private final FoodListDao foodListDao;

    public SheetsImportService(FoodRepository sheetsRepo, FoodListDao foodListDao) {
        this.sheetsRepo = sheetsRepo;
        this.foodListDao = foodListDao;
    }

    public int importFoodList() throws Exception {
        sheetsRepo.refreshFoodList();
        List<Food> foods = sheetsRepo.getFoodList();
        if (foods.isEmpty()) {
            return 0;
        }
        List<NewFoodListEntry> entries = new ArrayList<>(foods.size());
        for (Food food : foods) {
            entries.add(toEntry(food));
        }
        int count = foodListDao.importBatch(entries);
        Log.d(TAG, "importFoodList: imported " + count + " of " + foods.size() + " items");
        return count;
    }

    private static NewFoodListEntry toEntry(Food food) {
        double totalFat = food.getFatCalories() / CALORIES_PER_GRAM_FAT;
        return new NewFoodListEntry(
                food.getName(),
                "",                         // category not available from Sheets food list
                food.getServingSize(),
                food.getServingUnit(),
                food.getCalories(),
                food.getProtein(),
                totalFat,
                0,                          // satFat not available
                food.getCarbs(),            // carbs maps to netCarbs
                food.getCarbs(),            // carbohydrates same as carbs
                food.getFiber(),
                0,                          // sugar not available
                0,                          // cholesterol not available
                0,                          // sodium not available
                0                           // potassium not available
        );
    }
}
