package com.nutritrack.app.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.HashMap;
import java.util.Map;

public class DailySnapshotDao {

    private final SQLiteDatabase db;

    public DailySnapshotDao(SQLiteDatabase db) {
        this.db = db;
    }

    public Double getWeight(String date) {
        Cursor c = db.rawQuery(
                "SELECT weight_lbs FROM daily_snapshots WHERE date = ?",
                new String[]{date});
        try {
            if (!c.moveToFirst() || c.isNull(0)) {
                return null;
            }
            return c.getDouble(0);
        } finally {
            c.close();
        }
    }

    public void saveWeight(String date, Double weightLbs) {
        boolean rowExists = rowExistsForDate(date);
        if (rowExists) {
            ContentValues values = new ContentValues();
            if (weightLbs == null) {
                values.putNull("weight_lbs");
            } else {
                values.put("weight_lbs", weightLbs);
            }
            db.update("daily_snapshots", values, "date = ?", new String[]{date});
        } else {
            ContentValues values = new ContentValues();
            values.put("date", date);
            if (weightLbs == null) {
                values.putNull("weight_lbs");
            } else {
                values.put("weight_lbs", weightLbs);
            }
            db.insert("daily_snapshots", null, values);
        }
    }

    public Double getAverageWeight(String startDate, String endDate) {
        Cursor c = db.rawQuery(
                "SELECT ROUND(AVG(weight_lbs), 1) FROM daily_snapshots" +
                " WHERE date >= ? AND date <= ? AND weight_lbs IS NOT NULL",
                new String[]{startDate, endDate});
        try {
            if (!c.moveToFirst() || c.isNull(0)) {
                return null;
            }
            return c.getDouble(0);
        } finally {
            c.close();
        }
    }

    public Map<String, Double> getWeightsForDateRange(String startDate, String endDate) {
        Map<String, Double> result = new HashMap<>();
        Cursor c = db.rawQuery(
                "SELECT date, weight_lbs FROM daily_snapshots" +
                " WHERE date >= ? AND date <= ? AND weight_lbs IS NOT NULL",
                new String[]{startDate, endDate});
        try {
            while (c.moveToNext()) {
                result.put(c.getString(0), c.getDouble(1));
            }
        } finally {
            c.close();
        }
        return result;
    }

    private boolean rowExistsForDate(String date) {
        Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM daily_snapshots WHERE date = ?",
                new String[]{date});
        try {
            c.moveToFirst();
            return c.getInt(0) > 0;
        } finally {
            c.close();
        }
    }
}
