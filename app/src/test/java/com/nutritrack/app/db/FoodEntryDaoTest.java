package com.nutritrack.app.db;

import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.model.DailyTotals;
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
