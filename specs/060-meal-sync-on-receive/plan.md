# Implementation Plan: Meal Sync on Receive

**Branch**: `060-meal-sync-on-receive` | **Date**: 2026-06-12 | **Spec**: [spec.md](spec.md)  
**Input**: Feature specification from `/specs/060-meal-sync-on-receive/spec.md`

## Summary

When device B receives a `MEAL_ENTRY` Pub/Sub notification from device A, it must automatically fetch the updated meal entries from Google Sheets and replace its local SQLite data — so the dashboard shows remote changes without any user action. The approach introduces a `RemoteMealSyncPort` interface (SOLID Dependency Inversion) with a concrete `SheetsMealSyncAdapter` that wires existing `SheetsEntryRepository.getEntries()` → `SqliteEntryRepository.replaceAllEntriesForDate()`. `MealChangeHandler` receives the port via constructor and calls `syncForDate()` before broadcasting `ACTION_MEAL_ENTRY_CHANGED`.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)  
**Primary Dependencies**: Google Sheets API v4, Google API Client for Android, `GoogleAccountCredential` (Play Services Auth) — all existing; no new dependencies  
**Storage**: SQLite (local) via `SqliteEntryRepository` + `FoodEntryDao`; Google Sheets (remote) via `SheetsEntryRepository`  
**Testing**: JUnit 4, Mockito 5.x  
**Target Platform**: Android (min SDK per existing project)  
**Project Type**: Mobile app  
**Performance Goals**: Fetch + replace must complete within the 60-second window defined in SC-001; UI must remain fully interactive during background fetch (SC-004)  
**Constraints**: Must not crash on network failure or null credential; self-originated notifications must not trigger a fetch  
**Scale/Scope**: Single-user cross-device feature; one date's worth of entries per sync event

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| BDD scenarios written first | ✅ Pass | spec.md has Given/When/Then for US1 and US2 |
| SOLID compliance | ✅ Pass | `RemoteMealSyncPort` interface enforces Dependency Inversion; `MealChangeHandler` stays testable |
| TDD approach | ✅ Pass | Tests will be written before implementation per constitution |
| Single Responsibility | ✅ Pass | `SheetsMealSyncAdapter` handles only the fetch+replace; handler handles only routing |
| No direct dependency on concrete classes in handler | ✅ Pass | Handler depends on `RemoteMealSyncPort`, not on Sheets or SQLite repos |

**Post-design re-check**: All gates pass. The interface approach cleanly satisfies ISP and DIP. No violations requiring justification.

## Project Structure

### Documentation (this feature)

```text
specs/060-meal-sync-on-receive/
├── plan.md              # This file
├── spec.md              # Feature specification
├── research.md          # Phase 0 decisions
├── data-model.md        # Phase 1 entities and interface contracts
├── quickstart.md        # Phase 1 integration scenarios
├── checklists/
│   └── requirements.md  # Spec quality checklist (all pass)
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── pubsub/
│   ├── RemoteMealSyncPort.java         # NEW — interface
│   ├── SheetsMealSyncAdapter.java      # NEW — concrete adapter
│   └── MealChangeHandler.java          # MODIFIED — inject port, call syncForDate()
└── ui/
    └── DashboardActivity.java           # MODIFIED — wire SheetsMealSyncAdapter on sign-in

app/src/test/java/com/nutritrack/app/
└── pubsub/
    ├── MealChangeHandlerTest.java       # NEW — verify sync called / not called
    └── SheetsMealSyncAdapterTest.java   # NEW — date conversion, credential guard, fetch-replace
```

**Structure Decision**: Single Android project. All new production files go in `pubsub/` alongside existing Pub/Sub infrastructure. Tests mirror the production package structure.

## Complexity Tracking

> No Constitution Check violations. Section left intentionally minimal.

No new complexity introduced beyond what SOLID requires.
