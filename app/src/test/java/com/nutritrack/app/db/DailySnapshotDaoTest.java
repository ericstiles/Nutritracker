package com.nutritrack.app.db;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class DailySnapshotDaoTest {

    private SQLiteDatabase db;
    private DailySnapshotDao dao;

    @Before
    public void setUp() {
        db = SQLiteDatabase.create(null);
        new MigrationRunner(MigrationRegistry.getMigrations()).runMigrations(db);
        dao = new DailySnapshotDao(db);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void getWeightReturnsNullWhenNoRow() {
        assertNull(dao.getWeight("2026-05-31"));
    }

    @Test
    public void getWeightReturnsNullWhenRowExistsButWeightNull() {
        db.execSQL("INSERT INTO daily_snapshots (date) VALUES ('2026-05-31')");
        assertNull(dao.getWeight("2026-05-31"));
    }

    @Test
    public void saveWeightInsertsNewRow() {
        dao.saveWeight("2026-05-31", 185.5);
        assertEquals(185.5, dao.getWeight("2026-05-31"), 0.01);
    }

    @Test
    public void saveWeightUpdatesExistingRowWithoutTouchingOtherColumns() {
        db.execSQL("INSERT INTO daily_snapshots (date, calorie_goal) VALUES ('2026-05-31', 2100)");
        dao.saveWeight("2026-05-31", 185.5);

        assertEquals(185.5, dao.getWeight("2026-05-31"), 0.01);

        Cursor c = db.rawQuery(
                "SELECT calorie_goal FROM daily_snapshots WHERE date = '2026-05-31'", null);
        c.moveToFirst();
        assertEquals(2100, c.getInt(0));
        c.close();
    }

    @Test
    public void saveWeightWithNullClearsValue() {
        dao.saveWeight("2026-05-31", 185.5);
        dao.saveWeight("2026-05-31", null);
        assertNull(dao.getWeight("2026-05-31"));
    }

    @Test
    public void differentDatesAreIndependent() {
        dao.saveWeight("2026-05-31", 185.5);
        dao.saveWeight("2026-06-01", 184.0);

        assertEquals(185.5, dao.getWeight("2026-05-31"), 0.01);
        assertEquals(184.0, dao.getWeight("2026-06-01"), 0.01);
    }

    @Test
    public void getAverageWeightReturnsNullWhenNoRowsInRange() {
        assertNull(dao.getAverageWeight("2026-05-25", "2026-05-31"));
    }

    @Test
    public void getAverageWeightExcludesNullValues() {
        db.execSQL("INSERT INTO daily_snapshots (date) VALUES ('2026-05-25')");
        dao.saveWeight("2026-05-31", 200.0);
        assertEquals(200.0, dao.getAverageWeight("2026-05-25", "2026-05-31"), 0.01);
    }

    @Test
    public void getAverageWeightCalculatesCorrectMeanFromMultipleRows() {
        dao.saveWeight("2026-05-25", 200.0);
        dao.saveWeight("2026-05-28", 210.0);
        dao.saveWeight("2026-05-31", 200.0);
        // AVG(200, 210, 200) = 203.33... rounded to 1dp = 203.3
        assertEquals(203.3, dao.getAverageWeight("2026-05-25", "2026-05-31"), 0.1);
    }

    @Test
    public void getAverageWeightReturnsSingleValueWhenOnlyOneRow() {
        dao.saveWeight("2026-05-28", 185.5);
        assertEquals(185.5, dao.getAverageWeight("2026-05-25", "2026-05-31"), 0.01);
    }

    @Test
    public void getWeightsForDateRangeReturnsEmptyMapWhenNoRows() {
        Map<String, Double> result = dao.getWeightsForDateRange("2026-06-01", "2026-06-07");
        assertTrue(result.isEmpty());
    }

    @Test
    public void getWeightsForDateRangeExcludesNullWeightRows() {
        dao.saveWeight("2026-06-04", null);
        Map<String, Double> result = dao.getWeightsForDateRange("2026-06-01", "2026-06-07");
        assertFalse(result.containsKey("2026-06-04"));
    }

    @Test
    public void getWeightsForDateRangeReturnsOnlyRowsInRange() {
        dao.saveWeight("2026-06-04", 185.0);
        dao.saveWeight("2026-05-25", 180.0);
        Map<String, Double> result = dao.getWeightsForDateRange("2026-06-01", "2026-06-07");
        assertEquals(1, result.size());
        assertEquals(185.0, result.get("2026-06-04"), 0.01);
        assertFalse(result.containsKey("2026-05-25"));
    }

    @Test
    public void getWeightsForDateRangeReturnsAllMatchingRows() {
        dao.saveWeight("2026-06-01", 180.0);
        dao.saveWeight("2026-06-04", 185.0);
        dao.saveWeight("2026-06-07", 190.0);
        Map<String, Double> result = dao.getWeightsForDateRange("2026-06-01", "2026-06-07");
        assertEquals(3, result.size());
        assertEquals(185.0, result.get("2026-06-04"), 0.01);
    }
}
