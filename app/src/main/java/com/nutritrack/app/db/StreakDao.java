package com.nutritrack.app.db;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class StreakDao {

    private final SQLiteDatabase db;

    public StreakDao(SQLiteDatabase db) {
        this.db = db;
    }

    public List<String> getFoodDates() {
        return queryDates("SELECT DISTINCT date FROM food_entries ORDER BY date DESC");
    }

    public List<String> getExerciseDates() {
        return queryDates("SELECT DISTINCT date FROM workout_entries ORDER BY date DESC");
    }

    public List<String> getWeightDates() {
        return queryDates("SELECT date FROM daily_snapshots WHERE weight_lbs IS NOT NULL ORDER BY date DESC");
    }

    private List<String> queryDates(String sql) {
        List<String> dates = new ArrayList<>();
        Cursor cursor = db.rawQuery(sql, null);
        try {
            while (cursor.moveToNext()) {
                dates.add(cursor.getString(0));
            }
        } finally {
            cursor.close();
        }
        return dates;
    }
}
