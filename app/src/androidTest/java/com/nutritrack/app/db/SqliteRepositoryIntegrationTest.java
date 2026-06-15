package com.nutritrack.app.db;

import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.NewFoodListEntry;
import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.model.WorkoutEntry;
import com.nutritrack.app.model.WorkoutType;
import com.nutritrack.app.repository.SqliteEntryRepository;
import com.nutritrack.app.repository.SqliteWorkoutRepository;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Instrumented integration test: runs on a real Android device or emulator.
 * Verifies that the SQLite repository layer correctly persists and retrieves data
 * using Android's real SQLite implementation (not the JVM stub).
 *
 * Run with: ./gradlew connectedAndroidTest
 */
@RunWith(AndroidJUnit4.class)
public class SqliteRepositoryIntegrationTest {

    private static final String TEST_DATE = "2026-05-17";
    private static final String OTHER_DATE = "2026-05-18";

    private SQLiteDatabase db;
    private SqliteEntryRepository entryRepo;
    private SqliteWorkoutRepository workoutRepo;
    private FoodListDao foodListDao;

    @Before
    public void setUp() {
        db = SQLiteDatabase.create(null); // in-memory DB backed by real Android SQLite
        NutriTrackDatabase.createSchema(db);

        FoodEntryDao foodEntryDao = new FoodEntryDao(db);
        WorkoutEntryDao workoutEntryDao = new WorkoutEntryDao(db);
        foodListDao = new FoodListDao(db);
        entryRepo = new SqliteEntryRepository(foodEntryDao, foodListDao);
        workoutRepo = new SqliteWorkoutRepository(workoutEntryDao);

        foodListDao.insert(new NewFoodListEntry(
                "Apple", "Fruit", 118.0, "grams",
                95.0, 0.5, 0.3, 0.1, 25.0, 25.0, 4.4, 10.0,
                0.0, 1.0, 200.0));
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void foodEntryRoundTrip() throws Exception {
        entryRepo.insertEntry(new FoodEntry("Apple", 1.0, MealCategory.BREAKFAST), TEST_DATE);

        List<SheetEntry> results = entryRepo.getEntries(TEST_DATE);
        assertEquals(1, results.size());
        assertEquals("Apple", results.get(0).getFoodName());
        assertEquals(1.0, results.get(0).getServingCount(), 0.001);
        assertEquals(MealCategory.BREAKFAST, results.get(0).getMealCategory());
        assertTrue(results.get(0).getRowIndex() > 0);
    }

    @Test
    public void foodEntryDateIsolation() throws Exception {
        entryRepo.insertEntry(new FoodEntry("Apple", 1.0, MealCategory.BREAKFAST), TEST_DATE);
        entryRepo.insertEntry(new FoodEntry("Apple", 2.0, MealCategory.LUNCH), OTHER_DATE);

        assertEquals(1, entryRepo.getEntries(TEST_DATE).size());
        assertEquals(1, entryRepo.getEntries(OTHER_DATE).size());
        assertEquals(1.0, entryRepo.getEntries(TEST_DATE).get(0).getServingCount(), 0.001);
        assertEquals(2.0, entryRepo.getEntries(OTHER_DATE).get(0).getServingCount(), 0.001);
    }

    @Test
    public void dailyTotalsComputedFromEntrySnapshot() throws Exception {
        // Per-068, totals are computed from the nutrition snapshot stored on the
        // entry itself (not a food_list lookup) — 2 servings x 95 cal/serving.
        entryRepo.insertEntry(new FoodEntry("Apple", 2.0, MealCategory.BREAKFAST,
                95.0, 0, 0.5, 0.3, 0.1, 25.0, 25.0, 4.4, 10.0, 0.0, 1.0, 200.0), TEST_DATE);

        DailyTotals totals = entryRepo.getDailyTotals(TEST_DATE);
        assertNotNull(totals);
        assertEquals(190.0, totals.getCalories(), 0.01);
    }

    @Test
    public void updateEntryPersists() throws Exception {
        entryRepo.insertEntry(new FoodEntry("Apple", 1.0, MealCategory.BREAKFAST), TEST_DATE);
        SheetEntry original = entryRepo.getEntries(TEST_DATE).get(0);

        entryRepo.updateEntry(TEST_DATE, original, 3.0, MealCategory.DINNER);

        SheetEntry updated = entryRepo.getEntries(TEST_DATE).get(0);
        assertEquals(3.0, updated.getServingCount(), 0.001);
        assertEquals(MealCategory.DINNER, updated.getMealCategory());
    }

    @Test
    public void deleteEntryPersists() throws Exception {
        entryRepo.insertEntry(new FoodEntry("Apple", 1.0, MealCategory.BREAKFAST), TEST_DATE);
        SheetEntry entry = entryRepo.getEntries(TEST_DATE).get(0);

        entryRepo.deleteEntry(TEST_DATE, entry);

        assertTrue(entryRepo.getEntries(TEST_DATE).isEmpty());
    }

    @Test
    public void workoutEntryRoundTrip() throws Exception {
        workoutRepo.appendWorkout(new WorkoutEntry(TEST_DATE, WorkoutType.WALKING, "2.5"));

        List<WorkoutEntry> results = new WorkoutEntryDao(db).getByDate(TEST_DATE);
        assertEquals(1, results.size());
        assertEquals(WorkoutType.WALKING, results.get(0).getWorkoutType());
        assertEquals("2.5", results.get(0).getValue());
    }

    @Test
    public void workoutEntryDateIsolation() throws Exception {
        workoutRepo.appendWorkout(new WorkoutEntry(TEST_DATE, WorkoutType.WALKING, "2.0"));
        workoutRepo.appendWorkout(new WorkoutEntry(OTHER_DATE, WorkoutType.BURPEES, "20"));

        assertEquals(1, new WorkoutEntryDao(db).getByDate(TEST_DATE).size());
        assertEquals(1, new WorkoutEntryDao(db).getByDate(OTHER_DATE).size());
    }

    @Test
    public void weeklyTotalsReturnSevenDays() throws Exception {
        entryRepo.insertEntry(new FoodEntry("Apple", 1.0, MealCategory.BREAKFAST), TEST_DATE);
        List<DailyTotals> weekly = entryRepo.getWeeklyTotals(TEST_DATE);
        assertEquals(7, weekly.size());
    }

    @Test
    public void ensureDailyTabExistsIsNoOp() throws Exception {
        entryRepo.ensureDailyTabExists(TEST_DATE);
        assertTrue(entryRepo.getEntries(TEST_DATE).isEmpty());
    }
}
