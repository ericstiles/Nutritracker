# Data Model: Capture Daily Weight

## Entity: DailySnapshot (existing table — partial use)

The `daily_snapshots` table already exists (created by feature 040). This feature reads and writes only the `weight_lbs` column. All other columns (`calorie_goal`, `protein_goal_g`, `fat_goal_g`, `carbs_goal_g`, `fiber_goal_g`) are untouched by this feature.

| Column | Type | Constraints | Touched by this feature |
|--------|------|-------------|------------------------|
| `date` | TEXT | PRIMARY KEY | Yes (key lookup) |
| `weight_lbs` | REAL | nullable | Yes (read + write) |
| `calorie_goal` | INTEGER | nullable | No |
| `protein_goal_g` | REAL | nullable | No |
| `fat_goal_g` | REAL | nullable | No |
| `carbs_goal_g` | REAL | nullable | No |
| `fiber_goal_g` | REAL | nullable | No |

### Rules

- `NULL` means "no weight recorded for this date" — distinct from any numeric value including 0.
- A date row may or may not exist in `daily_snapshots` before weight is first recorded; the DAO must handle both the insert-new-row and update-existing-row cases.
- When a weight is cleared, `weight_lbs` is set to `NULL`. If no other columns have values, the row may remain with all NULLs (acceptable — the schema has no NOT NULL constraints on value columns).

## New Class: DailySnapshotDao

Thin data-access object for `daily_snapshots`. Lives in `app/src/main/java/com/nutritrack/app/db/`.

### Methods

```
getWeight(date: String) → Double|null
  - SELECT weight_lbs FROM daily_snapshots WHERE date = ?
  - Returns null if no row or weight_lbs IS NULL

saveWeight(date: String, weightLbs: Double|null) → void
  - If a row for date exists:
      UPDATE daily_snapshots SET weight_lbs = ? WHERE date = ?
  - If no row exists:
      INSERT INTO daily_snapshots (date, weight_lbs) VALUES (?, ?)
  - weightLbs = null → stores NULL (clears the value)
```

### Interaction with existing rows

The DAO uses an existence check before choosing INSERT vs UPDATE to avoid clobbering other columns that may be populated by future features (calorie_goal, etc.).

## New Class: DailySnapshotRepository

Thin repository wrapping `DailySnapshotDao`. Lives in `app/src/main/java/com/nutritrack/app/repository/`.

Follows the same pattern as `SqliteEntryRepository` — holds a DAO reference, delegates calls.

### Interface contract

```
getWeightForDate(date: String) → Double|null
saveWeightForDate(date: String, weightLbs: Double|null) → void
```

## Validation Rules (enforced in DashboardActivity before calling repository)

| Rule | Constraint |
|------|------------|
| Must be numeric | Non-numeric input rejected before parsing |
| Must be positive | value > 0 |
| Must be in range | 50 ≤ value ≤ 999 |
| Decimal allowed | Stored as REAL (e.g. 185.5) |
| Empty field = clear | Empty string → save null (clears recording) |

## No schema changes

No DDL changes are required. The `daily_snapshots` table was created in feature 040.
