package com.nutritrack.app.repository;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.db.FoodEntryDao;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.NewFoodListEntry;

import java.util.List;

public class SqliteFoodListRepository {

    private final FoodListDao foodListDao;
    private final FoodEntryDao foodEntryDao;

    public SqliteFoodListRepository(Context context) {
        SQLiteDatabase db = com.nutritrack.app.db.DatabaseProvider.getDatabase(context);
        this.foodListDao = new FoodListDao(db);
        this.foodEntryDao = new FoodEntryDao(db);
    }

    public List<Food> getAllFoods() {
        return foodListDao.getAll();
    }

    public void importBatch(List<NewFoodListEntry> entries) {
        foodListDao.importBatch(entries);
    }

    // Implement update(Food) method
    public void update(Food food) {
        foodListDao.updateRecipeNutrition(foodListDao.getIdByName(food.getName()), food.getCalories(), food.getFatCalories(), food.getProtein(), food.getFiber(), food.getNetCarbs());
    }

    // Implement deleteById(int id) method
    public void deleteById(int id) {
        foodListDao.deleteFoodListItem(id);
    }
}