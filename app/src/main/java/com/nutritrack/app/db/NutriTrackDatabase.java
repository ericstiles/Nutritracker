package com.nutritrack.app.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class NutriTrackDatabase extends SQLiteOpenHelper {

    public static final String DB_NAME = "nutritrack.db";
    public static final int DB_VERSION = 1;

    public NutriTrackDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createSchema(db);
    }

    public static void createSchema(SQLiteDatabase db) {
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

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Add migration blocks here as schema evolves:
        // if (oldVersion < 2) { db.execSQL("ALTER TABLE ..."); }
    }
}
