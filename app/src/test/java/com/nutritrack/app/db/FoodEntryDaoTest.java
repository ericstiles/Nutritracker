package com.nutritrack.app.db;

import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.SheetEntry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class FoodEntryDaoTest {

    private SQLiteDatabase db;
    private FoodEntryDao dao;

    @Before
    public void setUp() {
        db = SQLiteDatabase.create(null);
        new MigrationRunner(MigrationRegistry.getMigrations()).runMigrations(db);
        // Seed food_list so getDailyTotals join works
        db.execSQL("INSERT INTO food_list (name, calories, fat_calories, protein, fiber, net_carbs, serving_size) " +
                   "VALUES ('Apple', 95, 3, 0.5, 4.4, 25, 1)");
        dao = new FoodEntryDao(db);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void shouldInsertFoodEntry() {
        dao.insert("2026-05-17", "Apple", 1.0, MealCategory.BREAKFAST);
        List<SheetEntry> entries = dao.getByDate("2026-05-17");
        assertEquals(1, entries.size());
        assertEquals("Apple", entries.get(0).getFoodName());
    }

    @Test
    public void shouldReturnEmptyListForDateWithNoEntries() {
        List<SheetEntry> entries = dao.getByDate("2026-01-01");
        assertTrue(entries.isEmpty());
    }

    @Test
    public void shouldReturnEntriesOnlyForRequestedDate() {
        dao.insert("2026-05-17", "Apple", 1.0, MealCategory.BREAKFAST);
        dao.insert("2026-05-18", "Apple", 2.0, MealCategory.LUNCH);
        List<SheetEntry> entries = dao.getByDate("2026-05-17");
        assertEquals(1, entries.size());
        assertEquals(1.0, entries.get(0).getServingCount(), 0.001);
    }

    @Test
    public void shouldMapMealCategoryCorrectly() {
        dao.insert("2026-05-17", "Apple", 1.0, MealCategory.LUNCH);
        List<SheetEntry> entries = dao.getByDate("2026-05-17");
        assertEquals(MealCategory.LUNCH, entries.get(0).getMealCategory());
    }

    @Test
    public void shouldUseRowIdAsRowIndex() {
        dao.insert("2026-05-17", "Apple", 1.0, MealCategory.BREAKFAST);
        List<SheetEntry> entries = dao.getByDate("2026-05-17");
        assertTrue(entries.get(0).getRowIndex() > 0);
    }

    @Test
    public void shouldUpdateEntryServingAndMeal() {
        dao.insert("2026-05-17", "Apple", 1.0, MealCategory.BREAKFAST);
        SheetEntry entry = dao.getByDate("2026-05-17").get(0);
        dao.update(entry.getRowIndex(), 2.5, MealCategory.DINNER);
        SheetEntry updated = dao.getByDate("2026-05-17").get(0);
        assertEquals(2.5, updated.getServingCount(), 0.001);
        assertEquals(MealCategory.DINNER, updated.getMealCategory());
    }

    @Test
    public void shouldDeleteEntryById() {
        dao.insert("2026-05-17", "Apple", 1.0, MealCategory.BREAKFAST);
        SheetEntry entry = dao.getByDate("2026-05-17").get(0);
        dao.delete(entry.getRowIndex());
        assertTrue(dao.getByDate("2026-05-17").isEmpty());
    }

    @Test
    public void shouldComputeDailyTotalsFromFoodList() {
        dao.insert("2026-05-17", "Apple", 2.0, MealCategory.BREAKFAST);
        DailyTotals totals = dao.getDailyTotals("2026-05-17");
        assertNotNull(totals);
        assertEquals(190.0, totals.getCalories(), 0.01);
        assertEquals(1.0, totals.getProtein(), 0.01);
    }

    @Test
    public void shouldReturnZeroDailyTotalsForEmptyDate() {
        DailyTotals totals = dao.getDailyTotals("2026-01-01");
        assertNotNull(totals);
        assertEquals(0.0, totals.getCalories(), 0.001);
    }

    // Editing a recipe's nutrition in food_list retroactively changes historical daily totals
    // because getDailyTotals() is a live JOIN — no nutrition snapshot is stored in food_entries.
    @Test
    public void editingFoodListNutrition_retroactivelyAffectsHistoricalDailyTotals() {
        db.execSQL("INSERT INTO food_list (name, calories, fat_calories, protein, fiber, net_carbs, serving_size) " +
                   "VALUES ('My Chicken Bowl', 500, 90, 40, 5, 30, 1)");
        dao.insert("2026-05-17", "My Chicken Bowl", 1.0, MealCategory.LUNCH);

        DailyTotals before = dao.getDailyTotals("2026-05-17");
        assertEquals(500.0, before.getCalories(), 0.01);
        assertEquals(40.0, before.getProtein(), 0.01);

        // Simulate editing the recipe: add extra rice (+150 cal, +2g protein)
        db.execSQL("UPDATE food_list SET calories=650, protein=42 WHERE name='My Chicken Bowl'");

        DailyTotals after = dao.getDailyTotals("2026-05-17");
        assertEquals("Historical entry now reflects updated recipe nutrition",
                650.0, after.getCalories(), 0.01);
        assertEquals("Historical entry now reflects updated recipe nutrition",
                42.0, after.getProtein(), 0.01);
    }

    @Test
    public void deleteAllForDate_removesOnlyTargetDate() {
        dao.insert("2026-05-17", "Apple", 1.0, MealCategory.BREAKFAST);
        dao.insert("2026-05-17", "Apple", 2.0, MealCategory.LUNCH);
        dao.insert("2026-05-18", "Apple", 1.0, MealCategory.BREAKFAST);

        dao.deleteAllForDate("2026-05-17");

        assertTrue("target date entries should be gone", dao.getByDate("2026-05-17").isEmpty());
        assertEquals("other date entries must be unaffected", 1, dao.getByDate("2026-05-18").size());
    }

    @Test
    public void replaceAll_atomicallyReplacesEntriesForDate() {
        dao.insert("2026-05-17", "Apple", 1.0, MealCategory.BREAKFAST);
        dao.insert("2026-05-18", "Apple", 1.0, MealCategory.BREAKFAST);

        List<FoodEntry> newEntries = new java.util.ArrayList<>();
        newEntries.add(new FoodEntry("Apple", 3.0, MealCategory.DINNER));

        dao.replaceAll("2026-05-17", newEntries);

        List<SheetEntry> result = dao.getByDate("2026-05-17");
        assertEquals(1, result.size());
        assertEquals(3.0, result.get(0).getServingCount(), 0.001);
        assertEquals(MealCategory.DINNER, result.get(0).getMealCategory());
        assertEquals("other date must be unaffected", 1, dao.getByDate("2026-05-18").size());
    }

    @Test
    public void shouldReturnWeeklyTotalsForSevenDays() {
        dao.insert("2026-05-17", "Apple", 1.0, MealCategory.BREAKFAST);
        dao.insert("2026-05-16", "Apple", 1.0, MealCategory.BREAKFAST);
        List<DailyTotals> weekly = dao.getWeeklyTotals("2026-05-17");
        assertNotNull(weekly);
        // Should have entries for 2026-05-11 through 2026-05-17
        assertEquals(7, weekly.size());
    }
}
