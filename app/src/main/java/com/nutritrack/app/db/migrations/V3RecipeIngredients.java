package com.nutritrack.app.db.migrations;

import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.db.Migration;

public class V3RecipeIngredients implements Migration {

    @Override
    public int getVersion() {
        return 3;
    }

    @Override
    public String getDescription() {
        return "Add is_recipe column to food_list and create recipe_ingredients table";
    }

    @Override
    public void migrate(SQLiteDatabase db) {
        db.execSQL("ALTER TABLE food_list ADD COLUMN is_recipe INTEGER NOT NULL DEFAULT 0");

        db.execSQL(
            "CREATE TABLE recipe_ingredients (" +
            "  id                      INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  recipe_food_list_id     INTEGER NOT NULL," +
            "  ingredient_food_list_id INTEGER NOT NULL," +
            "  serving_count           REAL    NOT NULL DEFAULT 1.0," +
            "  UNIQUE(recipe_food_list_id, ingredient_food_list_id)" +
            ")"
        );

        db.execSQL(
            "CREATE INDEX idx_recipe_ingredients_recipe ON recipe_ingredients(recipe_food_list_id)"
        );
    }
}
