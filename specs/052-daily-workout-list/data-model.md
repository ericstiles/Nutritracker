# Data Model: Daily Workout List

**Feature**: 052-daily-workout-list
**Date**: 2026-06-07

---

## Existing Table (read + delete — no schema change)

### `workout_entries`

| Column | Type | Notes |
|---|---|---|
| `id` | INTEGER PK | auto-increment — now exposed via `WorkoutEntry.id` |
| `date` | TEXT | `YYYY-MM-DD` format |
| `workout_type` | TEXT | `WorkoutType.name()` (enum constant name) |
| `value` | TEXT | User-supplied value string |

No migration required — schema is unchanged.

---

## Modified Class: `WorkoutEntry`

**Package**: `com.nutritrack.app.model`
**File**: `app/src/main/java/com/nutritrack/app/model/WorkoutEntry.java`

| Field | Type | Notes |
|---|---|---|
| `id` | `long` | Database primary key; 0 when used for inserts |
| `date` | `String` | `YYYY-MM-DD` |
| `workoutType` | `WorkoutType` | Enum |
| `value` | `String` | User-entered value |

**Constructors**:
- `WorkoutEntry(String date, WorkoutType workoutType, String value)` — existing; sets `id = 0`
- `WorkoutEntry(long id, String date, WorkoutType workoutType, String value)` — new; used by DAO reads

---

## Modified Class: `WorkoutEntryDao`

**Package**: `com.nutritrack.app.db`
**File**: `app/src/main/java/com/nutritrack/app/db/WorkoutEntryDao.java`

| Method | Signature | Behaviour |
|---|---|---|
| `getByDate` (updated) | `List<WorkoutEntry> getByDate(String date)` | Now SELECTs `id` column; uses 4-arg `WorkoutEntry` constructor |
| `deleteById` (new) | `void deleteById(long id)` | `DELETE FROM workout_entries WHERE id = ?` |

---

## New Class: `WorkoutEntryDaoTest`

**Package**: `com.nutritrack.app.db`
**File**: `app/src/test/java/com/nutritrack/app/db/WorkoutEntryDaoTest.java`

Tests:
- `getByDate_returnsEntriesWithCorrectIds` — insert two entries, verify both returned with non-zero ids
- `deleteById_removesCorrectEntry` — insert two entries, delete one by id, verify only the other remains
- `getByDate_emptyDate_returnsEmptyList` — no inserts, verify empty list

---

## New UI State (no persisted entity)

The `AddWorkoutActivity` manages a transient list of `WorkoutEntry` objects loaded from `WorkoutEntryDao.getByDate()` on `onCreate`. No new persistent state is introduced.
