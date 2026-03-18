# Implementation Plan: Weekly Nutrition Totals

**Branch**: `002-weekly-nutrition-totals` | **Date**: 2026-03-18 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/002-weekly-nutrition-totals/spec.md`

## Summary

Add a weekly nutrition summary view to the dashboard that aggregates Calories, Fat Calories, Protein, and Fiber from the last 7 daily tabs. Users toggle between daily and weekly views. The weekly view is relative to the selected date and shows both totals and daily averages.

## Technical Context

**Language/Version**: Java 8 (Android), Java 11 (build tooling)
**Primary Dependencies**: Google Sheets API v4, Google API Client for Android, Play Services Auth, Material Design Components, Gson
**Storage**: Google Sheets (remote — read daily totals from multiple tabs), SharedPreferences (local cache)
**Testing**: JUnit, Espresso (UI), Mockito (unit isolation)
**Target Platform**: Android
**Project Type**: Mobile app
**Performance Goals**: Weekly totals should load within 5 seconds (requires fetching up to 7 tabs)
**Constraints**: Google Sheets API rate limits (60 req/min); fetching 7 tabs sequentially may be slow
**Scale/Scope**: Single-user app, one spreadsheet, up to 7 daily tabs per weekly view

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD (Given/When/Then) | PASS | Spec has acceptance scenarios for all 3 user stories |
| Single Responsibility | PASS | Weekly aggregation logic in separate service from daily totals |
| Open/Closed | PASS | New weekly service extends capability without modifying existing daily totals |
| Liskov Substitution | N/A | No inheritance hierarchy introduced |
| Interface Segregation | PASS | Weekly totals use separate interface from entry operations |
| Dependency Inversion | PASS | Service depends on repository abstraction |
| TDD (Red-Green-Refactor) | PASS | Tasks will follow TDD cycle |
| YAGNI / Simplicity | PASS | Reuses existing `getDailyTotals()` pattern |

## Project Structure

### Documentation (this feature)

```text
specs/002-weekly-nutrition-totals/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/           # Phase 1 output
└── tasks.md             # Phase 2 output (via /speckit.tasks)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── model/
│   ├── DailyTotals.java            # EXISTING: reused as-is
│   └── WeeklySummary.java           # NEW: weekly aggregation with totals + averages
├── repository/
│   ├── SheetsEntryRepository.java   # MODIFIED: add method to fetch multiple days' totals
│   └── EntryRepository.java         # MODIFIED: add weekly totals to interface
├── service/
│   └── WeeklyTotalsService.java     # NEW: aggregation logic + average calculation
└── ui/
    └── DashboardActivity.java       # MODIFIED: add daily/weekly toggle + weekly display

app/src/main/res/layout/
└── activity_dashboard.xml           # MODIFIED: add toggle and weekly totals section

app/src/test/java/com/nutritrack/app/
└── service/
    └── WeeklyTotalsServiceTest.java # NEW: unit tests for aggregation + averages
```

**Structure Decision**: Follows existing Android project structure. Adds one new model, one new service, and extends existing repository and dashboard.

## Complexity Tracking

No constitution violations to justify.
