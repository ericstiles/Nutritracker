package com.nutritrack.app.db;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class NutriTrackDatabaseTest {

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
    public void shouldCreateFoodEntriesTable() {
        assertTrue(tableExists(db, "food_entries"));
    }

    @Test
    public void shouldCreateWorkoutEntriesTable() {
        assertTrue(tableExists(db, "workout_entries"));
    }

    @Test
    public void shouldCreateFoodListTable() {
        assertTrue(tableExists(db, "food_list"));
    }

    @Test
    public void shouldCreateDateIndexOnFoodEntries() {
        assertTrue(indexExists(db, "idx_food_entries_date"));
    }

    @Test
    public void shouldCreateDateIndexOnWorkoutEntries() {
        assertTrue(indexExists(db, "idx_workout_entries_date"));
    }

    @Test
    public void foodEntriesTableShouldHaveExpectedColumns() {
        Cursor cursor = db.rawQuery("PRAGMA table_info(food_entries)", null);
        java.util.Set<String> columns = new java.util.HashSet<>();
        while (cursor.moveToNext()) {
            columns.add(cursor.getString(cursor.getColumnIndexOrThrow("name")));
        }
        cursor.close();
        assertTrue(columns.contains("id"));
        assertTrue(columns.contains("date"));
        assertTrue(columns.contains("food_name"));
        assertTrue(columns.contains("serving_count"));
        assertTrue(columns.contains("meal_category"));
    }

    @Test
    public void workoutEntriesTableShouldHaveExpectedColumns() {
        Cursor cursor = db.rawQuery("PRAGMA table_info(workout_entries)", null);
        java.util.Set<String> columns = new java.util.HashSet<>();
        while (cursor.moveToNext()) {
            columns.add(cursor.getString(cursor.getColumnIndexOrThrow("name")));
        }
        cursor.close();
        assertTrue(columns.contains("id"));
        assertTrue(columns.contains("date"));
        assertTrue(columns.contains("workout_type"));
        assertTrue(columns.contains("value"));
    }

    @Test
    public void foodListTableShouldHaveExpectedColumns() {
        Cursor cursor = db.rawQuery("PRAGMA table_info(food_list)", null);
        java.util.Set<String> columns = new java.util.HashSet<>();
        while (cursor.moveToNext()) {
            columns.add(cursor.getString(cursor.getColumnIndexOrThrow("name")));
        }
        cursor.close();
        assertTrue(columns.contains("id"));
        assertTrue(columns.contains("name"));
        assertTrue(columns.contains("calories"));
        assertTrue(columns.contains("protein"));
        assertTrue(columns.contains("fiber"));
        assertTrue(columns.contains("net_carbs"));
        assertTrue(columns.contains("serving_size"));
        assertTrue(columns.contains("measurement"));
    }

    @Test
    public void foodListNameColumnShouldBeUnique() {
        db.execSQL("INSERT INTO food_list (name, calories) VALUES ('Apple', 95)");
        try {
            db.execSQL("INSERT INTO food_list (name, calories) VALUES ('Apple', 95)");
        } catch (android.database.sqlite.SQLiteConstraintException e) {
            return;
        }
        throw new AssertionError("Expected UNIQUE constraint violation on food_list.name");
    }

    private boolean tableExists(SQLiteDatabase database, String tableName) {
        Cursor cursor = database.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
                new String[]{tableName});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    private boolean indexExists(SQLiteDatabase database, String indexName) {
        Cursor cursor = database.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='index' AND name=?",
                new String[]{indexName});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }
}
