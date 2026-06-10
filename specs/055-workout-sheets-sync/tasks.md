# Tasks: Push/Pull Workout Data with Google Sheets

**Input**: Design documents from `/specs/055-workout-sheets-sync/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, quickstart.md ✅

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to
- Include exact file paths in descriptions

---

## Phase 1: Setup

*(No new project structure needed — all infrastructure, libraries, and Sheets API integration are already in place.)*

---

## Phase 2: Foundational — Shared UI Infrastructure

**Purpose**: Layout and string resources used by both push (US1) and pull (US2) buttons. Must be complete before wiring either button in DashboardActivity.

- [X] T001 Add string resources to `app/src/main/res/values/strings.xml`: `push_workouts` ("Push Workouts"), `pull_workouts` ("Pull Workouts"), `pushed_workouts_to_sheets` ("Pushed to Sheets"), `pulled_workouts_from_sheets` ("Pulled from Sheets"), `push_workouts_failed` ("Push failed: %s"), `pull_workouts_failed` ("Pull failed: %s"), `no_workout_data_in_sheets` ("No workout data in Sheets")
- [X] T002 Add two new Button elements to `app/src/main/res/layout/activity_dashboard.xml`: `btnPushWorkouts` (label "Push Workouts") and `btnPullWorkouts` (label "Pull Workouts"), positioned near the existing workout chip — styled consistently with the existing `btnPushToSheets`/`btnPullFromSheets` food sync buttons

---

## Phase 3: User Story 1 — Push Local Workout Entries to Google Sheets (Priority: P1)

**Story goal**: A dedicated "Push Workouts" button on the Dashboard uploads all local workout entries to the Workouts tab in Google Sheets — appending only entries not already present, and auto-creating the tab if needed.

**Independent test criteria**: Log 3 workouts locally. Tap "Push Workouts". Open Google Sheets — verify all 3 rows appear in Workouts tab. Tap again — verify no duplicates added.

- [X] T003 [P] [US1] Add test methods to `app/src/test/java/com/nutritrack/app/db/WorkoutEntryDaoTest.java`: `getAll_returnsAllEntries_orderedByDateThenId` (insert 3 entries on different dates, verify getAll returns them in date+id order) and `getAll_returnsEmpty_whenNoEntries`
- [X] T004 [P] [US1] Create `app/src/test/java/com/nutritrack/app/repository/SheetsWorkoutRepositoryTest.java` with tests for `pushAllWorkouts`: `pushAllWorkouts_appendsOnlyNewEntries` (Sheets has 2 rows, local has 5 — verify 3 appended), `pushAllWorkouts_noop_whenAllAlreadySynced` (local 3 entries all match Sheets rows — verify no append call), `pushAllWorkouts_createsWorkoutsTab_whenAbsent` (Workouts tab missing — verify AddSheetRequest fired before append)
- [X] T005 [US1] Add `public List<WorkoutEntry> getAll()` to `app/src/main/java/com/nutritrack/app/db/WorkoutEntryDao.java`: query `SELECT id, date, workout_type, value, time FROM workout_entries ORDER BY date, id` — mirrors existing `getByDate()` cursor logic but without date filter (depends on T003 tests)
- [X] T006 [US1] Add `public List<WorkoutEntry> getAllEntries()` to `app/src/main/java/com/nutritrack/app/repository/SqliteWorkoutRepository.java`: delegates to `dao.getAll()` (depends on T005)
- [X] T007 [US1] Add `public void pushAllWorkouts(List<WorkoutEntry> localEntries) throws Exception` to `app/src/main/java/com/nutritrack/app/repository/SheetsWorkoutRepository.java`: (1) fetch all existing Workouts tab rows via `values().get(spreadsheetId, "Workouts!A:D")`; if tab absent (404 or empty), auto-create it via `AddSheetRequest` in a `batchUpdate`; (2) build `Set<String>` of composite keys from Sheets rows (`date|typeLabel|value|time`); (3) for each local entry whose composite key is NOT in the set, call `values().append(...)` to add a 4-column row (date, workoutTypeDisplayLabel, value, time-or-empty) (depends on T004 tests, T006)
- [X] T008 [US1] Wire `btnPushWorkouts` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: declare `Button btnPushWorkouts`; in `onCreate()` after existing sync buttons: `btnPushWorkouts = findViewById(R.id.btnPushWorkouts)`, set `OnClickListener` that (a) checks sign-in (same pattern as `btnPushToSheets`), (b) disables `btnPushWorkouts`, (c) runs `sqliteWorkoutRepository.getAllEntries()` + `sheetsWorkoutRepository.pushAllWorkouts(entries)` on background thread, (d) toasts "Pushed to Sheets" or "Push failed: [msg]" on main thread, (e) re-enables button (depends on T001, T002, T007)

---

## Phase 4: User Story 2 — Pull Workout Entries from Google Sheets (Priority: P2)

**Story goal**: A "Pull Workouts" button on the Dashboard reads all rows from the Workouts tab and imports any entries not already present locally — with graceful handling when the tab is empty or absent.

**Independent test criteria**: Manually add a row to the Workouts tab in Google Sheets. Tap "Pull Workouts". Verify the entry appears in the app's workout history. Tap again — verify no duplicate created.

- [ ] T009 [P] [US2] Add test methods to `app/src/test/java/com/nutritrack/app/model/WorkoutTypeTest.java` (create file if absent): `fromDisplayLabel_returnsCorrectType` (verify "Burpees" → `WorkoutType.BURPEES`, etc. for all valid labels) and `fromDisplayLabel_returnsNull_forUnknownLabel` (verify unknown string → null)
- [ ] T010 [P] [US2] Add tests to `app/src/test/java/com/nutritrack/app/repository/SheetsWorkoutRepositoryTest.java` for `pullWorkoutsFromSheets`: `pullWorkoutsFromSheets_returnsAllRows` (Sheets has 3 rows → returns 3 WorkoutEntry), `pullWorkoutsFromSheets_returnsEmpty_whenTabMissing`, `pullWorkoutsFromSheets_handlesThreeColumnRows_timeIsNull` (rows with no column D → time = null)
- [ ] T011 [US2] Add `public static WorkoutType fromDisplayLabel(String label)` to `app/src/main/java/com/nutritrack/app/model/WorkoutType.java`: iterates `values()`, returns enum whose `getDisplayLabel()` matches the given label (case-sensitive); returns `null` if no match (depends on T009 tests)
- [X] T012 [US2] Add `public List<WorkoutEntry> pullWorkoutsFromSheets() throws Exception` to `app/src/main/java/com/nutritrack/app/repository/SheetsWorkoutRepository.java`: (1) call `values().get(spreadsheetId, "Workouts!A:D")`; if tab absent (no data or 404), return empty list; (2) parse each row: col A=date, col B=workoutTypeLabel → `WorkoutType.fromDisplayLabel()`; skip row if type is null (unrecognized); col C=value, col D=time (optional, null if absent); (3) return list of `WorkoutEntry` objects (depends on T010 tests, T011)
- [X] T013 [US2] Wire `btnPullWorkouts` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: declare `Button btnPullWorkouts`; in `onCreate()`: `btnPullWorkouts = findViewById(R.id.btnPullWorkouts)`, set `OnClickListener` that (a) checks sign-in, (b) disables `btnPullWorkouts`, (c) calls `sheetsWorkoutRepository.pullWorkoutsFromSheets()` on background thread, (d) deduplicates against local entries (fetch local `getAllEntries()`, build composite key set, insert only new entries via `sqliteWorkoutRepository.appendWorkout()`), (e) toasts "Pulled from Sheets", "No workout data in Sheets" (empty result), or "Pull failed: [msg]" on main thread, (f) re-enables button (depends on T001, T002, T012, T006)

---

## Phase 5: Polish & Cross-Cutting Concerns

- [X] T014 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew test` and fix any failures
- [X] T015 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew lint` and fix any new warnings

---

## Dependencies

```
T001, T002 (strings + layout) → foundational, no deps
T003, T004 (US1 tests) → can run in parallel with T009, T010 (US2 tests) [P]
T005 (WorkoutEntryDao.getAll) → depends on T003
T006 (SqliteWorkoutRepository.getAllEntries) → depends on T005
T007 (SheetsWorkoutRepository.pushAllWorkouts) → depends on T004, T006
T008 (Dashboard push wiring) → depends on T001, T002, T007
T009, T010 (US2 tests) → can run in parallel with T003, T004 [P]
T011 (WorkoutType.fromDisplayLabel) → depends on T009
T012 (SheetsWorkoutRepository.pullWorkoutsFromSheets) → depends on T010, T011
T013 (Dashboard pull wiring) → depends on T001, T002, T006, T012
T014 (tests) → depends on T008, T013
T015 (lint) → depends on T014
```

## Parallel Opportunities

- T001 + T002 run in parallel (different files)
- T003 + T004 + T009 + T010 (all test files) can all run in parallel at once
- T007 and T011 can run in parallel after their respective test tasks pass
- US1 and US2 can progress in parallel after T001, T002 complete

## Implementation Strategy

**MVP (US1 — Push only)**: T001 → T002 → T003+T004 → T005 → T006 → T007 → T008 → T014 → T015

Full feature: add T009+T010 → T011 → T012 → T013 after MVP.
