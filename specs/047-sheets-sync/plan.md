# Implementation Plan: Google Sheets Sync (Push & Pull)

**Branch**: `047-sheets-sync` | **Date**: 2026-06-06 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/047-sheets-sync/spec.md`

## Summary

Add two side-by-side buttons (Push / Pull) to the bottom of the daily dashboard. Push deletes the Google Sheets tab for the current date and recreates it from local SQLite entries using the existing `SheetsEntryRepository.insertEntry` write path. Pull reads the Sheets tab via `SheetsEntryRepository.getEntries` and atomically replaces all local SQLite entries for that date.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)  
**Primary Dependencies**: Google Sheets API v4, `SheetsEntryRepository` (existing), `SqliteEntryRepository` (existing), `GoogleAccountCredential` (existing), `ExecutorService` (background threading)  
**Storage**: SQLite (local entries via `FoodEntryDao`) + Google Sheets (remote via Sheets API v4)  
**Testing**: `./gradlew test` (unit), `./gradlew connectedAndroidTest` (instrumented — requires emulator)  
**Target Platform**: Android (API 34 emulator / physical device)  
**Project Type**: Mobile app feature — UI + repository layer changes  
**Performance Goals**: Push and Pull each complete within 10 seconds on a standard connection  
**Constraints**: No new dependencies required; all Sheets API calls must run off the main thread; Pull must be atomic (no partial state on failure)  
**Scale/Scope**: Changes touch `DashboardActivity`, `SheetsEntryRepository`, `FoodEntryDao`, `SqliteEntryRepository`, and `activity_dashboard.xml`

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD — Given/When/Then scenarios | PASS | Two user stories with acceptance scenarios in spec |
| SOLID — Single Responsibility | PASS | New `replaceAllEntriesForDate` scoped to DAO; push/pull logic isolated to new methods in existing repositories |
| TDD — Failing test first | PASS | Unit tests for `replaceAllEntriesForDate` and push/pull helpers written before implementation |
| Complexity justified | PASS | No new abstractions; minimal additions to existing layers |

**Gate result**: PASS — proceed to Phase 0.

## Project Structure

### Documentation (this feature)

```text
specs/047-sheets-sync/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output (N/A — no schema changes)
├── quickstart.md        # Phase 1 output
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── db/
│   └── FoodEntryDao.java                    # Add deleteAllForDate(date)
├── repository/
│   ├── SqliteEntryRepository.java           # Add replaceAllEntriesForDate(date, entries)
│   └── SheetsEntryRepository.java           # Add pushDay(date, entries) helper
├── ui/
│   └── DashboardActivity.java               # Add Push/Pull buttons + background threading
└── res/layout/
    └── activity_dashboard.xml              # Add two-column button row at bottom

app/src/test/java/com/nutritrack/app/
└── db/
    └── FoodEntryDaoTest.java               # Unit test for deleteAllForDate
```
