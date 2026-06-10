package com.nutritrack.app.db;

import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.model.WorkoutEntry;
import com.nutritrack.app.model.WorkoutType;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class WorkoutEntryDaoTest {

    private SQLiteDatabase db;
    private WorkoutEntryDao dao;

    @Before
    public void setUp() {
        db = SQLiteDatabase.create(null);
        new MigrationRunner(MigrationRegistry.getMigrations()).runMigrations(db);
        dao = new WorkoutEntryDao(db);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void shouldInsertWorkoutEntry() {
        WorkoutEntry entry = new WorkoutEntry("2026-05-17", WorkoutType.WALKING, "2.5");
        dao.insert(entry);
        List<WorkoutEntry> results = dao.getByDate("2026-05-17");
        assertEquals(1, results.size());
    }

    @Test
    public void shouldReturnEmptyListForDateWithNoWorkouts() {
        List<WorkoutEntry> results = dao.getByDate("2026-01-01");
        assertTrue(results.isEmpty());
    }

    @Test
    public void shouldPreserveWorkoutType() {
        dao.insert(new WorkoutEntry("2026-05-17", WorkoutType.ELLIPTICAL, "30"));
        WorkoutEntry result = dao.getByDate("2026-05-17").get(0);
        assertEquals(WorkoutType.ELLIPTICAL, result.getWorkoutType());
    }

    @Test
    public void shouldPreserveWorkoutValue() {
        dao.insert(new WorkoutEntry("2026-05-17", WorkoutType.BURPEES, "15"));
        WorkoutEntry result = dao.getByDate("2026-05-17").get(0);
        assertEquals("15", result.getValue());
    }

    @Test
    public void shouldReturnWorkoutsOnlyForRequestedDate() {
        dao.insert(new WorkoutEntry("2026-05-17", WorkoutType.WALKING, "2.0"));
        dao.insert(new WorkoutEntry("2026-05-18", WorkoutType.WALKING, "3.0"));
        assertEquals(1, dao.getByDate("2026-05-17").size());
        assertEquals(1, dao.getByDate("2026-05-18").size());
    }

    @Test
    public void shouldInsertMultipleWorkoutsForSameDate() {
        dao.insert(new WorkoutEntry("2026-05-17", WorkoutType.WALKING, "2.0"));
        dao.insert(new WorkoutEntry("2026-05-17", WorkoutType.BURPEES, "20"));
        assertEquals(2, dao.getByDate("2026-05-17").size());
    }

    @Test
    public void getByDate_returnsEntriesWithNonZeroIds() {
        dao.insert(new WorkoutEntry("2026-05-17", WorkoutType.BURPEES, "20"));
        dao.insert(new WorkoutEntry("2026-05-17", WorkoutType.WALKING, "1.5"));
        List<WorkoutEntry> results = dao.getByDate("2026-05-17");
        assertEquals(2, results.size());
        assertTrue("first entry id must be > 0", results.get(0).getId() > 0);
        assertTrue("second entry id must be > 0", results.get(1).getId() > 0);
        assertTrue("ids must be distinct", results.get(0).getId() != results.get(1).getId());
    }

    @Test
    public void deleteById_removesCorrectEntry() {
        dao.insert(new WorkoutEntry("2026-05-17", WorkoutType.BURPEES, "20"));
        dao.insert(new WorkoutEntry("2026-05-17", WorkoutType.WALKING, "1.5"));
        List<WorkoutEntry> before = dao.getByDate("2026-05-17");
        assertEquals(2, before.size());
        long idToDelete = before.get(0).getId();
        dao.deleteById(idToDelete);
        List<WorkoutEntry> after = dao.getByDate("2026-05-17");
        assertEquals(1, after.size());
        assertEquals(before.get(1).getId(), after.get(0).getId());
    }

    @Test
    public void getByDate_emptyDate_returnsEmptyList() {
        List<WorkoutEntry> results = dao.getByDate("2099-01-01");
        assertTrue(results.isEmpty());
    }

    @Test
    public void insert_roundtrip_preservesTime() {
        WorkoutEntry entry = new WorkoutEntry(0L, "2026-06-07", WorkoutType.BURPEES, "20", "09:14");
        dao.insert(entry);
        WorkoutEntry result = dao.getByDate("2026-06-07").get(0);
        assertEquals("09:14", result.getTime());
    }

    @Test
    public void getByDate_nullTimeForOldRows() {
        db.execSQL("INSERT INTO workout_entries (date, workout_type, value) VALUES ('2026-06-07', 'BURPEES', '10')");
        WorkoutEntry result = dao.getByDate("2026-06-07").get(0);
        assertNull(result.getTime());
    }

    @Test
    public void insert_nullTime_doesNotCrash() {
        WorkoutEntry entry = new WorkoutEntry("2026-06-07", WorkoutType.WALKING, "2.0");
        dao.insert(entry);
        List<WorkoutEntry> results = dao.getByDate("2026-06-07");
        assertEquals(1, results.size());
        assertNull(results.get(0).getTime());
    }

    @Test
    public void getAll_returnsEmpty_whenNoEntries() {
        assertTrue(dao.getAll().isEmpty());
    }

    @Test
    public void getAll_returnsAllEntries_orderedByDateThenId() {
        dao.insert(new WorkoutEntry("2026-06-09", WorkoutType.BURPEES, "50"));
        dao.insert(new WorkoutEntry("2026-06-07", WorkoutType.WALKING, "2.0"));
        dao.insert(new WorkoutEntry("2026-06-09", WorkoutType.ELLIPTICAL, "30"));
        List<WorkoutEntry> results = dao.getAll();
        assertEquals(3, results.size());
        assertEquals("2026-06-07", results.get(0).getDate());
        assertEquals("2026-06-09", results.get(1).getDate());
        assertEquals("2026-06-09", results.get(2).getDate());
        assertTrue(results.get(1).getId() < results.get(2).getId());
    }
}
