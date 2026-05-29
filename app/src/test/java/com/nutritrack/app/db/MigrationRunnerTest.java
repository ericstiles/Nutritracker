package com.nutritrack.app.db;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

@RunWith(RobolectricTestRunner.class)
public class MigrationRunnerTest {

    private SQLiteDatabase db;

    @Before
    public void setUp() {
        db = SQLiteDatabase.create(null);
    }

    @After
    public void tearDown() {
        db.close();
    }

    // ────────────────────────────────────────────────────────────
    // US1 — App Upgrades Without Data Loss
    // ────────────────────────────────────────────────────────────

    @Test
    public void freshInstall_appliesAllMigrationsInOrder() {
        Migration v1 = migration(1, "create_foo", db2 ->
                db2.execSQL("CREATE TABLE foo (id INTEGER PRIMARY KEY)"));
        Migration v2 = migration(2, "create_bar", db2 ->
                db2.execSQL("CREATE TABLE bar (id INTEGER PRIMARY KEY)"));

        MigrationRunner runner = new MigrationRunner(Arrays.asList(v1, v2));
        runner.runMigrations(db);

        assertTrue(tableExists("foo"));
        assertTrue(tableExists("bar"));
        assertTrue(tableExists("schema_migrations"));
    }

    @Test
    public void existingV1Install_bootstrapsHistory_skipsV1DDL() {
        // Simulate existing V1 install: food_entries table exists, no schema_migrations
        db.execSQL("CREATE TABLE food_entries (id INTEGER PRIMARY KEY, date TEXT, " +
                "food_name TEXT, serving_count REAL, meal_category TEXT)");

        // V1 migration tries to CREATE TABLE food_entries — would fail if re-run
        Migration v1 = migration(1, "Initial schema", db2 ->
                db2.execSQL("CREATE TABLE food_entries (id INTEGER PRIMARY KEY)"));

        MigrationRunner runner = new MigrationRunner(Collections.singletonList(v1));
        runner.runMigrations(db);

        // V1 row inserted synthetically; food_entries unchanged (original columns intact)
        assertEquals(1, historyCount());
        assertEquals(1, historyVersion(0));
        // Original column structure preserved (not re-created)
        assertTrue(columnExists("food_entries", "meal_category"));
    }

    @Test
    public void migrationFailure_rollsBackTransaction_historyUnchanged() {
        Migration v1 = migration(1, "good", db2 ->
                db2.execSQL("CREATE TABLE good (id INTEGER PRIMARY KEY)"));
        Migration v2 = migration(2, "bad", db2 -> {
            db2.execSQL("CREATE TABLE partial (id INTEGER PRIMARY KEY)");
            throw new RuntimeException("Simulated failure");
        });

        // Apply v1 only first
        new MigrationRunner(Collections.singletonList(v1)).runMigrations(db);

        // Now attempt v2 (fails mid-migration)
        try {
            new MigrationRunner(Arrays.asList(v1, v2)).runMigrations(db);
            fail("Expected MigrationException");
        } catch (MigrationException e) {
            // expected
        }

        // Partial table must not exist (transaction rolled back)
        assertFalse(tableExists("partial"));
        // History still has only v1
        assertEquals(1, historyCount());
    }

    // ────────────────────────────────────────────────────────────
    // US2 — Migration History is Tracked
    // ────────────────────────────────────────────────────────────

    @Test
    public void getHistory_afterTwoMigrations_returnsBothInOrder() {
        Migration v1 = migration(1, "first", db2 -> {});
        Migration v2 = migration(2, "second", db2 -> {});

        MigrationRunner runner = new MigrationRunner(Arrays.asList(v1, v2));
        runner.runMigrations(db);

        List<MigrationHistoryEntry> history = runner.getHistory(db);
        assertEquals(2, history.size());
        assertEquals(1, history.get(0).version);
        assertEquals(2, history.get(1).version);
        assertEquals("first", history.get(0).description);
        assertEquals("second", history.get(1).description);
    }

    @Test
    public void getHistory_beforeAnyMigrations_returnsEmptyList() {
        MigrationRunner runner = new MigrationRunner(Collections.emptyList());
        List<MigrationHistoryEntry> history = runner.getHistory(db);
        assertNotNull(history);
        assertTrue(history.isEmpty());
    }

    @Test
    public void historyEntry_hasNonNullTimestamp() {
        Migration v1 = migration(1, "ts_test", db2 -> {});
        MigrationRunner runner = new MigrationRunner(Collections.singletonList(v1));
        runner.runMigrations(db);

        List<MigrationHistoryEntry> history = runner.getHistory(db);
        assertEquals(1, history.size());
        assertNotNull(history.get(0).appliedAt);
        assertFalse(history.get(0).appliedAt.isEmpty());
    }

