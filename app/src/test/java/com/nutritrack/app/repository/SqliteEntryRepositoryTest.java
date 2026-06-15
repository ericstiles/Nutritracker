package com.nutritrack.app.repository;

import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.db.FoodEntryDao;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.db.MigrationRegistry;
import com.nutritrack.app.db.MigrationRunner;
import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.NewFoodListEntry;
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
public class SqliteEntryRepositoryTest {

    private SQLiteDatabase db;
    private SqliteEntryRepository repo;

    @Before
    public void setUp() {
        db = SQLiteDatabase.create(null);
        new MigrationRunner(MigrationRegistry.getMigrations()).runMigrations(db);
        db.execSQL("INSERT INTO food_list (name, calories, fat_calories, protein, fiber, net_carbs, serving_size) " +
                "VALUES ('Apple', 95, 3, 0.5, 4.4, 25, 1)");
        FoodEntryDao entryDao = new FoodEntryDao(db);
        FoodListDao foodListDao = new FoodListDao(db);
        repo = new SqliteEntryRepository(entryDao, foodListDao);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void insertEntryShouldPersistFoodEntry() throws Exception {
        FoodEntry entry = new FoodEntry("Apple", 1.0, MealCategory.BREAKFAST);
        repo.insertEntry(entry, "2026-05-17");
        List<SheetEntry> entries = repo.getEntries("2026-05-17");
        assertEquals(1, entries.size());
        assertEquals("Apple", entries.get(0).getFoodName());
    }

    @Test
    public void insertEntryUsesTabNameAsDate() throws Exception {
        FoodEntry entry = new FoodEntry("Apple", 2.0, MealCategory.LUNCH);
        repo.insertEntry(entry, "2026-05-18");
        assertTrue(repo.getEntries("2026-05-17").isEmpty());
        assertEquals(1, repo.getEntries("2026-05-18").size());
    }

    @Test
    public void ensureDailyTabExistsIsNoOp() throws Exception {
        repo.ensureDailyTabExists("2026-05-17");
        assertTrue(repo.getEntries("2026-05-17").isEmpty());
    }

    @Test
    public void getDailyTotalsReturnsSummedNutrition() throws Exception {
        FoodEntry entry = new FoodEntry("Apple", 2.0, MealCategory.BREAKFAST,
                95.0, 3.0, 0.5, 0, 0, 0, 25.0, 4.4, 0, 0, 0, 0);
        repo.insertEntry(entry, "2026-05-17");
        DailyTotals totals = repo.getDailyTotals("2026-05-17");
        assertNotNull(totals);
        assertEquals(190.0, totals.getCalories(), 0.01);
    }

    @Test
    public void getDailyTotalsReturnsZeroForEmptyDate() throws Exception {
        DailyTotals totals = repo.getDailyTotals("2026-01-01");
        assertNotNull(totals);
        assertEquals(0.0, totals.getCalories(), 0.001);
    }

    @Test
    public void addFoodToListWritesToFoodListTable() throws Exception {
        NewFoodListEntry newEntry = new NewFoodListEntry(
                "Banana", "Fruit", 118.0, "grams",
                105.0, 1.3, 0.4, 0.1, 27.0, 27.0, 3.1, 14.0,
                0.0, 1.0, 422.0);
        repo.addFoodToList(newEntry);
        FoodListDao dao = new FoodListDao(db);
        assertNotNull(dao.findByName("Banana"));
    }

    @Test
    public void getEntriesReturnsEmptyListWhenNoEntries() throws Exception {
        List<SheetEntry> entries = repo.getEntries("2026-01-01");
        assertTrue(entries.isEmpty());
    }

    @Test
    public void updateEntryChangesServingAndMeal() throws Exception {
        FoodEntry entry = new FoodEntry("Apple", 1.0, MealCategory.BREAKFAST);
        repo.insertEntry(entry, "2026-05-17");
        SheetEntry original = repo.getEntries("2026-05-17").get(0);
        repo.updateEntry("2026-05-17", original, 3.0, MealCategory.DINNER);
        SheetEntry updated = repo.getEntries("2026-05-17").get(0);
        assertEquals(3.0, updated.getServingCount(), 0.001);
        assertEquals(MealCategory.DINNER, updated.getMealCategory());
    }

    @Test
    public void deleteEntryRemovesRow() throws Exception {
        FoodEntry entry = new FoodEntry("Apple", 1.0, MealCategory.BREAKFAST);
        repo.insertEntry(entry, "2026-05-17");
        SheetEntry original = repo.getEntries("2026-05-17").get(0);
        repo.deleteEntry("2026-05-17", original);
        assertTrue(repo.getEntries("2026-05-17").isEmpty());
    }

    @Test
    public void getWeeklyTotalsReturnsSevenEntries() throws Exception {
        FoodEntry entry = new FoodEntry("Apple", 1.0, MealCategory.BREAKFAST);
        repo.insertEntry(entry, "2026-05-17");
        List<DailyTotals> weekly = repo.getWeeklyTotals("2026-05-17");
        assertEquals(7, weekly.size());
    }
}
