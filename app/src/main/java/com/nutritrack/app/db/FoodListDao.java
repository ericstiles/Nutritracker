package com.nutritrack.app.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.NewFoodListEntry;

import java.util.ArrayList;
import java.util.List;

public class FoodListDao {

    private final SQLiteDatabase db;

    public FoodListDao(SQLiteDatabase db) {
        this.db = db;
    }

    public void insert(NewFoodListEntry entry) {
        db.insertWithOnConflict("food_list", null, toValues(entry), SQLiteDatabase.CONFLICT_IGNORE);
    }

    public List<Food> getAll() {
        List<Food> foods = new ArrayList<>();
        Cursor cursor = db.rawQuery(
                "SELECT name, serving_size, measurement, calories, fat_calories, protein, fiber, net_carbs, default_servings " +
                "FROM food_list ORDER BY name",
                null);
        try {
            while (cursor.moveToNext()) {
                foods.add(cursorToFood(cursor));
            }
        } finally {
            cursor.close();
        }
        return foods;
    }

    public Food findByName(String name) {
        Cursor cursor = db.rawQuery(
                "SELECT name, serving_size, measurement, calories, fat_calories, protein, fiber, net_carbs, default_servings " +
                "FROM food_list WHERE name = ?",
                new String[]{name});
        try {
            if (cursor.moveToFirst()) {
                return cursorToFood(cursor);
            }
        } finally {
            cursor.close();
        }
        return null;
    }

    public int importBatch(List<NewFoodListEntry> entries) {
        int inserted = 0;
        db.beginTransaction();
        try {
            for (NewFoodListEntry entry : entries) {
                long rowId = db.insertWithOnConflict("food_list", null, toValues(entry), SQLiteDatabase.CONFLICT_IGNORE);
                if (rowId != -1) {
                    inserted++;
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return inserted;
    }

    private ContentValues toValues(NewFoodListEntry entry) {
        ContentValues values = new ContentValues();
        values.put("name", entry.getName());
        values.put("category", entry.getCategory());
        values.put("serving_size", entry.getServingSize());
        values.put("default_servings", entry.getServingSize());
        values.put("measurement", entry.getMeasurement());
        values.put("calories", entry.getCalories());
        values.put("fat_calories", entry.getFatCalories());
        values.put("protein", entry.getProtein());
        values.put("total_fat", entry.getTotalFat());
        values.put("sat_fat", entry.getSatFat());
        values.put("net_carbs", entry.getNetCarbs());
        values.put("carbohydrates", entry.getCarbohydrates());
        values.put("fiber", entry.getFiber());
        values.put("sugar", entry.getSugar());
        values.put("cholesterol", entry.getCholesterol());
        values.put("sodium", entry.getSodium());
        values.put("potassium", entry.getPotassium());
        return values;
    }

    private Food cursorToFood(Cursor cursor) {
        String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
        double servingSize = cursor.getDouble(cursor.getColumnIndexOrThrow("serving_size"));
        String measurement = cursor.getString(cursor.getColumnIndexOrThrow("measurement"));
        double calories = cursor.getDouble(cursor.getColumnIndexOrThrow("calories"));
        double fatCalories = cursor.getDouble(cursor.getColumnIndexOrThrow("fat_calories"));
        double protein = cursor.getDouble(cursor.getColumnIndexOrThrow("protein"));
        double fiber = cursor.getDouble(cursor.getColumnIndexOrThrow("fiber"));
        double netCarbs = cursor.getDouble(cursor.getColumnIndexOrThrow("net_carbs"));
        double defaultServings = cursor.getDouble(cursor.getColumnIndexOrThrow("default_servings"));
        return new Food(name, servingSize, measurement, calories, fatCalories, protein, fiber, netCarbs, defaultServings);
    }
}
