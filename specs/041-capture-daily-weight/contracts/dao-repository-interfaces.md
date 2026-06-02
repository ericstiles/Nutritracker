# Interface Contracts: Daily Snapshot DAO & Repository

## DailySnapshotDao

**File**: `app/src/main/java/com/nutritrack/app/db/DailySnapshotDao.java`

```java
public class DailySnapshotDao {
    DailySnapshotDao(SQLiteDatabase db)

    // Returns null if no row exists or weight_lbs IS NULL
    Double getWeight(String date)

    // Inserts a new row or updates weight_lbs on the existing row.
    // weightLbs may be null (clears the value).
    void saveWeight(String date, Double weightLbs)
}
```

### Behavior contracts

| Scenario | Input | Expected behavior |
|----------|-------|-------------------|
| No row for date | `getWeight("2026-05-31")` | Returns `null` |
| Row exists, weight NULL | `getWeight("2026-05-31")` | Returns `null` |
| Row exists, weight set | `getWeight("2026-05-31")` | Returns `185.5` |
| No row, save value | `saveWeight("2026-05-31", 185.5)` | Inserts new row |
| Row exists, save value | `saveWeight("2026-05-31", 185.5)` | Updates `weight_lbs` only, leaves other columns unchanged |
| Clear weight | `saveWeight("2026-05-31", null)` | Sets `weight_lbs = NULL`; row remains |

---

## DailySnapshotRepository

**File**: `app/src/main/java/com/nutritrack/app/repository/DailySnapshotRepository.java`

```java
public class DailySnapshotRepository {
    DailySnapshotRepository(DailySnapshotDao dao)

    // Returns null if no weight recorded for the given date
    Double getWeightForDate(String date)

    // Persists weight for date. null = clear.
    void saveWeightForDate(String date, Double weightLbs)
}
```

---

## DashboardActivity — weight UI contract

| Event | Expected behavior |
|-------|-------------------|
| Date loads (onResume / date navigation) | Load weight from repository in background thread; pre-fill `editTextWeight` or leave blank if null |
| User taps "Save" with valid value | Validate (150–250), save in background thread, show confirmation feedback |
| User taps "Save" with empty field | Save null (clear weight), show confirmation feedback |
| User taps "Save" with invalid input | Show inline error on `editTextWeight`, do not save |
| Keyboard IME action (Done/Next) | Trigger same logic as "Save" button tap |
