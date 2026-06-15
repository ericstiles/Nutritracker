package com.nutritrack.app.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class V6FoodEntryNutritionSnapshotMigrationTest {

    private SQLiteDatabase db;

    @Before
    public void setUp() {
        db = SQLiteDatabase.create(null);
        List<Migration> all = MigrationRegistry.getMigrations();
        MigrationRunner runner = new MigrationRunner(all.subList(0, 5));
        runner.runMigrations(db);

        // food_list row with known nutrition
        ContentValues foodList = new ContentValues();
        foodList.put("name", "Greek Yogurt");
        foodList.put("category", "Dairy");
        foodList.put("serving_size", 1.0);
        foodList.put("default_servings", 1.0);
        foodList.put("measurement", "cup");
        foodList.put("calories", 100.0);
        foodList.put("fat_calories", 10.0);
        foodList.put("protein", 17.0);
        foodList.put("total_fat", 1.0);
        foodList.put("sat_fat", 0.5);
        foodList.put("net_carbs", 6.0);
        foodList.put("carbohydrates", 7.0);
        foodList.put("fiber", 1.0);
        foodList.put("sugar", 5.0);
        foodList.put("cholesterol", 12.0);
        foodList.put("sodium", 60.0);
        foodList.put("potassium", 200.0);
        long foodListId = db.insertOrThrow("food_list", null, foodList);

        // food_entries row referencing it by name
        ContentValues entry = new ContentValues();
        entry.put("date", "2026-06-14");
        entry.put("food_name", "Greek Yogurt");
        entry.put("serving_count", 1.0);
        entry.put("meal_category", "Breakfast");
        db.insertOrThrow("food_entries", null, entry);

        // food_entries row with no matching food_list row
        ContentValues orphanEntry = new ContentValues();
        orphanEntry.put("date", "2026-06-14");
        orphanEntry.put("food_name", "Deleted Food");
        orphanEntry.put("serving_count", 2.0);
        orphanEntry.put("meal_category", "Lunch");
        db.insertOrThrow("food_entries", null, orphanEntry);

        // recipe_ingredients row referencing the food_list row by id
        ContentValues ingredient = new ContentValues();
        ingredient.put("recipe_food_list_id", 999);
        ingredient.put("ingredient_food_list_id", foodListId);
        ingredient.put("serving_count", 1.0);
        db.insertOrThrow("recipe_ingredients", null, ingredient);

        // run V6
        MigrationRunner v6Runner = new MigrationRunner(all.subList(5, 6));
        v6Runner.runMigrations(db);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void allTwelveColumnsExistOnFoodEntries() {
        Set<String> cols = getColumns("food_entries");
        assertTrue(cols.contains("calories"));
        assertTrue(cols.contains("fat_calories"));
        assertTrue(cols.contains("protein"));
        assertTrue(cols.contains("total_fat"));
        assertTrue(cols.contains("sat_fat"));
        assertTrue(cols.contains("carbohydrates"));
        assertTrue(cols.contains("net_carbs"));
        assertTrue(cols.contains("fiber"));
        assertTrue(cols.contains("sugar"));
        assertTrue(cols.contains("cholesterol"));
        assertTrue(cols.contains("sodium"));
        assertTrue(cols.contains("potassium"));
    }

    @Test
    public void matchingEntryBackfilledFromFoodList() {
        Cursor c = db.rawQuery(
            "SELECT * FROM food_entries WHERE food_name = 'Greek Yogurt'", null);
        assertTrue(c.moveToFirst());
        assertEquals(100.0, c.getDouble(c.getColumnIndexOrThrow("calories")), 0.01);
        assertEquals(10.0, c.getDouble(c.getColumnIndexOrThrow("fat_calories")), 0.01);
        assertEquals(17.0, c.getDouble(c.getColumnIndexOrThrow("protein")), 0.01);
        assertEquals(1.0, c.getDouble(c.getColumnIndexOrThrow("total_fat")), 0.01);
        assertEquals(0.5, c.getDouble(c.getColumnIndexOrThrow("sat_fat")), 0.01);
        assertEquals(7.0, c.getDouble(c.getColumnIndexOrThrow("carbohydrates")), 0.01);
        assertEquals(6.0, c.getDouble(c.getColumnIndexOrThrow("net_carbs")), 0.01);
        assertEquals(1.0, c.getDouble(c.getColumnIndexOrThrow("fiber")), 0.01);
        assertEquals(5.0, c.getDouble(c.getColumnIndexOrThrow("sugar")), 0.01);
        assertEquals(12.0, c.getDouble(c.getColumnIndexOrThrow("cholesterol")), 0.01);
        assertEquals(60.0, c.getDouble(c.getColumnIndexOrThrow("sodium")), 0.01);
        assertEquals(200.0, c.getDouble(c.getColumnIndexOrThrow("potassium")), 0.01);
        c.close();
    }

    @Test
    public void orphanEntryDefaultsToZero() {
        Cursor c = db.rawQuery(
            "SELECT * FROM food_entries WHERE food_name = 'Deleted Food'", null);
        assertTrue(c.moveToFirst());
        assertEquals(0.0, c.getDouble(c.getColumnIndexOrThrow("calories")), 0.01);
        assertEquals(0.0, c.getDouble(c.getColumnIndexOrThrow("fat_calories")), 0.01);
        assertEquals(0.0, c.getDouble(c.getColumnIndexOrThrow("protein")), 0.01);
        assertEquals(0.0, c.getDouble(c.getColumnIndexOrThrow("total_fat")), 0.01);
        assertEquals(0.0, c.getDouble(c.getColumnIndexOrThrow("sat_fat")), 0.01);
        assertEquals(0.0, c.getDouble(c.getColumnIndexOrThrow("carbohydrates")), 0.01);
        assertEquals(0.0, c.getDouble(c.getColumnIndexOrThrow("net_carbs")), 0.01);
        assertEquals(0.0, c.getDouble(c.getColumnIndexOrThrow("fiber")), 0.01);
        assertEquals(0.0, c.getDouble(c.getColumnIndexOrThrow("sugar")), 0.01);
        assertEquals(0.0, c.getDouble(c.getColumnIndexOrThrow("cholesterol")), 0.01);
        assertEquals(0.0, c.getDouble(c.getColumnIndexOrThrow("sodium")), 0.01);
        assertEquals(0.0, c.getDouble(c.getColumnIndexOrThrow("potassium")), 0.01);
        c.close();
    }

    @Test
    public void recipeIngredientNameBackfilledFromFoodList() {
        Set<String> cols = getColumns("recipe_ingredients");
        assertTrue(cols.contains("ingredient_name"));

        Cursor c = db.rawQuery(
            "SELECT ingredient_name FROM recipe_ingredients WHERE recipe_food_list_id = 999", null);
        assertTrue(c.moveToFirst());
        assertEquals("Greek Yogurt", c.getString(c.getColumnIndexOrThrow("ingredient_name")));
        c.close();
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Set<String> getColumns(String table) {
        Set<String> cols = new HashSet<>();
        Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null);
        while (c.moveToNext()) {
            cols.add(c.getString(c.getColumnIndexOrThrow("name")));
        }
        c.close();
        return cols;
    }
}
