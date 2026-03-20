# Data Model: Meal Detail Nutrition Fix (010)

## No New Entities

This bug fix introduces no new persistent entities and no schema changes. All data flows through existing models unchanged.

## Existing Entities Referenced

### SheetEntry

Represents a single food entry logged under a meal on a given date.

| Field | Type | Description |
|-------|------|-------------|
| `foodName` | String | Name of the food as stored in the daily sheet (column B). Used as the lookup key against the food list. |
| `servingCount` | double | Number of servings logged. Used to scale per-serving nutrition values. |
| `mealCategory` | MealCategory | Which meal this entry belongs to (BREAKFAST, SNACK_1, LUNCH, etc.). |
| `rowIndex` | int | Zero-indexed row position in the sheet. Used for edit/delete operations. |

**Bug relationship**: `foodName` must match `Food.name` exactly for nutrition lookup to succeed. The fix ensures the food list is always freshly loaded so names remain in sync.

---

### Food

Represents a food item from the master food list with per-serving nutrition values.

| Field | Type | Description |
|-------|------|-------------|
| `name` | String | Canonical food name from the List tab. Used as the lookup key. |
| `servingSize` | double | Size of one serving (e.g., 1.0). |
| `servingUnit` | String | Unit of one serving (e.g., "cup"). |
| `calories` | double | Calories per serving. |
| `fatCalories` | double | Fat calories per serving. |
| `protein` | double | Protein (grams) per serving. |
| `fiber` | double | Fiber (grams) per serving. |
| `carbs` | double | Carbohydrates (grams) per serving. |

**Bug relationship**: The food list was previously loaded from a potentially stale SharedPreferences cache. The fix ensures it is always loaded fresh from Google Sheets via `SheetsFoodRepository.refreshFoodList()`.

---

### DailyTotals (reused as Meal Totals)

Aggregated nutrition for a set of entries. Used for both day-level and meal-level totals.

| Field | Type | Description |
|-------|------|-------------|
| `calories` | double | Total calories. |
| `fatCalories` | double | Total fat calories. |
| `protein` | double | Total protein (grams). |
| `fiber` | double | Total fiber (grams). |

Static factory: `DailyTotals.zero()` — returns a DailyTotals with all fields set to 0.0.

---

### NutritionPreview

Per-entry nutrition calculated from `Food` + serving count.

| Field | Type | Description |
|-------|------|-------------|
| `calories` | double | Entry-level calories (food.calories × servings). |
| `fatCalories` | double | Entry-level fat calories. |
| `protein` | double | Entry-level protein (grams). |
| `fiber` | double | Entry-level fiber (grams). |

Used by `MealDetailEntryAdapter` to populate the per-entry nutrition line (`Cal: X | Protein: Xg | Fiber: Xg`).

---

## Data Flow Summary

```
Google Sheets (List tab)
        ↓  SheetsFoodRepository.refreshFoodList()  [ALWAYS on page open — the fix]
    FoodListCache (SharedPreferences)
        ↓  SheetsFoodRepository.getFoodList()
    List<Food>
        ↓  MealTotalsService.compute()  +  buildNutritionMap()
    DailyTotals (summary card)  +  Map<String, NutritionPreview> (per-entry)
        ↓  bindTotals()  +  adapter.setNutritionMap()
    UI: nutrition card  +  entry list rows
```
