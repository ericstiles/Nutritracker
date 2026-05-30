# Quickstart: Daily Stats Snapshot — Test Scenarios

All tests use `SQLiteDatabase.create(null)` (in-memory Robolectric) with `MigrationRunner` applying all migrations.

## Scenario 1: Table exists after V2 migration

```java
// Given: migrations run on fresh DB
new MigrationRunner(MigrationRegistry.getMigrations()).runMigrations(db);

// Then: daily_snapshots table exists
assertTrue(tableExists(db, "daily_snapshots"));
```

## Scenario 2: All expected columns are present

```java
// After migrations run:
Set<String> cols = getColumns(db, "daily_snapshots");
assertTrue(cols.contains("date"));
assertTrue(cols.contains("weight_lbs"));
assertTrue(cols.contains("calorie_goal"));
assertTrue(cols.contains("protein_goal_g"));
assertTrue(cols.contains("fat_goal_g"));
assertTrue(cols.contains("carbs_goal_g"));
assertTrue(cols.contains("fiber_goal_g"));
assertEquals(7, cols.size());
```

## Scenario 3: Insert with only date — all value columns null

```java
db.execSQL("INSERT INTO daily_snapshots (date) VALUES ('2026-05-29')");

Cursor c = db.rawQuery("SELECT * FROM daily_snapshots WHERE date = '2026-05-29'", null);
c.moveToFirst();
// All value columns should be null
assertTrue(c.isNull(c.getColumnIndex("weight_lbs")));
assertTrue(c.isNull(c.getColumnIndex("calorie_goal")));
assertTrue(c.isNull(c.getColumnIndex("protein_goal_g")));
c.close();
```

## Scenario 4: Insert with full row — all values stored correctly

```java
db.execSQL(
    "INSERT INTO daily_snapshots VALUES ('2026-05-29', 185.5, 2100, 180.0, 70.0, 200.0, 30.0)"
);

Cursor c = db.rawQuery("SELECT * FROM daily_snapshots WHERE date = '2026-05-29'", null);
c.moveToFirst();
assertEquals(185.5, c.getDouble(c.getColumnIndex("weight_lbs")), 0.01);
assertEquals(2100, c.getInt(c.getColumnIndex("calorie_goal")));
assertEquals(180.0, c.getDouble(c.getColumnIndex("protein_goal_g")), 0.01);
c.close();
```

## Scenario 5: Duplicate date rejected

```java
db.execSQL("INSERT INTO daily_snapshots (date) VALUES ('2026-05-29')");
try {
    db.execSQL("INSERT INTO daily_snapshots (date) VALUES ('2026-05-29')");
    fail("Expected SQLiteConstraintException");
} catch (android.database.sqlite.SQLiteConstraintException e) {
    // expected — PRIMARY KEY violation
}
```

## Scenario 6: Zero is stored as zero (not null)

```java
db.execSQL("INSERT INTO daily_snapshots (date, calorie_goal) VALUES ('2026-05-29', 0)");

Cursor c = db.rawQuery("SELECT calorie_goal FROM daily_snapshots WHERE date = '2026-05-29'", null);
c.moveToFirst();
assertFalse(c.isNull(c.getColumnIndex("calorie_goal")));
assertEquals(0, c.getInt(c.getColumnIndex("calorie_goal")));
c.close();
```

## Scenario 7: Existing V1 tables unaffected

```java
// After V2 migration runs, V1 tables still exist
assertTrue(tableExists(db, "food_entries"));
assertTrue(tableExists(db, "workout_entries"));
assertTrue(tableExists(db, "food_list"));
assertTrue(tableExists(db, "schema_migrations"));
// schema_migrations has two rows: V1 and V2
assertEquals(2, historyCount(db));
```

## Scenario 8: MigrationRegistry contains V2

```java
List<Migration> migrations = MigrationRegistry.getMigrations();
assertEquals(2, migrations.size());
assertEquals(2, migrations.get(1).getVersion());
assertEquals("Add daily_snapshots table", migrations.get(1).getDescription());
```
