# Research: Daily Activity Streak Counter

**Feature**: 050-daily-streak  
**Date**: 2026-06-07

---

## Data Sources

### Decision: Read directly from existing SQLite tables

**Rationale**: All three streak types map to already-existing tables with date columns. No new schema migration is needed.

| Streak type | Table | Date column | "Has entry" condition |
|---|---|---|---|
| Food | `food_entries` | `date TEXT` (YYYY-MM-DD) | At least one row for that date |
| Exercise | `workout_entries` | `date TEXT` (YYYY-MM-DD) | At least one row for that date |
| Weight | `daily_snapshots` | `date TEXT` (YYYY-MM-DD) | Row exists with non-null `weight_lbs` |

**Alternatives considered**:
- Count only within a recent window (e.g., last 90 days): rejected — spec requires unbounded backward scan.
- Add a dedicated streak cache table: rejected — over-engineered; real-time recalculation is fast on a phone-sized SQLite dataset.

---

## Streak Calculation Algorithm

### Decision: SQL `SELECT DISTINCT date` → Java backward-walk

**Rationale**: Pulling all distinct dates once per streak type and walking them in Java is simple, correct, and avoids complex SQL window functions (unavailable in older SQLite versions bundled with Android).

**Algorithm**:
```
Input: sortedDatesDesc (list of "YYYY-MM-DD" strings, newest first), today
Output: streak count (integer ≥ 0)

anchor ← today if today in sortedDatesDesc
       else yesterday if yesterday in sortedDatesDesc
       else return 0   // streak is 0

count ← 1
prev  ← anchor
for each date in sortedDatesDesc after anchor:
    if date == prev minus one day:
        count++
        prev ← date
    else:
        break   // gap found; consecutive run ends
return count
```

**Grace period** (FR-005): if today has no entry but yesterday does, the anchor is yesterday. The streak value is preserved. If tomorrow also passes with no entry, the next dashboard load will find no anchor → 0.

**Future-dated entries** (edge case): entries with `date > today` are excluded by the anchor logic — only dates ≤ today are considered.

**Alternatives considered**:
- Pure SQL `WITH RECURSIVE` streak: rejected — SQLite recursive CTEs are supported but produce harder-to-test SQL and require careful Android version compatibility checks.
- Android `LiveData` / Room: rejected — project uses raw SQLiteOpenHelper with no ORM.

---

## Code Architecture

### Decision: New `StreakDao` + `StreakCalculator` classes

**Rationale**: Streak queries cut across three different tables and don't belong in any single existing DAO. A thin `StreakDao` holds the three SQL queries; `StreakCalculator` holds the pure-Java algorithm (no Android deps → easily unit-tested with JUnit without Robolectric).

**New classes**:

| Class | Package | Responsibility |
|---|---|---|
| `StreakDao` | `com.nutritrack.app.db` | Three SQL queries returning `List<String>` of distinct dates |
| `StreakCalculator` | `com.nutritrack.app.streak` (new package) | Stateless algorithm: takes sorted date lists + today → three int counts |

**Existing classes modified**:

| Class | Change |
|---|---|
| `DashboardActivity` | Add `TextView textStreak`; call `loadStreaks()` from `showDashboard()` and `onResume()` |
| `activity_dashboard.xml` | Add streak `TextView` above the daily/weekly toggle |

**Alternatives considered**:
- Add `getDistinctDates()` to each existing DAO: rejected — streak queries are logically related to each other; grouping them in one DAO makes the intent clearer and avoids scattering streak-related SQL across three files.
- Put streak logic directly in `DashboardActivity`: rejected — untestable; `StreakCalculator` as pure Java allows isolated unit tests.

---

## UI Placement

### Decision: `TextView` above the Daily/Weekly toggle in `activity_dashboard.xml`

**Rationale**: The spec requires the streak display to be visible in the dashboard header without scrolling (FR-011). The dashboard root is a `LinearLayout`; inserting a `TextView` at position 0 (before the toggle group) ensures it is always the first element visible on the screen.

**Display format**: `"3 / 1 / 0"` or `"6🔥 / 3 / 9🔥"` — built in Java with `StringBuilder`.

**Alternatives considered**:
- Inline in the toggle group header: rejected — toggle group is a `MaterialButtonToggleGroup` and cannot contain arbitrary children.
- Below the toggle group: rejected — the toggle is already at the very top of the current layout; putting the streak below means it appears after UI controls, not before.

---

## Refresh Trigger

### Decision: Reload streaks in `onResume()` and on first `showDashboard()` call

**Rationale**: `DashboardActivity.onResume()` already reloads nutrition data each time the screen is returned to (line 518). Adding `loadStreaks()` there keeps refresh behavior consistent with the rest of the dashboard. FR-008 requires refresh on every open or return to the dashboard.

**Implementation**: Run streak DAO queries on a background thread (consistent with existing `loadDateIntoCache` pattern); update the `TextView` on the UI thread via `runOnUiThread()`.

---

## Dependencies

No new external libraries required. All functionality uses:
- `android.database.sqlite.SQLiteDatabase` (existing)
- `java.text.SimpleDateFormat` (existing, for date arithmetic)
- `java.util.Calendar` (existing, for subtracting one day)
