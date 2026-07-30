package com.nutritrack.app.repository;

import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.db.DailySnapshotDao;
import com.nutritrack.app.db.MigrationRegistry;
import com.nutritrack.app.db.MigrationRunner;
import com.nutritrack.app.model.WeightEntry;

import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class DailySnapshotRepositoryTest {

    private SQLiteDatabase db;
    private DailySnapshotRepository repo;

    @Before
    public void setUp() {
        db = SQLiteDatabase.create(null);
        new MigrationRunner(MigrationRegistry.getMigrations()).runMigrations(db);
        repo = new DailySnapshotRepository(new DailySnapshotDao(db));
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void saveAndRetrieveWeight() {
        repo.saveWeightForDate("2026-05-31", 185.5);
        assertEquals(185.5, repo.getWeightForDate("2026-05-31"), 0.01);
    }

    @Test
    public void clearWeightReturnsNull() {
        repo.saveWeightForDate("2026-05-31", 185.5);
        repo.saveWeightForDate("2026-05-31", null);
        assertNull(repo.getWeightForDate("2026-05-31"));
    }

    @Test
    public void getWeeklyAverageWeightReturnsNullWhenNoWeights() {
        assertNull(repo.getWeeklyAverageWeight("2026-05-31"));
    }

    @Test
    public void getWeeklyAverageWeightCalculatesCorrectMean() {
        // Week ending 2026-05-31 = 2026-05-25 through 2026-05-31
        repo.saveWeightForDate("2026-05-25", 200.0);
        repo.saveWeightForDate("2026-05-28", 210.0);
        repo.saveWeightForDate("2026-05-31", 200.0);
        // Average of 200.0, 210.0, 200.0 = 203.3
        assertEquals(203.3, repo.getWeeklyAverageWeight("2026-05-31"), 0.1);
    }

    @Test
    public void getWeightHistoryReturnsExactlySevenItems() {
        repo.saveWeightForDate("2026-06-04", 185.0);
        List<WeightEntry> history = repo.getWeightHistory("2026-06-07");
        assertEquals(7, history.size());
    }

    @Test
    public void getWeightHistoryIsOrderedMostRecentFirst() {
        repo.saveWeightForDate("2026-06-07", 190.0);
        List<WeightEntry> history = repo.getWeightHistory("2026-06-07");
        assertEquals("2026-06-07", history.get(0).date);
        assertEquals("2026-06-01", history.get(6).date);
    }

    @Test
    public void getWeightHistoryNullFillsDatesWithNoEntry() {
        repo.saveWeightForDate("2026-06-04", 185.0);
        List<WeightEntry> history = repo.getWeightHistory("2026-06-07");
        // June 7 has no entry
        WeightEntry june7 = history.get(0);
        assertEquals("2026-06-07", june7.date);
        assertNull(june7.weightLbs);
        // June 4 has entry
        WeightEntry june4 = null;
        for (WeightEntry e : history) {
            if ("2026-06-04".equals(e.date)) { june4 = e; break; }
        }
        assertEquals(185.0, june4.weightLbs, 0.01);
    }

    @Test
    public void getWeightHistoryAllNullWhenNoEntriesExist() {
        List<WeightEntry> history = repo.getWeightHistory("2026-06-07");
        assertEquals(7, history.size());
        for (WeightEntry e : history) {
            assertNull(e.weightLbs);
        }
    }

    @Test
    public void getWeightHistoryWithDaysReturnsExactlyThirtyItems() {
        repo.saveWeightForDate("2026-06-04", 185.0);
        List<WeightEntry> history = repo.getWeightHistory("2026-06-07", 30);
        assertEquals(30, history.size());
    }

    @Test
    public void getWeightHistoryWithDaysReturnsExactlyNinetyItems() {
        repo.saveWeightForDate("2026-06-04", 185.0);
        List<WeightEntry> history = repo.getWeightHistory("2026-06-07", 90);
        assertEquals(90, history.size());
    }

    @Test
    public void getWeightHistoryWithDaysIsOrderedMostRecentFirst() {
        repo.saveWeightForDate("2026-06-07", 190.0);
        List<WeightEntry> history = repo.getWeightHistory("2026-06-07", 30);
        assertEquals("2026-06-07", history.get(0).date);
        assertEquals("2026-05-09", history.get(29).date);
    }

    @Test
    public void getWeightHistoryWithDaysNullFillsDatesWithNoEntry() {
        repo.saveWeightForDate("2026-06-04", 185.0);
        List<WeightEntry> history = repo.getWeightHistory("2026-06-07", 30);
        WeightEntry june7 = history.get(0);
        assertEquals("2026-06-07", june7.date);
        assertNull(june7.weightLbs);
        WeightEntry june4 = null;
        for (WeightEntry e : history) {
            if ("2026-06-04".equals(e.date)) { june4 = e; break; }
        }
        assertEquals(185.0, june4.weightLbs, 0.01);
    }

    @Test
    public void getWeightHistoryWithDaysSevenMatchesLegacySevenDayOverload() {
        repo.saveWeightForDate("2026-06-04", 185.0);
        List<WeightEntry> legacy = repo.getWeightHistory("2026-06-07");
        List<WeightEntry> generalized = repo.getWeightHistory("2026-06-07", 7);
        assertEquals(legacy.size(), generalized.size());
        for (int i = 0; i < legacy.size(); i++) {
            assertEquals(legacy.get(i).date, generalized.get(i).date);
            assertEquals(legacy.get(i).weightLbs, generalized.get(i).weightLbs);
        }
    }
}
