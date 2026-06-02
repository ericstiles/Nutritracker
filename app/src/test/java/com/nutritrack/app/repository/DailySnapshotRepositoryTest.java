package com.nutritrack.app.repository;

import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.db.DailySnapshotDao;
import com.nutritrack.app.db.MigrationRegistry;
import com.nutritrack.app.db.MigrationRunner;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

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
}
