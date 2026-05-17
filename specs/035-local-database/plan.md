# Implementation Plan: Switch to Local Database

**Branch**: `035-local-database` | **Date**: 2026-05-17 | **Spec**: [spec.md](spec.md)  
**Input**: Feature specification from `/specs/035-local-database/spec.md`

## Summary

Replace Google Sheets as the primary data store with a local SQLite database using `SQLiteOpenHelper`. All food entries, workout entries, and food list items move to on-device SQLite tables. The three existing repository interfaces (`EntryRepository`, `FoodRepository`, `WorkoutRepository`) gain SQLite implementations; the Sheets implementations are retained for sheet cleanup and the optional food list import. All implementation follows TDD (tests written before code).

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)  
**Primary Dependencies**: Android SDK (SQLite built-in), JUnit 4.13.2, Mockito 5.8.0, Espresso 3.6.1  
**Storage**: Plain SQLite via `SQLiteOpenHelper` — no ORM; 3 tables: `food_entries`, `workout_entries`, `food_list`  
**Testing**: JUnit 4 (unit/Robolectric), Espresso (UI instrumented), Mockito (isolation)  
**Target Platform**: Android (existing min SDK)  
**Project Type**: Mobile app  
**Performance Goals**: Read/write in <1 second (SC-001); food list import <30s for 500 items (SC-003)  
**Constraints**: Offline-capable, app-private storage, no ORM, developer-inspectable DB  
**Scale/Scope**: Single user, personal use, up to 500 food list items

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD — Given/When/Then scenarios | ✅ PASS | All 3 user stories have acceptance scenarios |
| SOLID — Single Responsibility | ✅ PASS | DB helper, DAOs, repositories, and activities stay separate |
| SOLID — Open/Closed | ✅ PASS | Existing interfaces preserved; new SQLite implementations added without modifying callers |
| SOLID — Dependency Inversion | ✅ PASS | Activities depend on repository interfaces, not concrete classes |
| TDD — Red/Green/Refactor | ✅ PASS | Spec mandates tests first; enforced in task ordering |
| Complexity justified | ✅ PASS | `SQLiteOpenHelper` is the simplest viable option for this constraint set |

**Post-design re-check**: Required after data-model.md is complete.

## Project Structure

### Documentation (this feature)

```text
specs/035-local-database/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/           # Phase 1 output
│   └── repository-interfaces.md
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code Layout

```text
app/src/main/java/com/nutritrack/app/
├── db/
│   ├── NutriTrackDatabase.java        # SQLiteOpenHelper — schema + migrations
│   ├── FoodEntryDao.java              # CRUD for food_entries table
│   ├── WorkoutEntryDao.java           # CRUD for workout_entries table
│   └── FoodListDao.java               # CRUD for food_list table
├── repository/
│   ├── EntryRepository.java           # (existing interface — unchanged)
│   ├── FoodRepository.java            # (existing interface — unchanged)
│   ├── WorkoutRepository.java         # (existing interface — unchanged)
│   ├── SqliteEntryRepository.java     # NEW — implements EntryRepository
│   ├── SqliteFoodRepository.java      # NEW — implements FoodRepository
│   ├── SqliteWorkoutRepository.java   # NEW — implements WorkoutRepository
│   ├── SheetsEntryRepository.java     # (existing — retained for import + cleanup)
│   ├── SheetsFoodRepository.java      # (existing — retained for import)
│   └── SheetsWorkoutRepository.java   # (existing — retained)
├── service/
│   └── SheetsImportService.java       # NEW — reads Sheets food list, writes to food_list table
└── ui/
    └── SettingsActivity.java          # MODIFIED — add Import button

app/src/test/java/com/nutritrack/app/
├── db/
│   ├── NutriTrackDatabaseTest.java    # Schema creation + migration tests
│   ├── FoodEntryDaoTest.java
│   ├── WorkoutEntryDaoTest.java
│   └── FoodListDaoTest.java
└── service/
    └── SheetsImportServiceTest.java   # De-duplication, field mapping

app/src/androidTest/java/com/nutritrack/app/
├── db/
│   └── SqliteRepositoryIntegrationTest.java  # On-device round-trip tests
└── ui/
    └── OfflineFoodLoggingTest.java    # Espresso — airplane mode scenario
    └── OfflineWorkoutLoggingTest.java
    └── FoodListImportTest.java
```

**Structure Decision**: Single Android project. New `db/` package for SQLite infrastructure (DAOs + helper). New SQLite repository implementations alongside existing Sheets implementations. No existing packages removed.

## Complexity Tracking

No constitution violations. All complexity is justified by the migration scope.

## Implementation Phases

### Phase A — SQLite Infrastructure (TDD)

Goal: `NutriTrackDatabase` and 3 DAOs with full unit test coverage before any wiring.

1. Write failing unit tests for `NutriTrackDatabase` schema creation
2. Implement `NutriTrackDatabase` (schema v1, `onUpgrade` stub)
3. Write failing unit tests for `FoodEntryDao` (insert, getByDate, delete, update)
4. Implement `FoodEntryDao`
5. Write failing unit tests for `WorkoutEntryDao` (insert, getByDate)
6. Implement `WorkoutEntryDao`
7. Write failing unit tests for `FoodListDao` (insert, getAll, findByName, importBatch)
8. Implement `FoodListDao`

### Phase B — Repository Implementations (TDD)

Goal: SQLite implementations of all three repository interfaces.

1. Write failing unit tests for `SqliteEntryRepository`
2. Implement `SqliteEntryRepository` (wraps `FoodEntryDao`)
3. Write failing unit tests for `SqliteFoodRepository`
4. Implement `SqliteFoodRepository` (wraps `FoodListDao`; `refreshFoodList()` is no-op)
5. Write failing unit tests for `SqliteWorkoutRepository`
6. Implement `SqliteWorkoutRepository` (wraps `WorkoutEntryDao`)

### Phase C — Wire Up Activities

Goal: All activities use SQLite repositories. No behaviour changes.

1. Identify all instantiation sites for `SheetsEntryRepository`, `SheetsFoodRepository`, `SheetsWorkoutRepository`
2. Replace with `SqliteEntryRepository`, `SqliteFoodRepository`, `SqliteWorkoutRepository`
3. `ensureDailyTabExists` call sites: leave in place; `SqliteEntryRepository` returns without action
4. Deprecate `FoodListCache` reads from `MealDetailActivity` — replace with `SqliteFoodRepository.getFoodList()`
5. Run existing unit tests — all must pass green

### Phase D — Food List Import (TDD)

Goal: "Import from Google Sheets" button in Settings imports food list items.

1. Write failing unit tests for `SheetsImportService` (field mapping, de-duplication by name)
2. Implement `SheetsImportService`
3. Add Import button to `SettingsActivity` layout
4. Wire button to `SheetsImportService` with loading state and error handling

### Phase E — Integration & Espresso Tests

Goal: On-device tests covering all User Story acceptance scenarios.

1. Write `SqliteRepositoryIntegrationTest` — round-trip read/write on real device SQLite
2. Write `OfflineFoodLoggingTest` (Espresso) — log entry in airplane mode, verify display
3. Write `OfflineWorkoutLoggingTest` (Espresso) — log workout in airplane mode, verify display
4. Write `FoodListImportTest` (Espresso) — trigger import, verify items appear in search

### Phase F — Regression Verification

1. Run full existing unit test suite — zero regressions
2. Run Espresso suite against SQLite backend
3. Manually verify DB file visible in Android Studio Device File Explorer
