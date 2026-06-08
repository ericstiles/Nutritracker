# Quickstart: Daily Workout List

**Feature**: 052-daily-workout-list
**Date**: 2026-06-07

---

## Overview

These scenarios validate the spec's acceptance criteria in isolation. Each can be run independently.

---

## Scenario 1: History shows two existing entries (US1 AC1)

**Setup**: Insert two workout entries for today before launching `AddWorkoutActivity`.

```java
String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
WorkoutEntryDao dao = new WorkoutEntryDao(db);
dao.insert(new WorkoutEntry(today, WorkoutType.BURPEES, "20"));
dao.insert(new WorkoutEntry(today, WorkoutType.WALKING, "1.5"));
```

**Launch**: `AddWorkoutActivity` with `EXTRA_DATE = today`.

**Expected**: `layoutWorkoutHistory` contains two rows: "Burpees: 20" and "Walking: 1.5". The add-workout form (spinner, value input, save button) is visible below.

---

## Scenario 2: Empty history shows placeholder (US1 AC2)

**Setup**: No inserts.

**Launch**: `AddWorkoutActivity` with `EXTRA_DATE = today`.

**Expected**: `textWorkoutNoEntries` ("No workouts logged yet") is visible. The add-workout form is visible below.

---

## Scenario 3: New entry appears on re-open (US1 AC3)

**Setup**: Log a workout via the save button in `AddWorkoutActivity`; the activity finishes.

**Action**: Re-launch `AddWorkoutActivity` for the same date.

**Expected**: The newly saved entry appears in the history list.

---

## Scenario 4: Past date history is correct (US1 AC4)

**Setup**: Insert one entry for yesterday.

```java
String yesterday = ...; // today minus 1 day
dao.insert(new WorkoutEntry(yesterday, WorkoutType.ELLIPTICAL, "30"));
```

**Launch**: `AddWorkoutActivity` with `EXTRA_DATE = yesterday`.

**Expected**: History shows "Elliptical: 30". Launching with today's date shows empty history.

---

## Scenario 5: Delete one of two entries (US2 AC1)

**Setup**: Two entries inserted for today (Burpees: 20, Walking: 1.5).

**Action**: Tap delete icon on "Burpees: 20" → confirm dialog → tap "Delete".

**Expected**: "Burpees: 20" row is gone; "Walking: 1.5" remains.

---

## Scenario 6: Delete last entry → empty state (US2 AC2)

**Setup**: One entry inserted for today.

**Action**: Tap delete icon → confirm → "Delete".

**Expected**: History area shows "No workouts logged yet" placeholder.

---

## Scenario 7: Cancel delete — entry preserved (US2 AC3)

**Setup**: One entry inserted for today.

**Action**: Tap delete icon → confirm dialog appears → tap "Cancel".

**Expected**: Entry is unchanged; no rows removed.

---

## Integration with AddWorkoutActivity

1. `onCreate()` calls `loadWorkoutHistory()` on a background thread.
2. Background thread calls `WorkoutEntryDao.getByDate(date)`.
3. `runOnUiThread` calls `buildHistoryRows(entries)`:
   - Clears `layoutWorkoutHistory`.
   - If empty: shows `textWorkoutNoEntries`.
   - Else: adds one horizontal `LinearLayout` row per entry (label + delete `ImageButton`).
4. Delete icon → `showDeleteConfirmation(entry)` → `AlertDialog`.
5. On confirm: background thread calls `dao.deleteById(entry.getId())` → `runOnUiThread` calls `loadWorkoutHistory()` again.
