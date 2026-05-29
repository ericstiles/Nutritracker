package com.nutritrack.app.repository;

import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.db.MigrationRegistry;
import com.nutritrack.app.db.MigrationRunner;
import com.nutritrack.app.db.WorkoutEntryDao;
import com.nutritrack.app.model.WorkoutEntry;
import com.nutritrack.app.model.WorkoutType;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class SqliteWorkoutRepositoryTest {

    private SQLiteDatabase db;
    private SqliteWorkoutRepository repo;
    private WorkoutEntryDao dao;

    @Before
    public void setUp() {
        db = SQLiteDatabase.create(null);
        new MigrationRunner(MigrationRegistry.getMigrations()).runMigrations(db);
        dao = new WorkoutEntryDao(db);
        repo = new SqliteWorkoutRepository(dao);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void appendWorkoutPersistsEntry() throws Exception {
        WorkoutEntry entry = new WorkoutEntry("2026-05-17", WorkoutType.WALKING, "2.5");
        repo.appendWorkout(entry);
        List<WorkoutEntry> results = dao.getByDate("2026-05-17");
        assertEquals(1, results.size());
        assertEquals(WorkoutType.WALKING, results.get(0).getWorkoutType());
    }

    @Test
    public void appendWorkoutPreservesValue() throws Exception {
        WorkoutEntry entry = new WorkoutEntry("2026-05-17", WorkoutType.BURPEES, "20");
        repo.appendWorkout(entry);
        WorkoutEntry result = dao.getByDate("2026-05-17").get(0);
        assertEquals("20", result.getValue());
    }

    @Test
    public void appendWorkoutPreservesDate() throws Exception {
        WorkoutEntry entry = new WorkoutEntry("2026-05-18", WorkoutType.ELLIPTICAL, "30");
        repo.appendWorkout(entry);
        assertTrue(dao.getByDate("2026-05-17").isEmpty());
        assertEquals(1, dao.getByDate("2026-05-18").size());
    }
}
