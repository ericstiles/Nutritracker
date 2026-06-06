package com.nutritrack.app.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.SheetEntry;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.LinkedHashMap;

public class FoodEntryDao {

    private static final String TAG = "FoodEntryDao";
    private static final int DAYS_IN_WEEK = 7;

    private final SQLiteDatabase db;

    public FoodEntryDao(SQLiteDatabase db) {
        this.db = db;
    }

    public void insert(String date, String foodName, double servingCount, MealCategory mealCategory) {
        ContentValues values = new ContentValues();
        values.put("date", date);
        values.put("food_name", foodName);
        values.put("serving_count", servingCount);
        values.put("meal_category", mealCategory.name());
        db.insertOrThrow("food_entries", null, values);
    }

    public List<SheetEntry> getByDate(String date) {
        List<SheetEntry> entries = new ArrayList<>();
        Cursor cursor = db.rawQuery(
                "SELECT id, food_name, serving_count, meal_category FROM food_entries WHERE date = ? ORDER BY id",
                new String[]{date});
        try {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String foodName = cursor.getString(cursor.getColumnIndexOrThrow("food_name"));
                double servingCount = cursor.getDouble(cursor.getColumnIndexOrThrow("serving_count"));
                String mealCategoryName = cursor.getString(cursor.getColumnIndexOrThrow("meal_category"));
                MealCategory mealCategory = MealCategory.valueOf(mealCategoryName);
                entries.add(new SheetEntry(foodName, servingCount, mealCategory, id));
            }
        } finally {
            cursor.close();
        }
        return entries;
    }

    public void update(int id, double newServingCount, MealCategory newMealCategory) {
        ContentValues values = new ContentValues();
        values.put("serving_count", newServingCount);
        values.put("meal_category", newMealCategory.name());
        db.update("food_entries", values, "id = ?", new String[]{String.valueOf(id)});
    }

    public void delete(int id) {
        db.delete("food_entries", "id = ?", new String[]{String.valueOf(id)});
    }

    public void deleteAllForDate(String date) {
        db.delete("food_entries", "date = ?", new String[]{date});
    }

    public void replaceAll(String date, List<FoodEntry> entries) {
        db.beginTransaction();
        try {
            deleteAllForDate(date);
            for (FoodEntry e : entries) {
                insert(date, e.getFoodName(), e.getActualServings(), e.getMealCategory());
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public DailyTotals getDailyTotals(String date) {
        Cursor cursor = db.rawQuery(
                "SELECT " +
                "  COALESCE(SUM(fe.serving_count * fl.calories), 0) AS calories," +
                "  COALESCE(SUM(fe.serving_count * fl.fat_calories), 0) AS fat_calories," +
                "  COALESCE(SUM(fe.serving_count * fl.protein), 0) AS protein," +
                "  COALESCE(SUM(fe.serving_count * fl.fiber), 0) AS fiber " +
                "FROM food_entries fe " +
                "LEFT JOIN food_list fl ON fe.food_name = fl.name " +
                "WHERE fe.date = ?",
                new String[]{date});
        try {
            if (cursor.moveToFirst()) {
                return new DailyTotals(
                        cursor.getDouble(cursor.getColumnIndexOrThrow("calories")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fat_calories")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("protein")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fiber"))
                );
            }
        } finally {
            cursor.close();
        }
        Log.w(TAG, "getDailyTotals: no rows returned for date '" + date + "' — returning zero");
        return DailyTotals.zero();
    }

    public List<DailyTotals> getWeeklyTotals(String endDate) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        List<DailyTotals> weekly = new ArrayList<>(DAYS_IN_WEEK);
        String startDate;
        try {
            Calendar cal = Calendar.getInstance();
            cal.setTime(sdf.parse(endDate));
            cal.add(Calendar.DAY_OF_YEAR, -(DAYS_IN_WEEK - 1));
            startDate = sdf.format(cal.getTime());
        } catch (ParseException e) {
            Log.e(TAG, "getWeeklyTotals: invalid date format '" + endDate + "'", e);
            for (int i = 0; i < DAYS_IN_WEEK; i++) {
                weekly.add(DailyTotals.zero());
            }
            return weekly;
        }

        Cursor cursor = db.rawQuery(
                "SELECT fe.date," +
                "  COALESCE(SUM(fe.serving_count * fl.calories), 0) AS calories," +
                "  COALESCE(SUM(fe.serving_count * fl.fat_calories), 0) AS fat_calories," +
                "  COALESCE(SUM(fe.serving_count * fl.protein), 0) AS protein," +
                "  COALESCE(SUM(fe.serving_count * fl.fiber), 0) AS fiber " +
                "FROM food_entries fe " +
                "LEFT JOIN food_list fl ON fe.food_name = fl.name " +
                "WHERE fe.date BETWEEN ? AND ? " +
                "GROUP BY fe.date",
                new String[]{startDate, endDate});

        Map<String, DailyTotals> byDate = new LinkedHashMap<>();
        try {
            while (cursor.moveToNext()) {
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                byDate.put(date, new DailyTotals(
                        cursor.getDouble(cursor.getColumnIndexOrThrow("calories")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fat_calories")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("protein")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fiber"))
                ));
            }
        } finally {
            cursor.close();
        }

        // Return one entry per day in ascending order, zero-filling missing days
        Calendar cal = Calendar.getInstance();
        try {
            cal.setTime(sdf.parse(startDate));
        } catch (ParseException e) {
            Log.e(TAG, "getWeeklyTotals: failed to re-parse startDate", e);
        }
        for (int i = 0; i < DAYS_IN_WEEK; i++) {
            String date = sdf.format(cal.getTime());
            weekly.add(byDate.containsKey(date) ? byDate.get(date) : DailyTotals.zero());
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        return weekly;
    }
}
