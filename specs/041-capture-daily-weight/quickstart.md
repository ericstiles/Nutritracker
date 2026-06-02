# Quickstart: Capture Daily Weight — Test Scenarios

All DAO/repository tests use `SQLiteDatabase.create(null)` (Robolectric in-memory) with `MigrationRunner` applying all migrations (V1 + V2).

---

## DAO Tests (`DailySnapshotDaoTest`)

### Scenario 1: getWeight returns null when no row exists

```java
DailySnapshotDao dao = new DailySnapshotDao(db);
assertNull(dao.getWeight("2026-05-31"));
```

### Scenario 2: getWeight returns null when row exists but weight is null

```java
db.execSQL("INSERT INTO daily_snapshots (date) VALUES ('2026-05-31')");
DailySnapshotDao dao = new DailySnapshotDao(db);
assertNull(dao.getWeight("2026-05-31"));
```

### Scenario 3: saveWeight inserts a new row when none exists

```java
DailySnapshotDao dao = new DailySnapshotDao(db);
dao.saveWeight("2026-05-31", 185.5);

assertEquals(185.5, dao.getWeight("2026-05-31"), 0.01);
```

### Scenario 4: saveWeight updates weight on existing row without touching other columns

```java
db.execSQL(
    "INSERT INTO daily_snapshots (date, calorie_goal) VALUES ('2026-05-31', 2100)"
);
DailySnapshotDao dao = new DailySnapshotDao(db);
dao.saveWeight("2026-05-31", 185.5);

assertEquals(185.5, dao.getWeight("2026-05-31"), 0.01);

// calorie_goal must be unchanged
Cursor c = db.rawQuery(
    "SELECT calorie_goal FROM daily_snapshots WHERE date = '2026-05-31'", null);
c.moveToFirst();
assertEquals(2100, c.getInt(0));
c.close();
```

### Scenario 5: saveWeight with null clears the value

```java
DailySnapshotDao dao = new DailySnapshotDao(db);
dao.saveWeight("2026-05-31", 185.5);
dao.saveWeight("2026-05-31", null);

assertNull(dao.getWeight("2026-05-31"));
```

### Scenario 6: Different dates are independent

```java
DailySnapshotDao dao = new DailySnapshotDao(db);
dao.saveWeight("2026-05-31", 185.5);
dao.saveWeight("2026-06-01", 184.0);

assertEquals(185.5, dao.getWeight("2026-05-31"), 0.01);
assertEquals(184.0, dao.getWeight("2026-06-01"), 0.01);
```

---

## Repository Tests (`DailySnapshotRepositoryTest`)

```java
// Round-trip save and retrieve
repo.saveWeightForDate("2026-05-31", 185.5);
assertEquals(185.5, repo.getWeightForDate("2026-05-31"), 0.01);

// Clear
repo.saveWeightForDate("2026-05-31", null);
assertNull(repo.getWeightForDate("2026-05-31"));
```

---

## Dashboard UI Behavior (manual / Espresso)

### Scenario A: Weight pre-fills on date load

1. Record weight 185.5 for 2026-05-31 in the database
2. Launch DashboardActivity for 2026-05-31
3. Assert: `editTextWeight` displays "185.5"

### Scenario B: No weight recorded — field is blank

1. Ensure no row in `daily_snapshots` for today
2. Launch DashboardActivity
3. Assert: `editTextWeight` is empty (hint text only)

### Scenario C: Save valid weight

1. Launch DashboardActivity, field is empty
2. Type "185.5" into `editTextWeight`
3. Tap "Save"
4. Assert: `editTextWeight` still shows "185.5", no error shown
5. Relaunch activity
6. Assert: `editTextWeight` shows "185.5" (persisted)

### Scenario D: Invalid input rejected

| Input | Expected error |
|-------|----------------|
| "abc" | "Enter a valid number" |
| "-10" | "Weight must be between 150 and 250 lbs" |
| "0"   | "Weight must be between 150 and 250 lbs" |
| "149" | "Weight must be between 150 and 250 lbs" |
| "251" | "Weight must be between 150 and 250 lbs" |

None of the above save to the database.

### Scenario E: Clear weight

1. Record 185.5 for today
2. Launch DashboardActivity — field shows 185.5
3. Clear the field (delete all text)
4. Tap "Save"
5. Assert: field is blank, no error
6. Relaunch — field is blank (weight cleared in DB)

### Scenario F: Cross-date isolation

1. Record 185.5 for yesterday
2. View today's dashboard
3. Assert: `editTextWeight` is blank (yesterday's value not shown)
