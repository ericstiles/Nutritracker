# Tasks: Switch to Local Database (035-local-database)

**Input**: Design documents from `/specs/035-local-database/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓, contracts/ ✓

**TDD**: Tests are written FIRST. Every DAO and repository task pair begins with a failing test task before the implementation task.

**Organization**: Tasks grouped by user story for independent delivery.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no shared dependencies)
- **[US#]**: Which user story this task belongs to
- All paths are relative to `app/src/`

---

## Phase 1: Setup — SQLite Infrastructure

**Purpose**: Create the `NutriTrackDatabase` helper that all DAOs and repositories depend on. Nothing else can begin until this is complete.

**⚠️ CRITICAL**: All subsequent phases depend on this phase.

- [x] T001 Write failing unit tests for `NutriTrackDatabase` schema creation (tables food_entries, workout_entries, food_list) and in-memory DB instantiation in `test/java/com/nutritrack/app/db/NutriTrackDatabaseTest.java`
- [x] T002 Implement `NutriTrackDatabase extends SQLiteOpenHelper` (DB name `nutritrack.db`, schema v1, CREATE TABLE statements, index on date columns, `onUpgrade` stub) in `main/java/com/nutritrack/app/db/NutriTrackDatabase.java`

**Checkpoint**: `NutriTrackDatabase` tests pass — DAO implementation can begin

---

## Phase 2: Foundational — DAO Layer (TDD)

**Purpose**: Three DAOs provide all raw CRUD access to SQLite. These are shared by all user stories and must be complete before repository implementations begin.

**⚠️ CRITICAL**: No user story repository work can begin until this phase is complete.

- [x] T003 [P] Write failing unit tests for `FoodEntryDao` covering insert, getByDate (returns list of SheetEntry), update by id, delete by id, getDailyTotals (aggregate join with food_list) in `test/java/com/nutritrack/app/db/FoodEntryDaoTest.java`
- [x] T004 [P] Write failing unit tests for `WorkoutEntryDao` covering insert and getByDate in `test/java/com/nutritrack/app/db/WorkoutEntryDaoTest.java`
- [x] T005 [P] Write failing unit tests for `FoodListDao` covering insert (UNIQUE name constraint), getAll (returns List<Food>), findByName, importBatch (skip existing names) in `test/java/com/nutritrack/app/db/FoodListDaoTest.java`
- [x] T006 [P] Implement `FoodEntryDao` (insert row, SELECT by date mapped to SheetEntry using id as rowIndex, UPDATE by id, DELETE by id, aggregate SELECT for DailyTotals joining food_list) in `main/java/com/nutritrack/app/db/FoodEntryDao.java`
- [x] T007 [P] Implement `WorkoutEntryDao` (INSERT row, SELECT by date mapped to WorkoutEntry) in `main/java/com/nutritrack/app/db/WorkoutEntryDao.java`
- [x] T008 [P] Implement `FoodListDao` (INSERT OR IGNORE by name, SELECT ALL mapped to Food, findByName, importBatch skipping existing names) in `main/java/com/nutritrack/app/db/FoodListDao.java`

**Checkpoint**: All DAO tests green — repository implementation can now begin in parallel

---

## Phase 3: User Story 1 — Log Entries Without Network (Priority: P1) 🎯 MVP

**Goal**: A user can log food entries and workouts with no internet connection; data saves instantly and appears in the app.

**Independent Test**: Enable airplane mode. Log a food entry and a workout. Verify both appear immediately in the app with no error or loading spinner.

**Acceptance scenarios covered**: US1-1, US1-2, US1-3, US1-4

- [x] T009 [US1] Write failing unit tests for `SqliteEntryRepository` implementing `EntryRepository` — covers insertEntry (tabName as date), ensureDailyTabExists (no-op), getDailyTotals, addFoodToList, getEntries, updateEntry, deleteEntry, getWeeklyTotals in `test/java/com/nutritrack/app/repository/SqliteEntryRepositoryTest.java`
- [x] T010 [US1] Implement `SqliteEntryRepository implements EntryRepository` delegating to `FoodEntryDao`; `ensureDailyTabExists` is a no-op; `tabName` parameter used as date column value in `main/java/com/nutritrack/app/repository/SqliteEntryRepository.java`
- [x] T011 [P] [US1] Write failing unit tests for `SqliteWorkoutRepository` implementing `WorkoutRepository` — covers appendWorkout in `test/java/com/nutritrack/app/repository/SqliteWorkoutRepositoryTest.java`
- [x] T012 [P] [US1] Implement `SqliteWorkoutRepository implements WorkoutRepository` delegating to `WorkoutEntryDao` in `main/java/com/nutritrack/app/repository/SqliteWorkoutRepository.java`
- [x] T013 [P] [US1] Write failing unit tests for `SqliteFoodRepository` implementing `FoodRepository` — covers getFoodList (returns from DB), refreshFoodList (no-op) in `test/java/com/nutritrack/app/repository/SqliteFoodRepositoryTest.java`
- [x] T014 [P] [US1] Implement `SqliteFoodRepository implements FoodRepository`; `getFoodList()` reads from `FoodListDao`; `refreshFoodList()` is a no-op in `main/java/com/nutritrack/app/repository/SqliteFoodRepository.java`
- [x] T015 [US1] Replace `SheetsEntryRepository` instantiation with `SqliteEntryRepository` in `FoodDetailActivity` and `AddFoodToListActivity` in `main/java/com/nutritrack/app/ui/FoodDetailActivity.java` and `AddFoodToListActivity.java`
- [x] T016 [US1] Replace `SheetsWorkoutRepository` instantiation with `SqliteWorkoutRepository` in `AddWorkoutActivity` in `main/java/com/nutritrack/app/ui/AddWorkoutActivity.java`
- [x] T017 [US1] Replace `SheetsFoodRepository` instantiation with `SqliteFoodRepository` in `MainActivity`; remove `loadFoodList()` network call and replace with synchronous `getFoodList()` call in `main/java/com/nutritrack/app/ui/MainActivity.java`
- [x] T018 [US1] Replace `FoodListCache` reads in `MealDetailActivity` with `SqliteFoodRepository.getFoodList()` (remove SharedPreferences cache reads for food list display) in `main/java/com/nutritrack/app/ui/MealDetailActivity.java`
- [ ] T019 [US1] Write Espresso test `OfflineFoodLoggingTest`: launch app, disable network (mock or flag), log a food entry, assert entry appears in UI with no error dialog in `androidTest/java/com/nutritrack/app/ui/OfflineFoodLoggingTest.java` ⚠️ Requires connected device: `./gradlew connectedAndroidTest`
- [ ] T020 [US1] Write Espresso test `OfflineWorkoutLoggingTest`: launch app, log a workout, assert workout appears in UI with no error dialog in `androidTest/java/com/nutritrack/app/ui/OfflineWorkoutLoggingTest.java` ⚠️ Requires connected device: `./gradlew connectedAndroidTest`

**Checkpoint**: US1 complete — app logs food and workouts offline. Verify SC-001 (<1 second save).

---

## Phase 4: User Story 3 — All Existing Features Work Unchanged (Priority: P1)

**Goal**: Every existing screen works correctly with local SQLite storage — date navigation, weekly totals, meal detail view, food list management, and entry edit/delete.

**Independent Test**: Run the full app feature set manually against SQLite; all existing UI behaviors match pre-migration behavior.

**Acceptance scenarios covered**: US3-1, US3-2, US3-3, US3-4

- [x] T021 [US3] Replace `SheetsEntryRepository` instantiation with `SqliteEntryRepository` in `DashboardActivity` (daily totals, weekly totals query, date navigation) in `main/java/com/nutritrack/app/ui/DashboardActivity.java`
- [x] T022 [P] [US3] Replace `SheetsEntryRepository` instantiation with `SqliteEntryRepository` in `EditEntriesActivity` and `EditEntryActivity` (getEntries, updateEntry, deleteEntry) in `main/java/com/nutritrack/app/ui/EditEntriesActivity.java` and `EditEntryActivity.java`
- [x] T023 [P] [US3] Replace `SheetsEntryRepository` instantiation with `SqliteEntryRepository` in `MealDetailActivity` (getEntries for meal display) in `main/java/com/nutritrack/app/ui/MealDetailActivity.java`
- [x] T024 [US3] Write instrumented integration test `SqliteRepositoryIntegrationTest`: insert food entries and workout entries, read back by date, verify round-trip correctness, verify date isolation in `androidTest/java/com/nutritrack/app/db/SqliteRepositoryIntegrationTest.java` ⚠️ Requires connected device: `./gradlew connectedAndroidTest`
- [x] T025 [US3] Run full existing JUnit unit test suite (`./gradlew test`) and fix any regressions introduced by repository wiring changes — target: zero new failures
- [ ] T026 [US3] Write Espresso test `DateNavigationTest`: log entries on two different dates, navigate between dates in DashboardActivity, assert each date shows only its own data in `androidTest/java/com/nutritrack/app/ui/DateNavigationTest.java` ⚠️ Requires connected device: `./gradlew connectedAndroidTest`

**Checkpoint**: US3 complete — all existing features verified against SQLite. Verify SC-002 (zero regressions).

---

## Phase 5: User Story 2 — Import Food List from Google Sheets (Priority: P2)

**Goal**: User taps "Import from Google Sheets" in Settings, food list items are fetched from their Sheets "List" tab and saved to the local `food_list` table. Duplicate names are skipped.

**Independent Test**: With an existing "List" tab in Google Sheets, tap Import in Settings. After completion, food items from Sheets appear in the food search screen.

**Acceptance scenarios covered**: US2-1, US2-2, US2-3, US2-4

- [x] T027 [US2] Write failing unit tests for `SheetsImportService` covering: successful import writes all items to FoodListDao, de-duplication skips existing names, network error propagates as Exception, empty Sheets list results in zero inserts in `test/java/com/nutritrack/app/service/SheetsImportServiceTest.java`
- [x] T028 [US2] Implement `SheetsImportService` using `SheetsFoodRepository` to read food list from Sheets and `FoodListDao.importBatch()` to write to SQLite, skipping items where name already exists in `main/java/com/nutritrack/app/service/SheetsImportService.java`
- [x] T029 [US2] Add "Import from Google Sheets" button to Settings screen layout in `main/res/layout/activity_settings.xml`
- [x] T030 [US2] Wire Import button in `SettingsActivity`: check Google Sign-In state (prompt if not signed in), show progress indicator, call `SheetsImportService.importFoodList()` on background thread, show success or error message with retry option in `main/java/com/nutritrack/app/ui/SettingsActivity.java`
- [ ] T031 [US2] Write Espresso test `FoodListImportTest`: navigate to Settings, tap Import button (with Sheets mocked or stubbed), verify imported food items appear in food search screen in `androidTest/java/com/nutritrack/app/ui/FoodListImportTest.java`

**Checkpoint**: US2 complete — food list importable from Sheets on demand. Verify SC-003 (<30s for 500 items), SC-005 (all items present after import).

---

## Final Phase: Polish & Cross-Cutting Concerns

**Purpose**: Inspectability verification, lint, and cleanup.

- [ ] T032 Verify `nutritrack.db` is visible in Android Studio Device File Explorer on a debug build and can be pulled via `adb pull /data/data/com.nutritrack.app/databases/nutritrack.db` — document result in quickstart.md
- [x] T033 Remove stale write calls to `FoodListCache` (now obsolete as SQLite is source of truth); retain the class itself for any remaining read fallback usages in `main/java/com/nutritrack/app/util/FoodListCache.java` and callers
- [x] T034 Run Android Lint (`./gradlew lint`) and resolve any warnings introduced by new `db/` or `service/` classes

---

## Dependencies

```
T001 → T002 → T003, T004, T005 (parallel)
T003 → T006
T004 → T007
T005 → T008
T006, T007, T008 → T009, T011, T013 (parallel)
T009 → T010 → T015
T011 → T012 → T016
T013 → T014 → T017, T018
T015, T016, T017, T018 → T019, T020
T019, T020 → T021 → T022, T023 (parallel) → T024 → T025 → T026
T026 → T027 → T028 → T029 → T030 → T031
T031 → T032, T033, T034 (parallel)
```

## Parallel Execution Opportunities

| Story | Can run in parallel |
|-------|---------------------|
| Phase 2 (DAOs) | T003, T004, T005 simultaneously; then T006, T007, T008 simultaneously |
| Phase 3 (US1) | T011+T013 with T009 after T009 test is written; T015+T016+T017 after their repos done |
| Phase 4 (US3) | T022 and T023 with T021 in progress |
| Final | T032, T033, T034 simultaneously |

## Implementation Strategy (MVP First)

**MVP**: Phases 1 + 2 + 3 — delivers US1 (offline food and workout logging). App is fully functional offline after Phase 3.

**Full delivery**: Add Phase 4 (US3 regression verification) before any release.

**Import feature**: Phase 5 (US2) can ship in a follow-on release if needed.

---

## Summary

| Phase | Tasks | User Story |
|-------|-------|-----------|
| Phase 1: Setup | T001–T002 | — |
| Phase 2: Foundational (DAOs) | T003–T008 | — |
| Phase 3: US1 Offline Logging | T009–T020 | US1 (P1) |
| Phase 4: US3 Regression | T021–T026 | US3 (P1) |
| Phase 5: US2 Import | T027–T031 | US2 (P2) |
| Final: Polish | T032–T034 | — |
| **Total** | **34 tasks** | |
