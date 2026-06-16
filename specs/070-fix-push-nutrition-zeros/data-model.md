# Data Model: Fix Push Button Writing Zero Nutrition Values to Sheets

**Feature**: 070-fix-push-nutrition-zeros | **Date**: 2026-06-15

No schema changes. This feature only changes how existing data is *read* (`FoodEntryDao`) and
*mapped to Sheets rows* (`SheetsEntryRepository`). The entities below already exist; this
document records the field mapping the fix must implement.

## `food_entries` (SQLite — existing, unchanged)

Columns relevant to this fix (all already present, added by V6 migration / feature 068):

| Column | Type | Meaning |
|---|---|---|
| `food_name` | TEXT | Logged food's name |
| `serving_count` | REAL | Servings logged for this entry |
| `meal_category` | TEXT | `MealCategory` enum name |
| `calories` | REAL | Per-serving calories at log time |
| `fat_calories` | REAL | Per-serving fat calories at log time |
| `protein` | REAL | Per-serving protein (g) at log time |
| `total_fat` | REAL | Per-serving total fat (g) at log time |
| `sat_fat` | REAL | Per-serving saturated fat (g) at log time |
| `carbohydrates` | REAL | Per-serving carbohydrates (g) at log time |
| `net_carbs` | REAL | Per-serving net carbs (g) at log time |
| `fiber` | REAL | Per-serving fiber (g) at log time |
| `sugar` | REAL | Per-serving sugar (g) at log time |
| `cholesterol` | REAL | Per-serving cholesterol (mg) at log time |
| `sodium` | REAL | Per-serving sodium (mg) at log time |
| `potassium` | REAL | Per-serving potassium (mg) at log time |

## `SheetEntry` (model — existing, unchanged shape, now fully populated)

`getByDate()` must populate every field via the existing 15-arg constructor:

| `SheetEntry` field | Source | Formula |
|---|---|---|
| `foodName` | `food_entries.food_name` | direct |
| `servingCount` | `food_entries.serving_count` | direct |
| `mealCategory` | `food_entries.meal_category` | `MealCategory.valueOf(...)` |
| `rowIndex` | `food_entries.id` | direct |
| `caloriesTotal` | `food_entries.calories` | `calories * serving_count` |
| `fatCaloriesTotal` | `food_entries.fat_calories` | `fat_calories * serving_count` |
| `proteinTotal` | `food_entries.protein` | `protein * serving_count` |
| `totalFatTotal` | `food_entries.total_fat` | `total_fat * serving_count` |
| `satFatTotal` | `food_entries.sat_fat` | `sat_fat * serving_count` |
| `carbohydratesTotal` | `food_entries.carbohydrates` | `carbohydrates * serving_count` |
| `netCarbsTotal` | `food_entries.net_carbs` | `net_carbs * serving_count` |
| `fiberTotal` | `food_entries.fiber` | `fiber * serving_count` |
| `sugarTotal` | `food_entries.sugar` | `sugar * serving_count` |
| `cholesterolTotal` | `food_entries.cholesterol` | `cholesterol * serving_count` |
| `sodiumTotal` | `food_entries.sodium` | `sodium * serving_count` |
| `potassiumTotal` | `food_entries.potassium` | `potassium * serving_count` |

## Daily Sheet Tab row (B:O — existing layout, unchanged column order)

`buildEntryRowValues(SheetEntry entry)` (new overload) produces the same 14-element shape as
`buildEntryRowValues(FoodEntry entry)`, sourced from `SheetEntry`'s totals directly (no further
multiplication — `SheetEntry` already stores totals):

| Column | Value |
|---|---|
| B | `entry.getFoodName()` |
| C | `entry.getServingCount()` |
| D | `entry.getCaloriesTotal()` |
| E | `entry.getFatCaloriesTotal()` |
| F | `entry.getProteinTotal()` |
| G | `entry.getTotalFatTotal()` |
| H | `entry.getSatFatTotal()` |
| I | `entry.getCarbohydratesTotal()` |
| J | `entry.getNetCarbsTotal()` |
| K | `entry.getFiberTotal()` |
| L | `entry.getSugarTotal()` |
| M | `entry.getCholesterolTotal()` |
| N | `entry.getSodiumTotal()` |
| O | `entry.getPotassiumTotal()` |
