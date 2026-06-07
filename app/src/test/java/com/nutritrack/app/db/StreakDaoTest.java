package com.nutritrack.app.db;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class StreakDaoTest {

    private SQLiteDatabase db;
    private StreakDao dao;

    @Before
    public void setUp() {
        db = SQLiteDatabase.create(null);
        new MigrationRunner(MigrationRegistry.getMigrations()).runMigrations(db);
        dao = new StreakDao(db);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void getFoodDates_emptyTable_returnsEmptyList() {
        assertTrue(dao.getFoodDates().isEmpty());
    }

    @Test
    public void getFoodDates_returnsDistinctDatesSortedDescending() {
        insertFood("2026-06-05");
        insertFood("2026-06-07");
        insertFood("2026-06-07"); // duplicate date
        insertFood("2026-06-06");

        List<String> dates = dao.getFoodDates();
        assertEquals(3, dates.size());
        assertEquals("2026-06-07", dates.get(0));
        assertEquals("2026-06-06", dates.get(1));
        assertEquals("2026-06-05", dates.get(2));
    }

    @Test
    public void getExerciseDates_emptyTable_returnsEmptyList() {
        assertTrue(dao.getExerciseDates().isEmpty());
    }

    @Test
    public void getExerciseDates_returnsDistinctDatesSortedDescending() {
        insertWorkout("2026-06-05");
        insertWorkout("2026-06-07");
        insertWorkout("2026-06-07"); // duplicate date

        List<String> dates = dao.getExerciseDates();
        assertEquals(2, dates.size());
        assertEquals("2026-06-07", dates.get(0));
        assertEquals("2026-06-05", dates.get(1));
    }

    @Test
    public void getWeightDates_emptyTable_returnsEmptyList() {
        assertTrue(dao.getWeightDates().isEmpty());
    }

    @Test
    public void getWeightDates_excludesNullWeightRows() {
        insertSnapshot("2026-06-07", 180.0);
        insertSnapshot("2026-06-06", null);   // null weight — must be excluded
        insertSnapshot("2026-06-05", 179.5);

        List<String> dates = dao.getWeightDates();
        assertEquals(2, dates.size());
        assertEquals("2026-06-07", dates.get(0));
        assertEquals("2026-06-05", dates.get(1));
    }

    @Test
    public void getWeightDates_sortedDescending() {
        insertSnapshot("2026-06-05", 180.0);
        insertSnapshot("2026-06-07", 181.0);

        List<String> dates = dao.getWeightDates();
        assertEquals("2026-06-07", dates.get(0));
        assertEquals("2026-06-05", dates.get(1));
    }

    private void insertFood(String date) {
        ContentValues v = new ContentValues();
        v.put("date", date);
        v.put("food_name", "TestFood");
        v.put("serving_count", 1.0);
        v.put("meal_category", "BREAKFAST");
        db.insertOrThrow("food_entries", null, v);
    }

    private void insertWorkout(String date) {
        ContentValues v = new ContentValues();
        v.put("date", date);
        v.put("workout_type", "BURPEES");
        v.put("value", "20");
        db.insertOrThrow("workout_entries", null, v);
    }

    private void insertSnapshot(String date, Double weightLbs) {
        ContentValues v = new ContentValues();
        v.put("date", date);
        if (weightLbs == null) {
            v.putNull("weight_lbs");
        } else {
            v.put("weight_lbs", weightLbs);
        }
        db.insertOrThrow("daily_snapshots", null, v);
    }
}
