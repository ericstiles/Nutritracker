# Research: Fix Nutrition Display Bugs

**Feature**: 071-fix-nutrition-display  
**Date**: 2026-06-15  
**Status**: Complete — no NEEDS CLARIFICATION items remain

## Key Findings

### Finding 1 — `FoodEntryDao.getByDate()` does not read snapshot columns

**Decision**: Expand the SELECT to include all 12 nutrition snapshot columns and construct `SheetEntry` with the 16-param constructor.  
**Rationale**: The query only fetches `id, food_name, serving_count, meal_category`. The 12 snapshot columns (`calories`, `fat_calories`, `protein`, `total_fat`, `sat_fat`, `carbohydrates`, `net_carbs`, `fiber`, `sugar`, `cholesterol`, `sodium`, `potassium`) were added by V6 migration but never included in this read path.  
**Alternatives considered**: A separate per-entry nutrition query — rejected; one expanded query is simpler and cheaper.

### Finding 2 — `MealTotalsService.compute()` is a food-list lookup, not a snapshot read

**Decision**: Replace the food-list name lookup with a direct sum of `SheetEntry.getCaloriesTotal()` etc.  
**Rationale**: `SheetEntry` already carries pre-summed totals (`caloriesTotal = calories_per_serving × serving_count`). After Bug 1 is fixed, these values are populated from SQLite. Reading them directly is O(n) and requires no external lookups.  
**Alternatives considered**: Keep food-list lookup as a fallback — rejected; entries with zero-snapshot still sum correctly (zero contribution), and the food-list lookup is the source of the empty-state bug.

### Finding 3 — `pushDayToSheets()` constructs a zeroed `FoodEntry`

**Decision**: Derive per-serving values from `SheetEntry` totals before calling `insertEntry`.  
**Rationale**: `entry.getCaloriesTotal() / entry.getServingCount()` yields the original per-serving value. Guard for `servingCount == 0` to avoid division by zero.  
**Alternatives considered**: Change `insertEntry` to accept a `SheetEntry` — rejected; `insertEntry` is used by other callers and the fix is local to `pushDayToSheets`.

### Finding 4 — fiber = sat-fat value on dashboard

**Decision**: Write a failing test first to pinpoint the exact insert path that stores sat_fat in the fiber column; then fix that path.  
**Rationale**: The symptom (dashboard fiber = 11, which is the sat-fat; actual fiber = 22) points to a field-ordering bug at the point of insert — either in the V6 migration backfill (`V6FoodEntryNutritionSnapshot`), in the Sheets fallback path in `SheetsMealSyncAdapter.toFoodEntry()`, or in the direct add-food flow. A targeted failing test (insert a food with distinct sat_fat and fiber values; assert `food_entries.fiber` stores fiber not sat_fat) will catch the exact path.

### Clarification Answers (from `/speckit.clarify`)

- **Meal page nutrition source**: Entry snapshot (not food-list lookup) — same approach as dashboard.
- **Root cause of calories=0 / fat_calories=712**: Code bug in pull-from-Sheets path — when Sheets entries carry zeros (written by a buggy push), the food-list fallback fails to populate calories correctly while fat_calories (stored as totalFat × 9) is non-zero.
