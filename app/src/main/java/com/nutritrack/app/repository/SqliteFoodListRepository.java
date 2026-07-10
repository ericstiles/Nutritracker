package com.nutritrack.app.repository;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.Food;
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

    public void update(int id, double newServingCount)
     {
         foodListDao.updateRecipeNutrition(id, 0, 0, 0, 0, 0); // TODO: Implement actual update logic
     }

    // Add other methods as needed
}