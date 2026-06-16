# Research: Fix Push Button Writing Zero Nutrition Values to Sheets

**Feature**: 070-fix-push-nutrition-zeros | **Date**: 2026-06-15

## Decision 1: How `FoodEntryDao.getByDate()` populates `SheetEntry` nutrition totals

**Decision**: Extend the existing `SELECT` in `getByDate()` to also read the 12 per-serving
nutrition snapshot columns (`calories, fat_calories, protein, total_fat, sat_fat,
carbohydrates, net_carbs, fiber, sugar, cholesterol, sodium, potassium`) from `food_entries`,
and construct `SheetEntry` via its existing 15-arg constructor, passing
`perServingValue * servingCount` for each of the 12 `*Total` fields.

**Rationale**: `food_entries` already has these 12 columns (added by the V6 migration, feature
068) as `REAL NOT NULL DEFAULT 0`, populated at log time as a per-serving nutrition snapshot.
`SheetEntry`'s 15-arg constructor and `*Total` getters already exist and are exactly the shape
`pushDayToSheets`/Sheets writes need (totals, not per-serving). Multiplying at read time in the
DAO keeps the "total" semantics self-contained in `SheetEntry` and matches how `FoodEntry`'s
per-serving fields are scaled elsewhere (e.g. `buildEntryRowValues(FoodEntry)`).

**Alternatives considered**:
- *Return per-serving values in `SheetEntry` and multiply later in `SheetsEntryRepository`*:
  Rejected — `SheetEntry`'s fields are explicitly named `*Total` and its constructor already
  expects totals; multiplying in the DAO is a one-line change per field and avoids adding new
  per-serving fields to `SheetEntry` or new constructor variants.
- *Add a new `SheetEntry` constructor/fields for per-serving values*: Rejected — unnecessary
  surface-area increase; the existing 15-arg constructor already covers the needed shape.

## Decision 2: How `pushDayToSheets()`/`insertEntry()` write `SheetEntry` totals to Sheets

**Decision**: Add a new package-private static overload `buildEntryRowValues(SheetEntry entry)`
that returns the same 14-element `B:O` row shape as the existing
`buildEntryRowValues(FoodEntry entry)` — food name, serving count, then the 12 `*Total` values
read directly via `SheetEntry`'s getters (no multiplication — they are already totals). Extract
the row-writing logic currently inside `insertEntry(FoodEntry, String)` (the "find insert row,
insert blank row if needed, write B:O") into a small private helper that takes
`(List<Object> rowValues, MealCategory mealCategory, String tabName)`. `insertEntry(FoodEntry,
String)` (the public `EntryRepository` method) calls the helper with
`buildEntryRowValues(entry)`; `pushDayToSheets()` calls the helper directly with
`buildEntryRowValues(sheetEntry)` for each `SheetEntry`, removing the
`new FoodEntry(entry.getFoodName(), entry.getServingCount(), entry.getMealCategory())`
zero-nutrition reconstruction entirely.

**Rationale**: Keeps the public `EntryRepository.insertEntry(FoodEntry, String)` contract and
its existing tests unchanged (no breaking change to `SqliteEntryRepository` or other callers).
The new `SheetEntry` overload of `buildEntryRowValues` is a pure, easily-unit-tested function
(already the pattern used for the `FoodEntry` overload). The extracted private helper avoids
duplicating the "find meal section row / insert blank row / write B:O" logic between the two
call paths.

**Alternatives considered**:
- *Give `FoodEntry` a constructor that accepts totals directly and pass `actualServings=1`*:
  Rejected — semantically confusing (`FoodEntry.actualServings` would no longer mean "servings
  logged"), and `buildEntryRowValues(FoodEntry)` would still multiply by 1, working but fragile
  if that method's contract changes later.
- *Change `insertEntry`'s parameter type to `SheetEntry` everywhere*: Rejected — breaking change
  to the `EntryRepository` interface and `SqliteEntryRepository`'s implementation/tests, far
  larger blast radius than needed for this bug fix.

## Decision 3: Test strategy (TDD)

**Decision**: Add/extend tests in two existing files:
1. `FoodEntryDaoTest.java` — new test `getByDate_returnsNonZeroNutritionTotals` (RED): insert a
   `food_entries` row with non-zero nutrition columns and `serving_count = 2`, call
   `getByDate()`, assert each `SheetEntry.*Total` getter equals `perServingValue * 2`.
2. `SheetsEntryRepositoryTest.java` — new tests (RED):
   - `buildEntryRowValues_sheetEntry_returnsTotalsDirectly`: build a `SheetEntry` with distinct
     non-zero `*Total` values via the 15-arg constructor, call the new
     `buildEntryRowValues(SheetEntry)` overload, assert the 14-element result matches
     `[foodName, servingCount, the 12 *Total values in column order]`.
   - `pushDayToSheets_writesNonZeroNutritionTotalsFromSheetEntry`: stub a `SheetEntry` with
     non-zero totals, call `pushDayToSheets`, capture the `ValueRange` written to `B{row}:O{row}`,
     assert it matches the `SheetEntry`'s totals (not zero).

**Rationale**: Both files already have the mocking/test infrastructure (`SQLiteDatabase.create(null)`
for `FoodEntryDaoTest`, mocked `Sheets` service for `SheetsEntryRepositoryTest`) — no new test
infrastructure needed. These tests directly cover the two root causes identified in the bug
report and will fail (RED) against current code, then pass (GREEN) after the fix.

**Alternatives considered**: Adding an end-to-end test through `SqliteEntryRepository.getEntries()`
→ `pushDayToSheets` — considered but deferred as optional polish; the two unit-level tests above
already cover both root causes independently per the constitution's "unit tests cover business
logic in isolation" guidance.
