package com.nutritrack.app.repository;

import android.content.Context;  // Import Context
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.NonNull;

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

    // Implement update method (stub)
    public void update(@NonNull Food food) {
        throw new UnsupportedOperationException("Update not implemented.");
    }

    // Implement deleteById method (stub)
    public void deleteById(int id) {
        throw new UnsupportedOperationException("Delete by ID not implemented.");
    }
}