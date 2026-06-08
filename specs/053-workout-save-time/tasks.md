# Tasks: Workout Save Time

**Input**: Design documents from `/specs/053-workout-save-time/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, quickstart.md ✅

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to
- Include exact file paths in descriptions

---

## Phase 1: Setup

*(No new project structure needed — all infrastructure already present.)*

---

## Phase 2: Foundational — Migration & Model

**Purpose**: The new `time` column and the updated `WorkoutEntry` model are required by the single user story. These must be complete before any DAO or UI work.

- [X] T001 Create `app/src/main/java/com/nutritrack/app/db/migrations/V5WorkoutTime.java` implementing `Migration` with `ALTER TABLE workout_entries ADD COLUMN time TEXT`; register it in `app/src/main/java/com/nutritrack/app/db/MigrationRegistry.java`; increment `DB_VERSION` from 4 to 5 in `app/src/main/java/com/nutritrack/app/db/NutriTrackDatabase.java`
- [X] T002 Add `String time` field (nullable) to `WorkoutEntry` in `app/src/main/java/com/nutritrack/app/model/WorkoutEntry.java`: add 5-arg constructor `WorkoutEntry(long id, String date, WorkoutType workoutType, String value, String time)`; update 3-arg constructor to delegate to 5-arg with `time = null`; add `getTime()` getter

---

## Phase 3: User Story 1 — See the Time Each Workout Was Logged (P1)

**Story goal**: Every newly saved workout entry shows the time it was saved in the history list on the Add Workout screen. Old entries display without a time. The time is captured at save and shown in 12-hour format.

**Independent test criteria**: Log a workout; confirm its row in the history list shows a time matching the current clock. Pre-existing entries (no time in DB) display cleanly with no crash.

- [X] T003 [US1] Update `WorkoutEntryDao.getByDate()` in `app/src/main/java/com/nutritrack/app/db/WorkoutEntryDao.java` to SELECT the `time` column and pass it to the new 5-arg `WorkoutEntry` constructor (use `cursor.getString(cursor.getColumnIndexOrThrow("time"))` — returns null for old rows)
- [X] T004 [US1] Update `WorkoutEntryDao.insert()` in `app/src/main/java/com/nutritrack/app/db/WorkoutEntryDao.java` to accept and persist the `time` field: `values.put("time", entry.getTime())` (null-safe — inserts NULL for old-style entries)
- [X] T005 [US1] Capture save time in `AddWorkoutActivity.onSaveClicked()` in `app/src/main/java/com/nutritrack/app/ui/AddWorkoutActivity.java`: use `new SimpleDateFormat("HH:mm", Locale.US).format(new Date())` and pass it to `WorkoutEntry` via the 3-arg constructor's time param — update the constructor call to use the 5-arg form: `new WorkoutEntry(0L, date, selectedType, value, time)`
- [X] T006 [US1] Add static helper method `formatTimeForDisplay(String time)` to `AddWorkoutActivity` in `app/src/main/java/com/nutritrack/app/ui/AddWorkoutActivity.java`: parses `"HH:mm"` string and returns `"h:mm a"` format using `SimpleDateFormat`; returns `""` when `time` is null or blank; used in `buildHistoryRows()`
- [X] T007 [US1] Update `buildHistoryRows()` in `app/src/main/java/com/nutritrack/app/ui/AddWorkoutActivity.java`: change the label `TextView` text from `entry.getWorkoutType().getDisplayLabel() + ": " + entry.getValue()` to append the formatted time when non-empty: `"Type: value  h:mm AM"` (two spaces before time)
- [X] T008 [P] [US1] Write unit tests in `app/src/test/java/com/nutritrack/app/db/WorkoutEntryDaoTest.java`: `insert_roundtrip_preservesTime` (insert entry with time `"09:14"`, getByDate returns same time), `getByDate_nullTimeForOldRows` (insert via raw SQL without time column, assert getTime() is null), `insert_nullTime_doesNotCrash` (insert with null time, no exception)

---

## Phase 4: Polish & Cross-Cutting Concerns

- [X] T009 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew test` and fix any failures
- [X] T010 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew lint` and fix any new warnings

---

## Dependencies

```
T001 → T002 → T003 → T004 → T005 → T006 → T007
T008 can run in parallel with T003–T007 (different concerns in same DAO file, but tests read DB state so must run after T003/T004 are complete — run after T004)
T009 → T010 (after all implementation tasks)
```

## Parallel Opportunities

- T008 (DAO tests) can run alongside T005–T007 (UI changes) — different files
- T009 and lint are sequential (lint after tests pass)

## Implementation Strategy

**MVP (single story)**: T001 → T002 → T003 → T004 → T005 → T006 → T007 → T008 → T009 → T010

All tasks in order above — this feature has one user story so there is no incremental split.
