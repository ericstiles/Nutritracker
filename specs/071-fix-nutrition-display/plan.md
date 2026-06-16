# Implementation Plan: Fix Nutrition Display Bugs on Dashboard and Meal Pages

**Branch**: `071-fix-nutrition-display` | **Date**: 2026-06-15 | **Spec**: [spec.md](./spec.md)  
**Input**: Feature specification from `/specs/071-fix-nutrition-display/spec.md`

## Summary

Four bugs prevent nutrition values from showing correctly on the dashboard and meal pages.
The root causes are: (1) `FoodEntryDao.getByDate()` omits all 12 nutrition snapshot columns
from its SQL query so every `SheetEntry` it returns carries all-zero totals; (2) `MealTotalsService`
compounds that by falling back to a food-list name lookup instead of reading the entry snapshot;
(3) `pushDayToSheets()` re-creates a zero-nutrition `FoodEntry` from the `SheetEntry`, silently
discarding the snapshot; (4) a field mapping error somewhere in the add-food or backfill path
stores the sat-fat value in the `fiber` column.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)  
**Primary Dependencies**: Android SDK (SQLiteOpenHelper, SQLiteDatabase), Google Sheets API v4 (existing)  
**Storage**: SQLite via `FoodEntryDao` (food_entries table, V6 snapshot columns); Google Sheets (per-date daily tabs)  
**Testing**: JUnit + Robolectric (unit/integration), Mockito (mocks)  
**Target Platform**: Android  
**Project Type**: Mobile app  
**Performance Goals**: No new performance requirements — changes are query-only  
**Constraints**: No schema changes (V6 columns already exist); must not break existing tests  
**Scale/Scope**: Existing food_entries table; 4 focused code changes

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| BDD scenarios defined | PASS | spec.md has Given/When/Then for all 4 user stories |
| No implementation details in spec | PASS | Spec is technology-agnostic |
| SOLID — Single Responsibility | PASS | Each class retains a single reason to change; MealTotalsService change narrows its concern |
| TDD — failing test before code | **REQUIRED** | Tests must be written first (RED → GREEN → REFACTOR) |
| Test coverage ≥ 80% | Monitor | Existing coverage; new tests must cover all 4 bug fix paths |
| No schema changes without migration increment | N/A | No schema changes in this feature |

## Project Structure

### Documentation (this feature)

```text
specs/071-fix-nutrition-display/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (affected files)

```text
app/src/main/java/com/nutritrack/app/
├── db/
│   └── FoodEntryDao.java               # Bug 1: getByDate() omits nutrition columns
├── service/
│   └── MealTotalsService.java          # Bug 2: uses food-list lookup instead of snapshot
├── ui/
│   └── MealDetailActivity.java         # Bug 2b: buildNutritionMap() uses food-list lookup
└── repository/
    └── SheetsEntryRepository.java      # Bug 3: pushDayToSheets() creates 0-nutrition FoodEntry

app/src/test/java/com/nutritrack/app/
├── db/
│   └── FoodEntryDaoTest.java           # Add tests for nutrition snapshot in getByDate()
├── service/
│   └── MealTotalsServiceTest.java      # New: tests for snapshot-based totals
└── repository/
    └── SheetsEntryRepositoryTest.java  # Add test for pushDayToSheets nutrition passthrough
```

## Bug Inventory

### Bug 1 — `FoodEntryDao.getByDate()` omits nutrition columns

**Location**: `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java` line 66  
**Code**: `SELECT id, food_name, serving_count, meal_category FROM food_entries WHERE date = ?`  
**Symptom**: All `SheetEntry` objects returned have `caloriesTotal=0, fiberTotal=0, …` for every field  
**Fix**: Expand SELECT to include all 12 snapshot columns; construct SheetEntry with 16-param constructor

### Bug 2 — `MealTotalsService.compute()` ignores entry snapshot

**Location**: `app/src/main/java/com/nutritrack/app/service/MealTotalsService.java` line 12  
**Code**: Returns `DailyTotals.zero()` when `foods` is empty; loops to find food by name even when snapshot is on the entry  
**Symptom**: Meal page shows zero nutrition even when entries exist; blank if food list is empty or name mismatch  
**Fix**: Sum `entry.getCaloriesTotal()` etc. directly from `SheetEntry` totals (no food-list lookup needed)

### Bug 2b — `MealDetailActivity.buildNutritionMap()` uses food-list lookup

**Location**: `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java` line 200  
**Code**: Looks up `food` by name from `foods` list; if name not found, no preview  
**Fix**: Build `NutritionPreview` from `SheetEntry` totals (after Bug 1 fix delivers those values)

### Bug 3 — `pushDayToSheets()` discards nutrition snapshot

**Location**: `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java` line 889  
**Code**: `insertEntry(new FoodEntry(entry.getFoodName(), entry.getServingCount(), entry.getMealCategory()), date)`  
**Symptom**: Entries pushed to Sheets have all nutrition columns = 0; subsequent pull populates food_entries with zeros  
**Fix**: Construct `FoodEntry` with per-serving nutrition values derived from `SheetEntry` totals ÷ servings

### Bug 4 — fiber column stores sat-fat value

**Suspected location**: V6 backfill in `V6FoodEntryNutritionSnapshot.java`, or food-list data, or field ordering mismatch in the add-food flow  
**Symptom**: Dashboard fiber = 11 (which is the sat-fat value); actual fiber = 22  
**Investigation**: Write a test that inserts a food with known sat_fat ≠ fiber; verify `food_entries.fiber` stores fiber, not sat_fat  
**Fix**: Determined by failing test; likely a column-order mismatch in one of the insert paths

## Complexity Tracking

No constitution violations. All changes are confined to existing classes with no new abstractions.
