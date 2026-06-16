# Data Model: Fix Nutrition Display Bugs

**Feature**: 071-fix-nutrition-display  
**Date**: 2026-06-15

No schema changes. All entities exist; this document clarifies the data contracts violated by each bug.

## Entities

### `food_entries` (SQLite table — unchanged)

| Column | Type | Contract |
|--------|------|----------|
| id | INTEGER PK | Row identifier |
| date | TEXT | ISO date (yyyy-MM-dd) |
| food_name | TEXT | Name of logged food |
| serving_count | REAL | Number of servings |
| meal_category | TEXT | BREAKFAST / LUNCH / DINNER / SNACK |
| calories | REAL | Calories **per serving** at log time (V6 snapshot) |
| fat_calories | REAL | Fat calories per serving at log time |
| protein | REAL | Protein (g) per serving at log time |
| total_fat | REAL | Total fat (g) per serving |
| sat_fat | REAL | Saturated fat (g) per serving |
| carbohydrates | REAL | Carbohydrates (g) per serving |
| net_carbs | REAL | Net carbs (g) per serving |
| fiber | REAL | Fiber (g) per serving — **must NOT be sat_fat** |
| sugar | REAL | Sugar (g) per serving |
| cholesterol | REAL | Cholesterol (mg) per serving |
| sodium | REAL | Sodium (mg) per serving |
| potassium | REAL | Potassium (mg) per serving |

**Invariant**: `food_entries.fiber` must equal the fiber value of the food at log time, never the sat_fat value.

### `SheetEntry` (in-memory model)

Carries **totals** (`caloriesTotal = calories_per_serving × serving_count`), not per-serving values.

| Field | Contract after Bug 1 fix |
|-------|--------------------------|
| caloriesTotal | `SUM(calories * serving_count)` for this entry |
| fiberTotal | `SUM(fiber * serving_count)` for this entry |
| ... | All 12 columns populated from `food_entries` snapshot |

**Bug 1 violation**: `getByDate()` currently returns SheetEntry with all totals = 0.

### `FoodEntry` (in-memory model)

Carries **per-serving** values. Used to write to both SQLite and Sheets.

**Bug 3 violation**: `pushDayToSheets()` constructs `FoodEntry` with 3-param constructor (all nutrition = 0) instead of deriving per-serving values from `SheetEntry.caloriesTotal / servingCount`.

### `DailyTotals` (in-memory aggregate)

| Field | Correct computation |
|-------|---------------------|
| calories | `SUM(entry.caloriesTotal)` across entries for the date/meal |
| fatCalories | `SUM(entry.fatCaloriesTotal)` |
| protein | `SUM(entry.proteinTotal)` |
| fiber | `SUM(entry.fiberTotal)` — **must not be sat fat** |

**Bug 2 violation**: `MealTotalsService.compute()` looks up food by name from food list instead of summing `SheetEntry` totals.

## Data Flow (Correct, Post-Fix)

```
Add food entry
  └─ FoodEntryDao.insert(16-param) → food_entries (all 12 snapshot cols set)

Dashboard load
  └─ FoodEntryDao.getDailyTotals(date) → SUM columns → DailyTotals ✓ (already correct)

Meal page load
  └─ FoodEntryDao.getByDate(date) [FIX: include 12 cols] → List<SheetEntry> with totals
  └─ MealTotalsService.compute [FIX: sum SheetEntry totals] → DailyTotals
  └─ buildNutritionMap [FIX: use SheetEntry totals] → NutritionPreview per entry

Push to Sheets
  └─ FoodEntryDao.getByDate(date) [FIX: 12 cols] → SheetEntry with totals
  └─ pushDayToSheets [FIX: derive per-serving = total/servings] → Sheets with correct nutrition

Pull from Sheets
  └─ SheetsEntryRepository.getEntries → SheetEntry (from Sheets cols B:O)
  └─ SheetsMealSyncAdapter.toFoodEntry: hasSnapshot? → per-serving FoodEntry
  └─ FoodEntryDao.replaceAll → food_entries (all 12 cols set correctly)
```
