# Data Model: Daily Stats Snapshot

## Entity: DailySnapshot

Maps to table `daily_snapshots`.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `date` | TEXT | PRIMARY KEY | Calendar date in `YYYY-MM-DD` format |
| `weight_lbs` | REAL | nullable | Body weight in pounds |
| `calorie_goal` | INTEGER | nullable | Daily calorie target (kcal) |
| `protein_goal_g` | REAL | nullable | Daily protein target (grams) |
| `fat_goal_g` | REAL | nullable | Daily fat target (grams) |
| `carbs_goal_g` | REAL | nullable | Daily carbohydrate target (grams) |
| `fiber_goal_g` | REAL | nullable | Daily fiber target (grams) |

### Rules

- One row per calendar date maximum — enforced by PRIMARY KEY constraint.
- All value columns are nullable; NULL means "not recorded", distinct from 0 (explicit zero goal).
- No foreign keys — `daily_snapshots` is independent of `food_entries`, `workout_entries`, and `food_list`.
- No `id` surrogate key — `date` is the natural, unique identifier.

### Relationships to Existing Tables

```
food_entries    (date TEXT) ─┐
workout_entries (date TEXT) ─┤── date string is the shared key across all daily tables
daily_snapshots (date TEXT) ─┘
```

All three tables use the same `YYYY-MM-DD` date format. There are no enforced foreign key relationships; the date string is the implicit join key used by the application layer.

## DDL

```sql
CREATE TABLE daily_snapshots (
    date           TEXT    PRIMARY KEY,
    weight_lbs     REAL,
    calorie_goal   INTEGER,
    protein_goal_g REAL,
    fat_goal_g     REAL,
    carbs_goal_g   REAL,
    fiber_goal_g   REAL
);
```

## Migration

- **Version**: V2
- **Class**: `V2DailySnapshot`
- **Registered in**: `MigrationRegistry.getMigrations()` as the second entry after `V1InitialSchema`
