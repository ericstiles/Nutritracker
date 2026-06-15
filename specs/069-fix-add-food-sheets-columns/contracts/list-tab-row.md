# Contract: "List" Tab Row — Column Layout (Read/Write)

**Feature**: 069-fix-add-food-sheets-columns
**Date**: 2026-06-15

## Overview

The "List" tab stores one row per food, 17 fixed-position columns (`A:Q`). This contract
fixes the column order shared by both write (`SheetsFoodRepository.addFoodToList`) and read
(`SheetsFoodRepository.refreshFoodList` / `parseRow`) paths, so a food added via the app and
later refreshed from the spreadsheet round-trips without data loss.

## Column Layout (canonical, 17 columns A:Q)

| Column | Field | Write source (`NewFoodListEntry`) | Read target (`Food`, 17-arg ctor) |
|--------|-------|-------------------------------------|-------------------------------------|
| A | Name | `getName()` | `name` |
| B | Category | `getCategory()` | *(not read into `Food` — see Non-Goals)* |
| C | Serving Size | `getServingSize()` | `servingSize` |
| D | Default Serving | `getServingSize()` (duplicated) | `defaultServings` |
| E | Measurement | `getMeasurement()` | `servingUnit` |
| F | Calories | `getCalories()` | `calories` |
| G | Fat Calories | `getTotalFat() * 9` | `fatCalories` |
| H | Protein | `getProtein()` | `protein` |
| I | Total Fat | `getTotalFat()` | `totalFat` |
| J | Saturated Fat | `getSatFat()` | `satFat` |
| K | Net Carbs | `getNetCarbs()` | `carbs` (net carbs) |
| L | Carbohydrates | `getCarbohydrates()` | `carbohydrates` |
| M | Fiber | `getFiber()` | `fiber` |
| N | Sugar | `getSugar()` | `sugar` |
| O | Cholesterol | `getCholesterol()` | `cholesterol` |
| P | Sodium | `getSodium()` | `sodium` |
| Q | Potassium | `getPotassium()` | `potassium` |

## Write Path (`addFoodToList`)

- Row values MUST be produced by `entry.toRowValues()` (already implements this layout —
  no change to `NewFoodListEntry`).
- Append range MUST be `"List!A:Q"` (was `"List!A:J"`).
- All 17 values MUST be present in every appended row; unset numeric fields are `0.0`
  (already guaranteed by `NewFoodListEntry`'s defaults).

## Read Path (`refreshFoodList` / `parseRow`)

- Fetch range MUST be `"List!A2:Q"` (was `"List!A2:J"`).
- `parseRow()` MUST continue to support legacy 9/10-column rows via its existing offset
  logic (unchanged behavior for rows written before this fix).
- `parseRow()` MUST additionally support full 17-column rows (`row.size() >= 16` with
  offset, or `>= 17`), reading columns I–Q into the corresponding `Food` 17-arg constructor
  parameters (`totalFat`, `satFat`, `carbohydrates`, `netCarbs`, `sugar`, `cholesterol`,
  `sodium`, `potassium`). Columns not present in a shorter legacy row default to `0.0` as
  today.

## Non-Goals

- Category (column B) is written but not read back into the `Food` model — `Food` has no
  `category` field. This is unchanged by this fix (see [[../data-model.md#Assumptions]]).
- This contract does not change `sortFoodListByName()` (already uses the 17-column A:Q
  range) or `deleteFoodFromList()`.
- This contract does not change local SQLite storage (`FoodListDao`, `food_list` table) —
  that path is already correct and unaffected.
