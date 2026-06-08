# Data Model: Workout Save Time

## Entities

### WorkoutEntry (modified)

Represents a single logged workout for a date.

| Field | Type | Nullable | Description |
|-------|------|----------|-------------|
| id | long | No | Auto-assigned by SQLite on insert |
| date | String | No | Date string (e.g., "2026-06-07") |
| workoutType | WorkoutType | No | Enum (BURPEES, WALKING, etc.) |
| value | String | No | User-entered value (e.g., "20", "2.5") |
| **time** | **String** | **Yes** | **NEW: save time in HH:mm format (e.g., "09:14"); null for pre-existing rows** |

### Constructors

| Constructor | Purpose |
|-------------|---------|
| `WorkoutEntry(String date, WorkoutType type, String value)` | New insert — time injected separately at save; delegates to 5-arg with `time = null`. Kept for backward compat. |
| `WorkoutEntry(long id, String date, WorkoutType type, String value, String time)` | DB read — full construction including nullable time |

### Validation Rules

- `time` may be null (old rows) — no validation error
- When non-null, `time` must be in `HH:mm` format (enforced by the code that creates it, not the model)
- All other fields: unchanged from existing validation

---

## Storage

### workout_entries table (modified)

```sql
CREATE TABLE workout_entries (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    date         TEXT NOT NULL,
    workout_type TEXT NOT NULL,
    value        TEXT NOT NULL,
    time         TEXT           -- NEW: nullable; NULL for pre-V5 rows
);
```

### Migration V5

```sql
ALTER TABLE workout_entries ADD COLUMN time TEXT;
```

Applied by `V5WorkoutTime` registered in `MigrationRegistry`. `NutriTrackDatabase.DB_VERSION` incremented from 4 to 5.

---

## Display Mapping

| Stored value | Displayed as |
|-------------|-------------|
| `"09:14"` | `"9:14 AM"` |
| `"14:03"` | `"2:03 PM"` |
| `null` | *(time omitted from row)* |
