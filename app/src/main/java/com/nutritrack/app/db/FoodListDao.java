package com.nutritrack.app.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.NewFoodListEntry;

import java.util.ArrayList;
import java.util.List;

public class FoodListDao {

    private static final String TAG = "FoodListDao";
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
                 "SELECT name, serving_size, measurement, calories, fat_calories, protein, fiber, net_carbs, default_servings, " +
                 "total_fat, sat_fat, carbohydrates, sugar, cholesterol, sodium, potassium " +
                 "FROM food_list ORDER BY name",
                null);
        try {
            while (cursor.moveToNext()) {
                foods.add(cursorToFood(cursor, false));
            }
        } finally {
            cursor.close();
        }
        return foods;
    }

    public Food findByName(String name) {
        Cursor cursor = db.rawQuery(
                 "SELECT name, serving_size, measurement, calories, fat_calories, protein, fiber, net_carbs, default_servings, " +
                 "total_fat, sat_fat, carbohydrates, sugar, cholesterol, sodium, potassium " +
                 "FROM food_list WHERE name = ?",
                new String[]{name});
        try {
            if (cursor.moveToFirst()) {
                return cursorToFood(cursor, false);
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
                } else {
                    Log.i(TAG, "Skipped import: " + entry.getName());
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

    public List<Food> getNonRecipeFoods() {
        List<Food> foods = new ArrayList<>();
        Cursor cursor = db.rawQuery(
                 "SELECT name, serving_size, measurement, calories, fat_calories, protein, fiber, net_carbs, default_servings, " +
                 "total_fat, sat_fat, carbohydrates, sugar, cholesterol, sodium, potassium " +
                 "FROM food_list WHERE is_recipe = 0 ORDER BY name",
                null);
        try {
            while (cursor.moveToNext()) {
                foods.add(cursorToFood(cursor, false));
            }
        } finally {
            cursor.close();
        }
        return foods;
    }

    public List<Food> getRecipes() {
        List<Food> foods = new ArrayList<>();
        Cursor cursor = db.rawQuery(
                 "SELECT name, serving_size, measurement, calories, fat_calories, protein, fiber, net_carbs, default_servings, " +
                 "total_fat, sat_fat, carbohydrates, sugar, cholesterol, sodium, potassium " +
                 "FROM food_list WHERE is_recipe = 1 ORDER BY name",
                null);
        try {
            while (cursor.moveToNext()) {
                foods.add(cursorToFood(cursor, true));
            }
        } finally {
            cursor.close();
        }
        return foods;
    }

    public int insertRecipe(String name, double calories, double fatCalories, double protein, double fiber, double netCarbs) {
        android.content.ContentValues values = new android.content.ContentValues();
        values.put("name", name);
        values.put("serving_size", 1.0);
        values.put("default_servings", 1.0);
        values.put("measurement", "serving");
        values.put("calories", calories);
        values.put("fat_calories", fatCalories);
        values.put("protein", protein);
        values.put("fiber", fiber);
        values.put("net_carbs", netCarbs);
        values.put("is_recipe", 1);
        return (int) db.insertOrThrow("food_list", null, values);
    }

    public void updateRecipeNutrition(int foodListId, double calories, double fatCalories, double protein, double fiber, double netCarbs) {
        android.content.ContentValues values = new android.content.ContentValues();
        values.put("calories", calories);
        values.put("fat_calories", fatCalories);
        values.put("protein", protein);
        values.put("fiber", fiber);
        values.put("net_carbs", netCarbs);
        db.update("food_list", values, "id = ?", new String[]{String.valueOf(foodListId)});
    }

    public void deleteFoodListItem(int id) {
        Cursor cursor = db.rawQuery("SELECT name FROM food_list WHERE id = ?", new String[]{String.valueOf(id)});
        try {
            if (cursor.moveToFirst()) {
                String name = cursor.getString(0);
                db.delete("meal_quick_picks", "food_name = ?", new String[]{name});
            }
        } finally {
            cursor.close();
        }
        db.delete("food_list", "id = ?", new String[]{String.valueOf(id)});
    }

    public void replaceAllNonRecipeFoods(List<Food> foods) {
        db.beginTransaction();
        try {
            db.delete("food_list", "is_recipe = 0", null);
            for (Food food : foods) {
                insert(foodToEntry(food));
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private NewFoodListEntry foodToEntry(Food food) {
        return new NewFoodListEntry(
                food.getName(), "", food.getServingSize(), food.getServingUnit(),
                food.getCalories(), food.getProtein(), 0, 0,
                food.getCarbs(), food.getCarbs(), food.getFiber(),
                0, 0, 0, 0);
    }

    public void updateDefaultServings(String foodName, double defaultServings) {
        ContentValues values = new ContentValues();
        values.put("default_servings", defaultServings);
        db.update("food_list", values, "name = ?", new String[]{foodName});
    }

    /**
     * Updates an existing food item in the food list.
     * @param id the row id of the food item to update
     * @param entry the new values for the food item
     */
    public void updateFoodItem(int id, NewFoodListEntry entry) {
        ContentValues values = toValues(entry);
        db.update("food_list", values, "id = ?", new String[]{String.valueOf(id)});
    }

    public int getIdByName(String name) {
        Cursor cursor = db.rawQuery("SELECT id FROM food_list WHERE name = ?", new String[]{name});
        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        } finally {
            cursor.close();
        }
        return -1;
    }

    public void deleteByName(String name) {
        int id = getIdByName(name);
        if (id == -1) return;
        deleteFoodListItem(id);
    }

    private Food cursorToFood(Cursor cursor, boolean isRecipe) {
        String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
        double servingSize = cursor.getDouble(cursor.getColumnIndexOrThrow("serving_size"));
        String measurement = cursor.getString(cursor.getColumnIndexOrThrow("measurement"));
        double calories = cursor.getDouble(cursor.getColumnIndexOrThrow("calories"));
        double fatCalories = cursor.getDouble(cursor.getColumnIndexOrThrow("fat_calories"));
        double protein = cursor.getDouble(cursor.getColumnIndexOrThrow("protein"));
        double fiber = cursor.getDouble(cursor.getColumnIndexOrThrow("fiber"));
        double netCarbs = cursor.getDouble(cursor.getColumnIndexOrThrow("net_carbs"));
        double defaultServings = cursor.getDouble(cursor.getColumnIndexOrThrow("default_servings"));
        double totalFat = cursor.getDouble(cursor.getColumnIndexOrThrow("total_fat"));
        double satFat = cursor.getDouble(cursor.getColumnIndexOrThrow("sat_fat"));
        double carbohydrates = cursor.getDouble(cursor.getColumnIndexOrThrow("carbohydrates"));
        double sugar = cursor.getDouble(cursor.getColumnIndexOrThrow("sugar"));
        double cholesterol = cursor.getDouble(cursor.getColumnIndexOrThrow("cholesterol"));
        double sodium = cursor.getDouble(cursor.getColumnIndexOrThrow("sodium"));
        double potassium = cursor.getDouble(cursor.getColumnIndexOrThrow("potassium"));
        return new Food(name, servingSize, measurement, calories, fatCalories, protein,
                totalFat, satFat, carbohydrates, netCarbs, fiber, sugar,
                cholesterol, sodium, potassium, defaultServings, isRecipe);
    }
}