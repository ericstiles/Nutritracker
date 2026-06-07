# Data Model: Daily Activity Streak Counter

**Feature**: 050-daily-streak  
**Date**: 2026-06-07

---

## Existing Tables (read-only — no migration required)

### `food_entries`
| Column | Type | Notes |
|---|---|---|
| `id` | INTEGER PK | auto-increment |
| `date` | TEXT | `YYYY-MM-DD` format; one row per food item logged that day |
| `food_name` | TEXT | |
| `serving_count` | REAL | |
| `meal_category` | TEXT | |

**Streak query**: `SELECT DISTINCT date FROM food_entries ORDER BY date DESC`  
**"Has entry"**: at least one row exists for that date.

---

### `workout_entries`
| Column | Type | Notes |
|---|---|---|
| `id` | INTEGER PK | auto-increment |
| `date` | TEXT | `YYYY-MM-DD` format |
| `workout_type` | TEXT | |
| `value` | TEXT | |

**Streak query**: `SELECT DISTINCT date FROM workout_entries ORDER BY date DESC`  
**"Has entry"**: at least one row exists for that date.

---

### `daily_snapshots`
| Column | Type | Notes |
|---|---|---|
| `id` | INTEGER PK | auto-increment |
| `date` | TEXT | `YYYY-MM-DD` format |
| `weight_lbs` | REAL | nullable |

**Streak query**: `SELECT date FROM daily_snapshots WHERE weight_lbs IS NOT NULL ORDER BY date DESC`  
**"Has entry"**: row exists with non-null `weight_lbs`.

---

## New Classes

### `StreakDao`
**Package**: `com.nutritrack.app.db`  
**File**: `app/src/main/java/com/nutritrack/app/db/StreakDao.java`

Holds the three SQL queries; returns sorted date lists consumed by `StreakCalculator`.

| Method | Returns | SQL |
|---|---|---|
| `getFoodDates()` | `List<String>` | `SELECT DISTINCT date FROM food_entries ORDER BY date DESC` |
| `getExerciseDates()` | `List<String>` | `SELECT DISTINCT date FROM workout_entries ORDER BY date DESC` |
| `getWeightDates()` | `List<String>` | `SELECT date FROM daily_snapshots WHERE weight_lbs IS NOT NULL ORDER BY date DESC` |

Constructor: `StreakDao(SQLiteDatabase db)`

---

### `StreakCalculator`
**Package**: `com.nutritrack.app.streak`  
**File**: `app/src/main/java/com/nutritrack/app/streak/StreakCalculator.java`

Stateless, pure Java — no Android imports. All streak logic lives here.

| Method | Signature | Behaviour |
|---|---|---|
| `calculate` | `static int calculate(List<String> sortedDatesDesc, String today)` | Walks dates backward from anchor (today or yesterday); returns 0 if no anchor found |

**Inputs**:
- `sortedDatesDesc`: dates already sorted newest-first (`YYYY-MM-DD` strings); may be empty.
- `today`: the current local date as `YYYY-MM-DD`.

**Anchor selection** (grace period, FR-005):
1. If `sortedDatesDesc` contains `today` → anchor = today.
2. Else if `sortedDatesDesc` contains `yesterday` → anchor = yesterday.
3. Else → return 0.

**Consecutive walk**: starting from anchor, count runs of adjacent days (each date exactly one calendar day before the previous). Stop at the first gap.

**Fire indicator**: caller checks `count > 5`; `StreakCalculator` returns only the integer count.

---

### `StreakCounts` (value object)
**Package**: `com.nutritrack.app.streak`  
**File**: `app/src/main/java/com/nutritrack/app/streak/StreakCounts.java`

Simple immutable holder for the three streak integers passed from background thread to UI thread.

| Field | Type |
|---|---|
| `food` | `int` |
| `exercise` | `int` |
| `weight` | `int` |

Constructor: `StreakCounts(int food, int exercise, int weight)`  
Getters: `getFood()`, `getExercise()`, `getWeight()`

---

## Display Logic

Implemented in `DashboardActivity.buildStreakText(StreakCounts counts)`:

```
food     + (food > 5 ? "🔥" : "") +
" / " +
exercise + (exercise > 5 ? "🔥" : "") +
" / " +
weight   + (weight > 5 ? "🔥" : "")
```

Examples:
- `0 / 0 / 0` — no entries of any type
- `3 / 1 / 0` — food 3 days, exercise 1 day, no weight
- `6🔥 / 3 / 9🔥` — food and weight exceed threshold, exercise does not

---

## State Transitions

```
Dashboard opens / returns
        ↓
Background thread: StreakDao.getFoodDates(), getExerciseDates(), getWeightDates()
        ↓
StreakCalculator.calculate(dates, today) × 3
        ↓
runOnUiThread: textStreak.setText(buildStreakText(counts))
```

Entry deleted → streak recalculates on next dashboard load (FR-010, covered by the on-resume refresh).

---

## Validation Rules

| Rule | Source |
|---|---|
| Only dates ≤ today are considered (future entries excluded) | Algorithm: anchor can never be a future date |
| Weight streak requires non-null `weight_lbs` | SQL `WHERE weight_lbs IS NOT NULL` |
| Streak of 0 displays as `0` with no fire emoji | `count > 5` is false when count = 0 |
| Fire threshold is strictly > 5 (≥ 6) | Spec FR-006; `count > 5` not `>= 5` |
