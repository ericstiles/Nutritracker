# Implementation Plan: Push/Pull Workout Data with Google Sheets

**Branch**: `055-workout-sheets-sync` | **Date**: 2026-06-09 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/055-workout-sheets-sync/spec.md`

## Summary

Add dedicated "Push Workouts" and "Pull Workouts" buttons to the Dashboard that sync all local workout entries with the Workouts tab in Google Sheets. Push appends only unsynced entries (stateless deduplication via set-intersection with existing Sheets rows). Pull imports entries present in Sheets but not locally. Both reuse the existing auth flow and toast feedback pattern from the food push/pull feature. No database migration required.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Google Sheets API v4, Google API Client for Android, Android SDK (existing — no new dependencies)
**Storage**: SQLite via existing `WorkoutEntryDao` + `MigrationRunner`; Google Sheets remote (Workouts tab)
**Testing**: JUnit 5, Mockito 5 (unit); Espresso (UI — device only)
**Target Platform**: Android API 26+ (minSdk 26)
**Project Type**: Mobile app (Android)
**Performance Goals**: Push 30+ entries in under 30 seconds (SC-001)
**Constraints**: Background thread required for all Sheets API calls (FR-007); no new migrations; reuse existing auth/credential infrastructure

## Constitution Check

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD — Given/When/Then scenarios | ✅ PASS | spec.md has 7 acceptance scenarios across 2 user stories |
| SOLID — Single Responsibility | ✅ PASS | `SheetsWorkoutRepository` handles Sheets ops; `WorkoutEntryDao` handles SQLite; `DashboardActivity` handles UI wiring only |
| SOLID — Open/Closed | ✅ PASS | New methods added to existing classes; no existing behavior modified |
| SOLID — Dependency Inversion | ✅ PASS | `DashboardActivity` depends on `SheetsWorkoutRepository` via existing credential injection pattern |
| TDD | ✅ PASS | Tests written before implementation (tasks.md ordered accordingly) |
| No new dependencies | ✅ PASS | All required libraries already in build.gradle |
| No migration required | ✅ PASS | Deduplication is stateless — no schema change |

## Project Structure

### Documentation (this feature)

```text
specs/055-workout-sheets-sync/
├── plan.md              # This file
├── research.md          # Decisions 1–6 ✅
├── data-model.md        # Entities and new code surface ✅
├── quickstart.md        # Manual + automated test guide ✅
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (affected files)

```text
app/src/main/java/com/nutritrack/app/
├── db/
│   └── WorkoutEntryDao.java              # ADD: getAll() method
├── model/
│   └── WorkoutType.java                  # ADD: fromDisplayLabel(String) static method
├── repository/
│   ├── SheetsWorkoutRepository.java      # ADD: pushAllWorkouts(), pullWorkoutsFromSheets()
│   └── SqliteWorkoutRepository.java      # ADD: getAllEntries()
└── ui/
    ├── DashboardActivity.java            # ADD: btnPushWorkouts, btnPullWorkouts wiring
    └── activity_dashboard.xml            # ADD: two new Button elements

app/src/main/res/values/
└── strings.xml                           # ADD: "Push Workouts", "Pull Workouts", 
                                          #      "No workout data in Sheets"

app/src/test/java/com/nutritrack/app/
├── db/
│   └── WorkoutEntryDaoTest.java          # ADD: getAll tests
├── model/
│   └── WorkoutTypeTest.java              # ADD: fromDisplayLabel tests
└── repository/
    └── SheetsWorkoutRepositoryTest.java  # ADD: pushAllWorkouts + pullWorkoutsFromSheets tests
```

**No new files** — all changes extend existing classes or add tests alongside existing test files.

## Complexity Tracking

No constitution violations requiring justification.
