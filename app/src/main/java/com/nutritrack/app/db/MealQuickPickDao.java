package com.nutritrack.app.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.model.MealCategory;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class MealQuickPickDao {

    private final SQLiteDatabase db;

    public MealQuickPickDao(SQLiteDatabase db) {
        this.db = db;
    }

    public void setQuickPick(String foodName, MealCategory category) {
        if (foodName == null || foodName.isEmpty()) {
            throw new IllegalArgumentException("foodName must not be empty");
        }
        ContentValues values = new ContentValues();
        values.put("food_name", foodName);
        values.put("meal_category", category.name());
        db.insertWithOnConflict("meal_quick_picks", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    public List<String> getQuickPicksForMeal(MealCategory category) {
        List<String> result = new ArrayList<>();
        try (Cursor cursor = db.query(
                "meal_quick_picks",
                new String[]{"food_name"},
                "meal_category = ?",
                new String[]{category.name()},
                null, null, "food_name ASC")) {
            while (cursor.moveToNext()) {
                result.add(cursor.getString(0));
            }
        }
        return result;
    }

    public void removeQuickPick(String foodName, MealCategory category) {
        db.delete("meal_quick_picks",
                "food_name = ? AND meal_category = ?",
                new String[]{foodName, category.name()});
    }

    public void removeAllForFood(String foodName) {
        db.delete("meal_quick_picks", "food_name = ?", new String[]{foodName});
    }

    public Map<MealCategory, List<String>> getAllQuickPicks() {
        Map<MealCategory, List<String>> result = new EnumMap<>(MealCategory.class);
        try (Cursor cursor = db.query(
                "meal_quick_picks",
                new String[]{"food_name", "meal_category"},
                null, null, null, null,
                "meal_category ASC, food_name ASC")) {
            while (cursor.moveToNext()) {
                String foodName = cursor.getString(0);
                String categoryName = cursor.getString(1);
                MealCategory category;
                try {
                    category = MealCategory.valueOf(categoryName);
                } catch (IllegalArgumentException e) {
                    continue;
                }
                result.computeIfAbsent(category, k -> new ArrayList<>()).add(foodName);
            }
        }
        return result;
    }
}
