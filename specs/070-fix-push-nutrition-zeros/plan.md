# Implementation Plan: Fix Push Button Writing Zero Nutrition Values to Sheets

**Branch**: `070-fix-push-nutrition-zeros` | **Date**: 2026-06-15 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/070-fix-push-nutrition-zeros/spec.md`

## Summary

`FoodEntryDao.getByDate()` currently selects only `id, food_name, serving_count, meal_category`
from `food_entries` and builds `SheetEntry` via its 4-arg constructor, which hardcodes all 12
nutrition `*Total` fields to 0. `SheetsEntryRepository.pushDayToSheets()` then constructs a
`FoodEntry` via its 3-arg constructor (also all-zero nutrition), so `buildEntryRowValues()`
multiplies zeros by serving count and writes 0 for every nutrition column (D:O) in the daily
Sheets tab.

Fix: `FoodEntryDao.getByDate()` will additionally select the 12 per-serving nutrition snapshot
columns (added by the V6 migration, feature 068) and construct `SheetEntry` via its existing
15-arg constructor, computing each `*Total` field as `perServingValue * servingCount`.
`SheetsEntryRepository.pushDayToSheets()`/`insertEntry()` will be changed to write the 12
nutrition values directly from `SheetEntry`'s existing `*Total` getters (via a new
`buildEntryRowValues(SheetEntry)` overload, or equivalent), instead of reconstructing a
zero-nutrition `FoodEntry`. No schema changes, no new dependencies, no UI changes.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK built-in SQLite (`SQLiteOpenHelper`/`SQLiteDatabase` — existing `FoodEntryDao`), Google Sheets API v4 (existing `SheetsEntryRepository`) — no new dependencies
**Storage**: SQLite `food_entries` table (12 nutrition snapshot columns already present via V6 migration, feature 068); Google Sheets remote (per-date daily tab, columns A:O)
**Testing**: JUnit 4.13.2, Mockito 5.8.0 (existing)
**Target Platform**: Android (existing app)
**Project Type**: Mobile app (single Android module)
**Performance Goals**: N/A — no measurable performance change; same number of DB reads and Sheets API calls as today
**Constraints**: No UI/UX change; no schema migration; must preserve existing 4-arg `SheetEntry` constructor and 3-arg `FoodEntry` constructor behavior (used elsewhere) — only `getByDate()` and `pushDayToSheets()`/`insertEntry()` call sites change
**Scale/Scope**: Two production files (`FoodEntryDao.java`, `SheetsEntryRepository.java`) and their existing test files (`FoodEntryDaoTest.java`, `SheetsEntryRepositoryTest.java`); possibly `SqliteEntryRepositoryTest.java` for an end-to-end regression test

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **BDD**: Spec (070) defines Given/When/Then acceptance scenarios for the Push button writing
  real nutrition totals — PASS.
- **SOLID**: Fix stays within existing layers — `FoodEntryDao` (data access) reads more columns
  and maps to the existing `SheetEntry` model; `SheetsEntryRepository` (Sheets integration) writes
  from `SheetEntry` instead of reconstructing `FoodEntry`. No new cross-layer coupling introduced;
  `SheetEntry` already has all needed getters — PASS.
- **TDD**: Plan requires failing tests first in `FoodEntryDaoTest` (asserts non-zero `*Total`
  fields from `getByDate()`) and `SheetsEntryRepositoryTest` (asserts `pushDayToSheets`/row-builder
  writes real totals from a `SheetEntry` with non-zero totals), per user's explicit TDD
  instruction — PASS.

No violations. Proceeding to Phase 0.

## Project Structure

### Documentation (this feature)

```text
specs/070-fix-push-nutrition-zeros/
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
├── db/
│   └── FoodEntryDao.java                 # getByDate(): select 12 nutrition columns, build SheetEntry via 15-arg ctor
├── model/
│   ├── SheetEntry.java                   # unchanged — 15-arg ctor and *Total getters already exist
│   └── FoodEntry.java                    # unchanged — no longer used by pushDayToSheets for nutrition
└── repository/
    └── SheetsEntryRepository.java        # pushDayToSheets()/insertEntry()/buildEntryRowValues(): write totals from SheetEntry

app/src/test/java/com/nutritrack/app/
├── db/
│   └── FoodEntryDaoTest.java             # RED: getByDate() returns non-zero *Total fields
└── repository/
    └── SheetsEntryRepositoryTest.java    # RED: pushDayToSheets()/row-builder writes SheetEntry's real totals
```

**Structure Decision**: Single Android module (existing). Changes confined to the existing
`db` and `repository` packages, touching one production class in each plus their existing test
classes — no new packages or files needed.

## Complexity Tracking

*No constitution violations — table not needed.*
