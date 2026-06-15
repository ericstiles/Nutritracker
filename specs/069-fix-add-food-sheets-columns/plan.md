# Implementation Plan: Fix Add Food to List Sheets Column Mapping

**Branch**: `069-fix-add-food-sheets-columns` | **Date**: 2026-06-15 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/069-fix-add-food-sheets-columns/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/plan-template.md` for the execution workflow.

## Summary

`SheetsFoodRepository.addFoodToList()` writes a hand-built 9-value row in a column
order that matches neither the canonical 17-column "List" tab layout (A=Name … Q=Potassium,
already used by `NewFoodListEntry.toRowValues()` and `sortFoodListByName`'s 17-column sort
range) nor its own read-side `parseRow()`. Category, Total Fat, Sat Fat, Net Carbs, Sugar,
Cholesterol, Sodium, and Potassium are silently dropped, and the 9 values that are written
land under the wrong headers. The fix replaces the hand-built row with
`entry.toRowValues()` (already correct, 17 columns, A:Q), updates the append range from
`List!A:J` to `List!A:Q`, and extends `parseRow()`/`refreshFoodList()` (currently
`List!A2:J`, 10 columns) to read the full 17-column row into the existing 17-arg `Food`
constructor — so the write and read sides of the "List" tab share one consistent column
contract. Local SQLite storage (`FoodListDao`, used for meal-logging totals) is unaffected;
this fix is scoped entirely to the Google Sheets "List" tab sync path in
`SheetsFoodRepository`.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: `google-api-services-sheets:v4-rev20240319-2.0.0` (existing — no new dependencies)
**Storage**: Google Sheets (remote — "List" tab, columns A:Q); no change to local SQLite (`food_list` table / `FoodListDao`)
**Testing**: JUnit 4.13.2, Mockito 5.8.0 (existing `SheetsFoodRepositoryTest`, Mockito-based Sheets API mocks)
**Target Platform**: Android (existing app)
**Project Type**: Mobile app (single Android module) — repository-layer bug fix
**Performance Goals**: N/A — single-row append/read, no change to call frequency
**Constraints**: No UI/UX change (FR-007); must not alter `AddFoodToListActivity` or `NewFoodListEntry` validation/interaction; local SQLite remains source of truth and is untouched
**Scale/Scope**: Single class (`SheetsFoodRepository`) — `addFoodToList()` and `parseRow()`/`refreshFoodList()`, plus their existing unit tests

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **BDD**: Spec defines Given/When/Then acceptance scenarios for both user stories (full
  data entry, and entry with optional fields left blank). PASS.
- **SOLID**: Fix stays within `SheetsFoodRepository` (single responsibility: Sheets "List"
  tab I/O). No new abstractions needed — `NewFoodListEntry.toRowValues()` and the existing
  17-arg `Food` constructor already provide the right interfaces; this fix wires existing
  code together correctly rather than introducing new types. PASS.
- **TDD**: Existing `SheetsFoodRepositoryTest` has no test for `addFoodToList()`'s row
  contents/range, and its `parseRow`/`parseRows` tests only cover 9/10-column rows. New
  failing tests will be written first for: (1) `addFoodToList()` row values/order/range,
  (2) `parseRow()` on a full 17-column row populating all `Food` fields. PASS (plan
  includes RED→GREEN tasks).

No violations — Complexity Tracking section not needed.

## Project Structure

### Documentation (this feature)

```text
specs/069-fix-add-food-sheets-columns/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/           # Phase 1 output (/speckit.plan command)
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── repository/
│   └── SheetsFoodRepository.java   # addFoodToList() + parseRow()/refreshFoodList() — fix here
└── model/
    ├── NewFoodListEntry.java       # toRowValues() — already correct 17-column layout (no change)
    └── Food.java                   # 17-arg constructor — already supports all columns (no change)

app/src/test/java/com/nutritrack/app/repository/
└── SheetsFoodRepositoryTest.java   # new tests for addFoodToList() row + parseRow() 17-column case
```

**Structure Decision**: Single Android module (existing `app/` structure, unchanged). This
is a targeted fix confined to `SheetsFoodRepository.java` (production) and
`SheetsFoodRepositoryTest.java` (tests) — no new files, packages, or layers.

## Complexity Tracking

*No violations — section not applicable.*
