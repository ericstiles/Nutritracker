# Data Model: Fix Food Insert — Populate Default Column

**Branch**: `025-fix-food-default-col` | **Date**: 2026-04-14

## Food List Sheet Column Layout (17 columns, post-fix)

| Col | Index | Field | Source in `toRowValues()` | Notes |
|-----|-------|-------|--------------------------|-------|
| A | 0 | Name | `name` | No change |
| B | 1 | Category | `category` | No change |
| C | 2 | Serving Size | `servingSize` | No change |
| **D** | **3** | **Default** | **`servingSize`** (new) | Mirror of Serving |
| E | 4 | Measurement | `measurement` | Shifted from D |
| F | 5 | Calories | `calories` | Shifted from E |
| G | 6 | Fat Calories | `getFatCalories()` | Shifted from F |
| H | 7 | Protein | `protein` | Shifted from G |
| I | 8 | Total Fat | `totalFat` | Shifted from H |
| J | 9 | Sat Fat | `satFat` | Shifted from I |
| K | 10 | Net Carbs | `netCarbs` | Shifted from J |
| L | 11 | Carbohydrates | `carbohydrates` | Shifted from K |
| M | 12 | Fiber | `fiber` | Shifted from L |
| N | 13 | Sugar | `sugar` | Shifted from M |
| O | 14 | Cholesterol | `cholesterol` | Shifted from N |
| P | 15 | Sodium | `sodium` | Shifted from O |
| Q | 16 | Potassium | `potassium` | Shifted from P |

## NewFoodListEntry (unchanged fields, updated toRowValues)

No new fields on the model. `toRowValues()` inserts the existing `servingSize` at index 3, shifting all subsequent values right by one.

## Food (read model — no change)

`SheetsFoodRepository.parseRow()` already reads `defaultServings` at `row.get(2 + offset)`. No changes to the read path.

## Sheets API Range

| Operation | Before | After |
|-----------|--------|-------|
| `addFoodToList()` append range | `"List!A:P"` | `"List!A:Q"` |

## updateFoodInList (new scaffolded method)

A new method `updateFoodInList(int sheetRowNumber, NewFoodListEntry entry)` will be added to `SheetsEntryRepository`. It uses the same 17-column `toRowValues()` to write a full row update via `values().update()` to range `"List!A{row}:Q{row}"`. No UI calls this method yet — it is scaffolded for a future edit feature.
