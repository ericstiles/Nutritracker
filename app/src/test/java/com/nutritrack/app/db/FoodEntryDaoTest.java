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
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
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
    public void shouldComputeDailyTotalsFromSnapshot() {
        dao.insert("2026-05-17", "Apple", 2.0, MealCategory.BREAKFAST,
                95.0, 3.0, 0.5, 0.3, 0.1, 25.0, 20.6, 4.4, 18.0, 0.0, 1.0, 195.0);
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

    @Test
    public void insert_persistsAllTwelveNutritionColumns() {
        dao.insert("2026-05-17", "Greek Yogurt", 1.0, MealCategory.BREAKFAST,
                100.0, 10.0, 17.0, 1.0, 0.5, 7.0, 6.0, 1.0, 5.0, 12.0, 60.0, 200.0);

        android.database.Cursor c = db.rawQuery(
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
    public void getByDate_returnsSheetEntryWithNonZeroNutritionTotals() {
        // Per-serving values; serving_count = 2.0 → SheetEntry totals must be doubled
        dao.insert("2026-05-17", "Banana", 2.0, MealCategory.BREAKFAST,
                105, 3.6, 1.3, 0.4, 0.1, 27, 24, 3.1, 14, 0, 1, 422);

        List<SheetEntry> entries = dao.getByDate("2026-05-17");
        assertEquals(1, entries.size());
        SheetEntry entry = entries.get(0);

        assertEquals(210.0, entry.getCaloriesTotal(), 0.001);
        assertEquals(7.2, entry.getFatCaloriesTotal(), 0.001);
        assertEquals(2.6, entry.getProteinTotal(), 0.001);
        assertEquals(0.8, entry.getTotalFatTotal(), 0.001);
        assertEquals(0.2, entry.getSatFatTotal(), 0.001);
        assertEquals(54.0, entry.getCarbohydratesTotal(), 0.001);
        assertEquals(48.0, entry.getNetCarbsTotal(), 0.001);
        assertEquals(6.2, entry.getFiberTotal(), 0.001);
        assertEquals(28.0, entry.getSugarTotal(), 0.001);
        assertEquals(0.0, entry.getCholesterolTotal(), 0.001);
        assertEquals(2.0, entry.getSodiumTotal(), 0.001);
        assertEquals(844.0, entry.getPotassiumTotal(), 0.001);
    }

    @Test
    public void dailyTotals_unaffectedByLaterChangesToFoodList() {
        db.execSQL("INSERT INTO food_list (name, calories, fat_calories, protein, fiber, net_carbs, serving_size) " +
                   "VALUES ('My Chicken Bowl', 500, 90, 40, 5, 30, 1)");
        dao.insert("2026-05-17", "My Chicken Bowl", 1.0, MealCategory.LUNCH,
                500.0, 90.0, 40.0, 10.0, 3.0, 30.0, 25.0, 5.0, 2.0, 100.0, 600.0, 700.0);

        DailyTotals before = dao.getDailyTotals("2026-05-17");
        assertEquals(500.0, before.getCalories(), 0.01);
        assertEquals(40.0, before.getProtein(), 0.01);

        // Editing or deleting the food_list row must NOT change the entry's snapshot
        db.execSQL("UPDATE food_list SET calories=650, protein=42 WHERE name='My Chicken Bowl'");
        db.execSQL("DELETE FROM food_list WHERE name='My Chicken Bowl'");

        DailyTotals after = dao.getDailyTotals("2026-05-17");
        assertEquals("Historical entry retains its original snapshot",
                500.0, after.getCalories(), 0.01);
        assertEquals("Historical entry retains its original snapshot",
                40.0, after.getProtein(), 0.01);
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
    public void getDailyTotals_fatCaloriesUsesSnapshotNotDerived() {
        // fat_calories snapshot = 284.0; total_fat = 31.5 → derived would be 31.5*9=283.5
        // The SQL must return the stored fat_calories value, not a derived one
        dao.insert("2026-06-15", "TestMeal", 1.0, MealCategory.BREAKFAST,
                300.0, 284.0, 25.0, 31.5, 5.0, 20.0, 15.0, 5.0, 2.0, 0.0, 0.0, 0.0);
        DailyTotals totals = dao.getDailyTotals("2026-06-15");
        assertEquals(284.0, totals.getFatCalories(), 0.01);
    }

    @Test
    public void fiberColumn_storesActualFiberNotSatFat() {
        // sat_fat param = 11.0 (position 9), fiber param = 22.0 (position 12)
        dao.insert("2026-06-15", "TestFood", 1.0, MealCategory.BREAKFAST,
                200.0, 50.0, 10.0, 20.0, 11.0, 30.0, 25.0, 22.0, 5.0, 0.0, 0.0, 0.0);

        android.database.Cursor c = db.rawQuery(
                "SELECT sat_fat, fiber FROM food_entries WHERE food_name='TestFood'", null);
        assertTrue(c.moveToFirst());
        assertEquals(11.0, c.getDouble(c.getColumnIndexOrThrow("sat_fat")), 0.01);
        assertEquals(22.0, c.getDouble(c.getColumnIndexOrThrow("fiber")), 0.01);
        c.close();

        DailyTotals totals = dao.getDailyTotals("2026-06-15");
        assertEquals(22.0, totals.getFiber(), 0.01);
    }

    @Test
    public void getDailyTotals_fiberDistinctFromSatFat() {
        dao.insert("2026-06-15", "FoodA", 1.0, MealCategory.BREAKFAST,
                200.0, 50.0, 10.0, 20.0, 11.0, 30.0, 25.0, 22.0, 5.0, 0.0, 0.0, 0.0);
        dao.insert("2026-06-15", "FoodB", 1.0, MealCategory.LUNCH,
                200.0, 50.0, 10.0, 20.0, 11.0, 30.0, 25.0, 22.0, 5.0, 0.0, 0.0, 0.0);
        DailyTotals totals = dao.getDailyTotals("2026-06-15");
        assertEquals(44.0, totals.getFiber(), 0.01);
    }

    @Test
    public void getByDate_includesNutritionSnapshot() {
        dao.insert("2026-06-15", "SnapFood", 2.0, MealCategory.BREAKFAST,
                100.0, 10.0, 20.0, 5.0, 2.0, 15.0, 12.0, 3.0, 1.0, 0.0, 100.0, 200.0);
        SheetEntry entry = dao.getByDate("2026-06-15").get(0);
        assertEquals("caloriesTotal = 100 * 2", 200.0, entry.getCaloriesTotal(), 0.01);
        assertEquals("fiberTotal = 3 * 2", 6.0, entry.getFiberTotal(), 0.01);
        assertEquals("satFatTotal = 2 * 2", 4.0, entry.getSatFatTotal(), 0.01);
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

    @Test
    public void getDailyTotals_shouldAggregateCarbsAndFat() {
        dao.insert("2026-06-17", "Pasta", 2.0, MealCategory.LUNCH,
                350.0, 40.0, 12.0, 5.0, 1.5, 65.0, 60.0, 5.0, 3.0, 0.0, 200.0, 100.0);
        dao.insert("2026-06-17", "Chicken", 1.0, MealCategory.LUNCH,
                165.0, 33.0, 31.0, 3.6, 1.0, 0.0, 0.0, 0.0, 0.0, 85.0, 74.0, 256.0);

        DailyTotals totals = dao.getDailyTotals("2026-06-17");
        // Pasta: carbs=65*2=130, fat=5*2=10; Chicken: carbs=0*1=0, fat=3.6*1=3.6
        assertEquals(130.0, totals.getCarbs(), 0.01);
        assertEquals(13.6, totals.getFat(), 0.01);
    }

    @Test
    public void getDailyTotals_shouldReturnZeroCarbsAndFatForEmptyDate() {
        DailyTotals totals = dao.getDailyTotals("2026-06-17");
        assertEquals(0.0, totals.getCarbs(), 0.001);
        assertEquals(0.0, totals.getFat(), 0.001);
    }

    @Test
    public void getWeeklyTotals_shouldAggregateCarbsAndFatPerDay() {
        dao.insert("2026-06-16", "Pasta", 1.0, MealCategory.LUNCH,
                350.0, 40.0, 12.0, 5.0, 1.5, 65.0, 60.0, 5.0, 3.0, 0.0, 200.0, 100.0);
        dao.insert("2026-06-17", "Chicken", 2.0, MealCategory.DINNER,
                165.0, 33.0, 31.0, 3.6, 1.0, 0.0, 0.0, 0.0, 0.0, 85.0, 74.0, 256.0);

        List<DailyTotals> weekly = dao.getWeeklyTotals("2026-06-17");
        assertEquals(7, weekly.size());

        // 2026-06-16 is index 5 (6th day in the 2026-06-11..2026-06-17 range)
        DailyTotals day16 = weekly.get(5);
        assertEquals(65.0, day16.getCarbs(), 0.01);
        assertEquals(5.0, day16.getFat(), 0.01);

        // 2026-06-17 is index 6 (last day)
        DailyTotals day17 = weekly.get(6);
        assertEquals(0.0, day17.getCarbs(), 0.01);
        assertEquals(7.2, day17.getFat(), 0.01);
    }

    @Test
    public void getDailyTotalsForDateRange_returnsMapOfDateToTotals() {
        dao.insert("2026-06-15", "Apple", 2.0, MealCategory.BREAKFAST,
                95.0, 3.0, 0.5, 0.3, 0.1, 25.0, 20.6, 4.4, 18.0, 0.0, 1.0, 195.0);
        dao.insert("2026-06-16", "Chicken", 1.0, MealCategory.LUNCH,
                165.0, 33.0, 31.0, 3.6, 1.0, 0.0, 0.0, 0.0, 0.0, 85.0, 74.0, 256.0);
        dao.insert("2026-06-16", "Pasta", 1.0, MealCategory.DINNER,
                350.0, 40.0, 12.0, 5.0, 1.5, 65.0, 60.0, 5.0, 3.0, 0.0, 200.0, 100.0);

        Map<String, DailyTotals> result = dao.getDailyTotalsForDateRange("2026-06-15", "2026-06-16");

        assertEquals(2, result.size());
        assertTrue(result.containsKey("2026-06-15"));
        assertTrue(result.containsKey("2026-06-16"));
        assertEquals(190.0, result.get("2026-06-15").getCalories(), 0.01);
        assertEquals(515.0, result.get("2026-06-16").getCalories(), 0.01);
        assertEquals(43.0, result.get("2026-06-16").getProtein(), 0.01);
    }

    @Test
    public void getDailyTotalsForDateRange_excludesDatesWithNoEntries() {
        dao.insert("2026-06-15", "Apple", 1.0, MealCategory.BREAKFAST,
                95.0, 3.0, 0.5, 0.3, 0.1, 25.0, 20.6, 4.4, 18.0, 0.0, 1.0, 195.0);

        Map<String, DailyTotals> result = dao.getDailyTotalsForDateRange("2026-06-14", "2026-06-16");

        assertEquals(1, result.size());
        assertTrue(result.containsKey("2026-06-15"));
        assertFalse(result.containsKey("2026-06-14"));
        assertFalse(result.containsKey("2026-06-16"));
    }

    @Test
    public void getDailyTotalsForDateRange_returnsEmptyMapWhenNoData() {
        Map<String, DailyTotals> result = dao.getDailyTotalsForDateRange("2026-01-01", "2026-01-31");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
