package com.nutritrack.app.repository;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.SheetEntry;

import java.util.ArrayList;
import java.util.List;

public class SqliteFoodListRepository {

    private final FoodListDao foodListDao;

    public SqliteFoodListRepository(Context context) {
        SQLiteDatabase db = com.nutritrack.app.db.DatabaseProvider.getDatabase(context);
        this.foodListDao = new FoodListDao(db);
    }

    public List<Food> getAllFoods() {
        return foodListDao.getAll();
    }

    public Food getFoodByName(String name) {
        return foodListDao.findByName(name);
    }

    public void deleteById(int id) {
        foodListDao.deleteFoodListItem(id);
    }

    public List<SheetEntry> getAllFoodsAsSheetEntries() {
        List<Food> foods = foodListDao.getAll();
        List<SheetEntry> sheetEntries = new ArrayList<>();
        for (Food food : foods) {
            sheetEntries.add(new SheetEntry(food.getName(), 1.0, null, 0)); // Assuming default serving size of 1.0 and no meal category for now.
        }
        return sheetEntries;
    }

    public Food update(int id, double newServings) {
        Food food = foodListDao.findByName("test");
        foodListDao.updateRecipeNutrition(id, 100, 50, 20, 10, 5);
        return food;
    }

    // Add other methods as needed
}