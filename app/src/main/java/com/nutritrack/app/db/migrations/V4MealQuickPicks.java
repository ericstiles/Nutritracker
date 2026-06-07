package com.nutritrack.app.db.migrations;

import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.db.Migration;

public class V4MealQuickPicks implements Migration {

    @Override
    public int getVersion() {
        return 4;
    }

    @Override
    public String getDescription() {
        return "Create meal_quick_picks table";
    }

    @Override
    public void migrate(SQLiteDatabase db) {
        db.execSQL(
            "CREATE TABLE meal_quick_picks (" +
            "  food_name     TEXT NOT NULL," +
            "  meal_category TEXT NOT NULL," +
            "  PRIMARY KEY (food_name, meal_category)" +
            ")"
        );
    }
}
