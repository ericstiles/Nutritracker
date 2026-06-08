package com.nutritrack.app.db.migrations;

import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.db.Migration;

public class V5WorkoutTime implements Migration {

    @Override
    public int getVersion() {
        return 5;
    }

    @Override
    public String getDescription() {
        return "Add time column to workout_entries";
    }

    @Override
    public void migrate(SQLiteDatabase db) {
        db.execSQL("ALTER TABLE workout_entries ADD COLUMN time TEXT");
    }
}
