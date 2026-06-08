# Implementation Plan: Daily Workout List

**Branch**: `052-daily-workout-list` | **Date**: 2026-06-07 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/052-daily-workout-list/spec.md`

## Summary

Enhance `AddWorkoutActivity` to display workouts already logged for the selected date at the top of the screen, above the existing add-workout form. P2 adds a delete icon on each row (with a confirmation dialog) backed by a new `deleteById` DAO method. `WorkoutEntry` gains an `id` field so P2 deletions can target specific rows.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK (LinearLayout, ScrollView, AlertDialog — all already on classpath)
**Storage**: Plain SQLite via existing `WorkoutEntryDao` — two new methods, no schema change
**Testing**: JUnit 4 (unit), Espresso (UI, device-only)
**Target Platform**: Android (existing app)
**Project Type**: Mobile app
**Performance Goals**: List loads on background thread in `onCreate`; UI populated via `runOnUiThread`
**Constraints**: No new external dependencies; no RecyclerView (dynamically inflated rows in a LinearLayout)
**Scale/Scope**: Six files changed: layout, model, DAO, Activity, strings, new DAO test

## Constitution Check

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD — Given/When/Then scenarios | ✅ PASS | spec.md has 7 acceptance scenarios across US1 + US2 |
| Single Responsibility | ✅ PASS | DAO handles data; Activity handles UI only |
| Open/Closed | ✅ PASS | Existing DAO extended with new methods, not modified |
| TDD | ✅ PASS | DAO unit tests written before implementation |
| Complexity justified | ✅ PASS | Simplest approach — no RecyclerView, no new screens |

No violations.

## Project Structure

### Documentation (this feature)

```text
specs/052-daily-workout-list/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
└── tasks.md             # /speckit.tasks output
```

### Source Code (files changed)

```text
app/src/main/res/layout/activity_add_workout.xml
    → Wrap in NestedScrollView; add workout-history section (header + dynamic LinearLayout)
      above existing form elements

app/src/main/java/com/nutritrack/app/model/WorkoutEntry.java
    → Add long id field; new 4-arg constructor for reads (id, date, type, value);
      existing 3-arg constructor stays for inserts (id stays 0)

app/src/main/java/com/nutritrack/app/db/WorkoutEntryDao.java
    → Update getByDate() to SELECT the id column and set WorkoutEntry.id on each row
    → Add deleteById(long id)

app/src/main/java/com/nutritrack/app/ui/AddWorkoutActivity.java
    → loadWorkoutHistory() — background thread query → runOnUiThread → buildHistoryRows()
    → buildHistoryRows(List<WorkoutEntry>) — dynamically inflate TextView + ImageButton
      delete icon per entry into layoutWorkoutHistory LinearLayout
    → showDeleteConfirmation(WorkoutEntry) — AlertDialog → deleteById → loadWorkoutHistory()

app/src/main/res/values/strings.xml
    → Add: workout_history_header ("Today's Workouts"),
           workout_no_entries ("No workouts logged yet"),
           workout_delete_confirm_title ("Delete workout?"),
           workout_delete_confirm_message ("Remove this entry?"),
           workout_deleted_toast ("Workout removed")

app/src/test/java/com/nutritrack/app/db/WorkoutEntryDaoTest.java  [NEW]
    → Tests: getByDate returns correct entries with ids; deleteById removes correct row;
      getByDate on empty date returns empty list
```

**Structure Decision**: Single-project Android app, existing package structure unchanged.

## Complexity Tracking

No violations — no entry needed.
