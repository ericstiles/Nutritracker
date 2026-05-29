package com.nutritrack.app.db.migrations;

import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.db.Migration;

public class V1InitialSchema implements Migration {

    @Override
    public int getVersion() {
        return 1;
    }

    @Override
    public String getDescription() {
        return "Initial schema";
    }

    @Override
    public void migrate(SQLiteDatabase db) {
        db.execSQL(
            "CREATE TABLE food_entries (" +
            "  id            INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  date          TEXT NOT NULL," +
            "  food_name     TEXT NOT NULL," +
            "  serving_count REAL NOT NULL," +
            "  meal_category TEXT NOT NULL" +
            ")"
        );
        db.execSQL("CREATE INDEX idx_food_entries_date ON food_entries(date)");

        db.execSQL(
            "CREATE TABLE workout_entries (" +
            "  id           INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  date         TEXT NOT NULL," +
            "  workout_type TEXT NOT NULL," +
            "  value        TEXT NOT NULL" +
            ")"
        );
        db.execSQL("CREATE INDEX idx_workout_entries_date ON workout_entries(date)");

        db.execSQL(
            "CREATE TABLE food_list (" +
            "  id               INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  name             TEXT NOT NULL UNIQUE," +
            "  category         TEXT," +
            "  serving_size     REAL," +
            "  default_servings REAL," +
            "  measurement      TEXT," +
            "  calories         REAL," +
            "  fat_calories     REAL," +
            "  protein          REAL," +
            "  total_fat        REAL," +
            "  sat_fat          REAL," +
            "  net_carbs        REAL," +
            "  carbohydrates    REAL," +
            "  fiber            REAL," +
            "  sugar            REAL," +
            "  cholesterol      REAL," +
            "  sodium           REAL," +
            "  potassium        REAL" +
            ")"
        );
    }
}
