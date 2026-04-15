# Implementation Plan: Fix Food Insert — Populate Default Column

**Branch**: `025-fix-food-default-col` | **Date**: 2026-04-14 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/025-fix-food-default-col/spec.md`

## Summary

The food list Google Sheet has a new "Default" column inserted at position D. The app's food-row write path (`NewFoodListEntry.toRowValues()`) does not include a value for this column, causing newly created foods to have a blank Default cell (and all columns from D onward to misalign). The fix inserts the `servingSize` value at position D in the row values list. Additionally, since no edit-food UI or update method currently exists, the data-write layer for edit will be scaffolded as part of this fix so it is ready when the edit UI is built.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Google Sheets API v4, Google API Client for Android, Material Design Components, Gson
**Storage**: Google Sheets (remote food list — "List" tab); SharedPreferences via `FoodListCache` (local cache)
**Testing**: JUnit 4 (unit), Mockito (unit isolation), Espresso (UI/integration)
**Target Platform**: Android
**Project Type**: Mobile app
**Performance Goals**: No new latency introduced — single extra column value in existing API call
**Constraints**: Column D in the sheet is now "Default"; all columns D-P in the existing write path shift to E-Q
**Scale/Scope**: Single food list tab; fix touches one model method and one repository method

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD — spec has Given/When/Then scenarios | PASS | Spec has 5 acceptance scenarios across 2 user stories |
| SOLID — Single Responsibility | PASS | Fix is isolated to `NewFoodListEntry.toRowValues()` and `SheetsEntryRepository.addFoodToList()` |
| SOLID — Open/Closed | PASS | No new abstractions required; extending existing row-value list |
| SOLID — Dependency Inversion | PASS | No new dependencies introduced |
| TDD — tests written before implementation | REQUIRED | Tests for `toRowValues()` and `addFoodToList()` must be written first |
| Conventional commits | REQUIRED | Use fix commit type |

**Gate result**: PASS — no violations. Proceed to research.

## Project Structure

### Documentation (this feature)

```text
specs/025-fix-food-default-col/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (affected files)

```text
app/src/main/java/com/nutritrack/app/
├── model/
│   └── NewFoodListEntry.java          # toRowValues() — add Default column at position D
└── repository/
    └── SheetsEntryRepository.java     # addFoodToList() — range update A:Q; addUpdateFoodInList() — new method

app/src/test/java/com/nutritrack/app/
├── model/
│   └── NewFoodListEntryTest.java      # unit tests for toRowValues()
└── repository/
    └── SheetsEntryRepositoryTest.java # unit tests for addFoodToList()
```

**Structure Decision**: Single Android project. Only the insert data-write layer and its tests need to change. The edit UI is not created in this fix — the update method is scaffolded in the repository layer only, ready for a future edit UI.

---

## Phase 0: Research

*See [research.md](./research.md)*

## Phase 1: Design

*See [data-model.md](./data-model.md) and [quickstart.md](./quickstart.md)*

---

## Complexity Tracking

No violations requiring justification.
