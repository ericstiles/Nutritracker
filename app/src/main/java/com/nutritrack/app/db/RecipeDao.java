package com.nutritrack.app.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.RecipeIngredient;

import java.util.ArrayList;
import java.util.List;

public class RecipeDao {

    private final SQLiteDatabase db;

    public RecipeDao(SQLiteDatabase db) {
        this.db = db;
    }

    public void insertIngredient(int recipeFoodListId, int ingredientFoodListId, double servingCount) {
        ContentValues values = new ContentValues();
        values.put("recipe_food_list_id", recipeFoodListId);
        values.put("ingredient_food_list_id", ingredientFoodListId);
        values.put("serving_count", servingCount);
        db.insertWithOnConflict("recipe_ingredients", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    public List<RecipeIngredient> getIngredients(int recipeFoodListId) {
        List<RecipeIngredient> ingredients = new ArrayList<>();
        Cursor cursor = db.rawQuery(
                "SELECT ri.serving_count, fl.name, fl.serving_size, fl.measurement, " +
                "fl.calories, fl.fat_calories, fl.protein, fl.fiber, fl.net_carbs, fl.default_servings " +
                "FROM recipe_ingredients ri " +
                "JOIN food_list fl ON ri.ingredient_food_list_id = fl.id " +
                "WHERE ri.recipe_food_list_id = ?",
                new String[]{String.valueOf(recipeFoodListId)});
        try {
            while (cursor.moveToNext()) {
                double servingCount = cursor.getDouble(cursor.getColumnIndexOrThrow("serving_count"));
                Food food = new Food(
                        cursor.getString(cursor.getColumnIndexOrThrow("name")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("serving_size")),
                        cursor.getString(cursor.getColumnIndexOrThrow("measurement")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("calories")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fat_calories")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("protein")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fiber")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("net_carbs")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("default_servings"))
                );
                ingredients.add(new RecipeIngredient(food, servingCount));
            }
        } finally {
            cursor.close();
        }
        return ingredients;
    }

    public void deleteIngredientsForRecipe(int recipeFoodListId) {
        db.delete("recipe_ingredients", "recipe_food_list_id = ?",
                new String[]{String.valueOf(recipeFoodListId)});
    }
}