    @Test
    public void runMigrations_idempotent_noNewMigrationsChangesNothing() {
        Migration v1 = migration(1, "once", db2 ->
                db2.execSQL("CREATE TABLE once_table (id INTEGER PRIMARY KEY)"));

        MigrationRunner runner = new MigrationRunner(Collections.singletonList(v1));
        runner.runMigrations(db);
        runner.runMigrations(db); // second call — idempotent

        assertEquals(1, historyCount());
    }

    // ────────────────────────────────────────────────────────────
    // US3 — Validation (duplicate, out-of-order, DB-ahead)
    // ────────────────────────────────────────────────────────────

    @Test
    public void duplicateVersions_throwsMigrationException_beforeAnyApplied() {
        Migration v1a = migration(1, "first", db2 -> {});
        Migration v1b = migration(1, "duplicate", db2 -> {});

        MigrationRunner runner = new MigrationRunner(Arrays.asList(v1a, v1b));
        try {
            runner.runMigrations(db);
            fail("Expected MigrationException for duplicate version");
        } catch (MigrationException e) {
            // expected
        }

        // schema_migrations must not have been written
        assertFalse(tableExists("schema_migrations") && historyCount() > 0);
    }

    @Test
    public void outOfOrderMigration_throwsMigrationException() {
        // Apply v1 and v2
        Migration v1 = migration(1, "first", db2 -> {});
        Migration v2 = migration(2, "second", db2 -> {});
        new MigrationRunner(Arrays.asList(v1, v2)).runMigrations(db);

        // Now register v1.5 (version 1 < max applied 2)
        Migration v15 = migration(1, "out_of_order", db2 -> {}); // same version = caught by duplicate check OR out-of-order
        // Use version between 1 and 2 — but since versions are ints, we'll test version 0 < max 2
        Migration v0 = migration(0, "retroactive", db2 -> {});
        MigrationRunner runner = new MigrationRunner(Arrays.asList(v1, v2, v0));
        try {
            runner.runMigrations(db);
            fail("Expected MigrationException for out-of-order migration");
        } catch (MigrationException e) {
            // expected
        }

        // History unchanged — still only v1 and v2
        assertEquals(2, historyCount());
    }

    @Test
    public void dbAheadOfCode_throwsMigrationException() {
        // Manually insert a future version into history
        db.execSQL("CREATE TABLE schema_migrations (" +
                "version INTEGER PRIMARY KEY, description TEXT NOT NULL, applied_at TEXT NOT NULL)");
        db.execSQL("INSERT INTO schema_migrations VALUES (99, 'future', '2099-01-01T00:00:00Z')");

        Migration v1 = migration(1, "only_known", db2 -> {});
        MigrationRunner runner = new MigrationRunner(Collections.singletonList(v1));
        try {
            runner.runMigrations(db);
            fail("Expected MigrationException for DB version ahead of code");
        } catch (MigrationException e) {
            // expected
        }
    }

    // ────────────────────────────────────────────────────────────
    // Helpers
    // ────────────────────────────────────────────────────────────

    private Migration migration(int version, String description, MigrationBody body) {
        return new Migration() {
            @Override public int getVersion() { return version; }
            @Override public String getDescription() { return description; }
            @Override public void migrate(SQLiteDatabase db) { body.run(db); }
        };
    }

    @FunctionalInterface
    private interface MigrationBody {
        void run(SQLiteDatabase db);
    }

    private boolean tableExists(String name) {
        Cursor c = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
                new String[]{name});
        boolean exists = c.getCount() > 0;
        c.close();
        return exists;
    }

    private boolean columnExists(String table, String column) {
        Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null);
        while (c.moveToNext()) {
            if (column.equals(c.getString(c.getColumnIndexOrThrow("name")))) {
                c.close();
                return true;
            }
        }
        c.close();
        return false;
    }

    private int historyCount() {
        if (!tableExists("schema_migrations")) return 0;
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM schema_migrations", null);
        c.moveToFirst();
        int count = c.getInt(0);
        c.close();
        return count;
    }

    private int historyVersion(int rowIndex) {
        Cursor c = db.rawQuery("SELECT version FROM schema_migrations ORDER BY version ASC", null);
        c.move(rowIndex + 1);
        int version = c.getInt(0);
        c.close();
        return version;
    }
}
