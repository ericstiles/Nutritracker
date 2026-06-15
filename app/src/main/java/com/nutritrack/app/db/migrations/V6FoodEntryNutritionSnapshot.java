package com.nutritrack.app.db.migrations;

import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.db.Migration;

public class V6FoodEntryNutritionSnapshot implements Migration {

    private static final String[] NUTRITION_COLUMNS = {
            "calories", "fat_calories", "protein", "total_fat", "sat_fat",
            "carbohydrates", "net_carbs", "fiber", "sugar", "cholesterol",
            "sodium", "potassium"
    };

    @Override
    public int getVersion() {
        return 6;
    }

    @Override
    public String getDescription() {
        return "Snapshot per-serving nutrition onto food_entries and ingredient_name onto recipe_ingredients";
    }

    @Override
    public void migrate(SQLiteDatabase db) {
        for (String column : NUTRITION_COLUMNS) {
            db.execSQL("ALTER TABLE food_entries ADD COLUMN " + column + " REAL NOT NULL DEFAULT 0");
        }

        for (String column : NUTRITION_COLUMNS) {
            db.execSQL(
                "UPDATE food_entries " +
                "SET " + column + " = (SELECT fl." + column + " FROM food_list fl WHERE fl.name = food_entries.food_name) " +
                "WHERE EXISTS (SELECT 1 FROM food_list fl WHERE fl.name = food_entries.food_name)");
        }

        db.execSQL("ALTER TABLE recipe_ingredients ADD COLUMN ingredient_name TEXT");
        db.execSQL(
            "UPDATE recipe_ingredients " +
            "SET ingredient_name = COALESCE(" +
            "  (SELECT fl.name FROM food_list fl WHERE fl.id = recipe_ingredients.ingredient_food_list_id), " +
            "  'Unknown ingredient')");
    }
}
