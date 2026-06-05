package com.nutritrack.app.db;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

@RunWith(RobolectricTestRunner.class)
public class V2DailySnapshotMigrationTest {

    private SQLiteDatabase db;

    @Before
    public void setUp() {
        db = SQLiteDatabase.create(null);
        new MigrationRunner(MigrationRegistry.getMigrations()).runMigrations(db);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void tableExistsAfterMigration() {
        assertTrue(tableExists("daily_snapshots"));
    }

    @Test
    public void allSevenColumnsExist() {
        Set<String> cols = getColumns("daily_snapshots");
        assertTrue(cols.contains("date"));
        assertTrue(cols.contains("weight_lbs"));
        assertTrue(cols.contains("calorie_goal"));
        assertTrue(cols.contains("protein_goal_g"));
        assertTrue(cols.contains("fat_goal_g"));
        assertTrue(cols.contains("carbs_goal_g"));
        assertTrue(cols.contains("fiber_goal_g"));
        assertEquals(7, cols.size());
    }

    @Test
    public void insertWithOnlyDateSucceeds() {
        db.execSQL("INSERT INTO daily_snapshots (date) VALUES ('2026-05-29')");

        Cursor c = db.rawQuery("SELECT * FROM daily_snapshots WHERE date = '2026-05-29'", null);
        assertTrue(c.moveToFirst());
        assertTrue(c.isNull(c.getColumnIndexOrThrow("weight_lbs")));
        assertTrue(c.isNull(c.getColumnIndexOrThrow("calorie_goal")));
        assertTrue(c.isNull(c.getColumnIndexOrThrow("protein_goal_g")));
        assertTrue(c.isNull(c.getColumnIndexOrThrow("fat_goal_g")));
        assertTrue(c.isNull(c.getColumnIndexOrThrow("carbs_goal_g")));
        assertTrue(c.isNull(c.getColumnIndexOrThrow("fiber_goal_g")));
        c.close();
    }

    @Test
    public void insertWithAllFieldsSucceeds() {
        db.execSQL(
            "INSERT INTO daily_snapshots VALUES ('2026-05-29', 185.5, 2100, 180.0, 70.0, 200.0, 30.0)"
        );

        Cursor c = db.rawQuery("SELECT * FROM daily_snapshots WHERE date = '2026-05-29'", null);
        assertTrue(c.moveToFirst());
        assertEquals(185.5, c.getDouble(c.getColumnIndexOrThrow("weight_lbs")), 0.01);
        assertEquals(2100, c.getInt(c.getColumnIndexOrThrow("calorie_goal")));
        assertEquals(180.0, c.getDouble(c.getColumnIndexOrThrow("protein_goal_g")), 0.01);
        assertEquals(70.0, c.getDouble(c.getColumnIndexOrThrow("fat_goal_g")), 0.01);
        assertEquals(200.0, c.getDouble(c.getColumnIndexOrThrow("carbs_goal_g")), 0.01);
        assertEquals(30.0, c.getDouble(c.getColumnIndexOrThrow("fiber_goal_g")), 0.01);
        c.close();
    }

    @Test
    public void duplicateDateRejected() {
        db.execSQL("INSERT INTO daily_snapshots (date) VALUES ('2026-05-29')");
        try {
            db.execSQL("INSERT INTO daily_snapshots (date) VALUES ('2026-05-29')");
            fail("Expected SQLiteConstraintException for duplicate date");
        } catch (android.database.sqlite.SQLiteConstraintException e) {
            // expected — PRIMARY KEY violation
        }
    }

    @Test
    public void zeroGoalStoredAsZeroNotNull() {
        db.execSQL("INSERT INTO daily_snapshots (date, calorie_goal) VALUES ('2026-05-29', 0)");

        Cursor c = db.rawQuery(
            "SELECT calorie_goal FROM daily_snapshots WHERE date = '2026-05-29'", null);
        assertTrue(c.moveToFirst());
        assertFalse(c.isNull(c.getColumnIndexOrThrow("calorie_goal")));
        assertEquals(0, c.getInt(c.getColumnIndexOrThrow("calorie_goal")));
        c.close();
    }

    @Test
    public void existingTablesUnaffectedByMigration() {
        assertTrue(tableExists("food_entries"));
        assertTrue(tableExists("workout_entries"));
        assertTrue(tableExists("food_list"));
        assertTrue(tableExists("schema_migrations"));

        Cursor c = db.rawQuery("SELECT COUNT(*) FROM schema_migrations", null);
        c.moveToFirst();
        // V3RecipeIngredients has also run in this test environment — count reflects all migrations
        assertTrue(c.getInt(0) >= 2);
        c.close();
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private boolean tableExists(String name) {
        Cursor c = db.rawQuery(
            "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
            new String[]{name});
        boolean exists = c.getCount() > 0;
        c.close();
        return exists;
    }

    private Set<String> getColumns(String table) {
        Set<String> cols = new HashSet<>();
        Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null);
        while (c.moveToNext()) {
            cols.add(c.getString(c.getColumnIndexOrThrow("name")));
        }
        c.close();
        return cols;
    }
}
