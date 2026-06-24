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
        insert(date, foodName, servingCount, mealCategory,
                0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
    }

    public void insert(String date, String foodName, double servingCount, MealCategory mealCategory,
                        double caloriesPerServing, double fatCaloriesPerServing, double proteinPerServing,
                        double totalFatPerServing, double satFatPerServing, double carbohydratesPerServing,
                        double netCarbsPerServing, double fiberPerServing, double sugarPerServing,
                        double cholesterolPerServing, double sodiumPerServing, double potassiumPerServing) {
        ContentValues values = new ContentValues();
        values.put("date", date);
        values.put("food_name", foodName);
        values.put("serving_count", servingCount);
        values.put("meal_category", mealCategory.name());
        values.put("calories", caloriesPerServing);
        values.put("fat_calories", fatCaloriesPerServing);
        values.put("protein", proteinPerServing);
        values.put("total_fat", totalFatPerServing);
        values.put("sat_fat", satFatPerServing);
        values.put("carbohydrates", carbohydratesPerServing);
        values.put("net_carbs", netCarbsPerServing);
        values.put("fiber", fiberPerServing);
        values.put("sugar", sugarPerServing);
        values.put("cholesterol", cholesterolPerServing);
        values.put("sodium", sodiumPerServing);
        values.put("potassium", potassiumPerServing);
        db.insertOrThrow("food_entries", null, values);
    }

    public List<SheetEntry> getByDate(String date) {
        List<SheetEntry> entries = new ArrayList<>();
        Cursor cursor = db.rawQuery(
                "SELECT id, food_name, serving_count, meal_category," +
                " calories, fat_calories, protein, total_fat, sat_fat," +
                " carbohydrates, net_carbs, fiber, sugar, cholesterol, sodium, potassium" +
                " FROM food_entries WHERE date = ? ORDER BY id",
                new String[]{date});
        try {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String foodName = cursor.getString(cursor.getColumnIndexOrThrow("food_name"));
                double servingCount = cursor.getDouble(cursor.getColumnIndexOrThrow("serving_count"));
                String mealCategoryName = cursor.getString(cursor.getColumnIndexOrThrow("meal_category"));
                MealCategory mealCategory = MealCategory.valueOf(mealCategoryName);
                double cal = cursor.getDouble(cursor.getColumnIndexOrThrow("calories"));
                double fatCal = cursor.getDouble(cursor.getColumnIndexOrThrow("fat_calories"));
                double protein = cursor.getDouble(cursor.getColumnIndexOrThrow("protein"));
                double totalFat = cursor.getDouble(cursor.getColumnIndexOrThrow("total_fat"));
                double satFat = cursor.getDouble(cursor.getColumnIndexOrThrow("sat_fat"));
                double carbs = cursor.getDouble(cursor.getColumnIndexOrThrow("carbohydrates"));
                double netCarbs = cursor.getDouble(cursor.getColumnIndexOrThrow("net_carbs"));
                double fiber = cursor.getDouble(cursor.getColumnIndexOrThrow("fiber"));
                double sugar = cursor.getDouble(cursor.getColumnIndexOrThrow("sugar"));
                double cholesterol = cursor.getDouble(cursor.getColumnIndexOrThrow("cholesterol"));
                double sodium = cursor.getDouble(cursor.getColumnIndexOrThrow("sodium"));
                double potassium = cursor.getDouble(cursor.getColumnIndexOrThrow("potassium"));
                entries.add(new SheetEntry(foodName, servingCount, mealCategory, id,
                        cal * servingCount, fatCal * servingCount, protein * servingCount,
                        totalFat * servingCount, satFat * servingCount, carbs * servingCount,
                        netCarbs * servingCount, fiber * servingCount, sugar * servingCount,
                        cholesterol * servingCount, sodium * servingCount, potassium * servingCount));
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
                insert(date, e.getFoodName(), e.getActualServings(), e.getMealCategory(),
                        e.getCaloriesPerServing(), e.getFatCaloriesPerServing(), e.getProteinPerServing(),
                        e.getTotalFatPerServing(), e.getSatFatPerServing(), e.getCarbohydratesPerServing(),
                        e.getNetCarbsPerServing(), e.getFiberPerServing(), e.getSugarPerServing(),
                        e.getCholesterolPerServing(), e.getSodiumPerServing(), e.getPotassiumPerServing());
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public DailyTotals getDailyTotals(String date) {
        Cursor cursor = db.rawQuery(
                "SELECT " +
                "  COALESCE(SUM(serving_count * calories), 0) AS calories," +
                "  COALESCE(SUM(serving_count * fat_calories), 0) AS fat_calories," +
                "  COALESCE(SUM(serving_count * protein), 0) AS protein," +
                "  COALESCE(SUM(serving_count * fiber), 0) AS fiber," +
                "  COALESCE(SUM(serving_count * carbohydrates), 0) AS carbs," +
                "  COALESCE(SUM(serving_count * total_fat), 0) AS fat " +
                "FROM food_entries " +
                "WHERE date = ?",
                new String[]{date});
        try {
            if (cursor.moveToFirst()) {
                return new DailyTotals(
                        cursor.getDouble(cursor.getColumnIndexOrThrow("calories")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fat_calories")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("protein")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fiber")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("carbs")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fat"))
                );
            }
        } finally {
            cursor.close();
        }
        Log.w(TAG, "getDailyTotals: no rows returned for date '" + date + "' — returning zero");
        return DailyTotals.zero();
    }

    public Map<String, DailyTotals> getDailyTotalsForDateRange(String startDate, String endDate) {
        Map<String, DailyTotals> result = new LinkedHashMap<>();
        Cursor cursor = db.rawQuery(
                "SELECT date," +
                "  COALESCE(SUM(serving_count * calories), 0) AS calories," +
                "  COALESCE(SUM(serving_count * fat_calories), 0) AS fat_calories," +
                "  COALESCE(SUM(serving_count * protein), 0) AS protein," +
                "  COALESCE(SUM(serving_count * fiber), 0) AS fiber," +
                "  COALESCE(SUM(serving_count * carbohydrates), 0) AS carbs," +
                "  COALESCE(SUM(serving_count * total_fat), 0) AS fat " +
                "FROM food_entries " +
                "WHERE date BETWEEN ? AND ? " +
                "GROUP BY date " +
                "ORDER BY date",
                new String[]{startDate, endDate});
        try {
            while (cursor.moveToNext()) {
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                DailyTotals totals = new DailyTotals(
                        cursor.getDouble(cursor.getColumnIndexOrThrow("calories")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fat_calories")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("protein")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fiber")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("carbs")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fat"))
                );
                result.put(date, totals);
            }
        } finally {
            cursor.close();
        }
        return result;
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
                "SELECT date," +
                "  COALESCE(SUM(serving_count * calories), 0) AS calories," +
                "  COALESCE(SUM(serving_count * fat_calories), 0) AS fat_calories," +
                "  COALESCE(SUM(serving_count * protein), 0) AS protein," +
                "  COALESCE(SUM(serving_count * fiber), 0) AS fiber," +
                "  COALESCE(SUM(serving_count * carbohydrates), 0) AS carbs," +
                "  COALESCE(SUM(serving_count * total_fat), 0) AS fat " +
                "FROM food_entries " +
                "WHERE date BETWEEN ? AND ? " +
                "GROUP BY date",
                new String[]{startDate, endDate});

        Map<String, DailyTotals> byDate = new LinkedHashMap<>();
        try {
            while (cursor.moveToNext()) {
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                byDate.put(date, new DailyTotals(
                        cursor.getDouble(cursor.getColumnIndexOrThrow("calories")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fat_calories")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("protein")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fiber")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("carbs")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fat"))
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
