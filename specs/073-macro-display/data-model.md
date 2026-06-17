# Data Model: Macro Totals Display

**Feature**: 073-macro-display | **Date**: 2026-06-17

## Entities

### DailyTotals (modified)

Immutable value object representing aggregated nutrition for a date or meal.

| Field | Type | Source | Notes |
|-------|------|--------|-------|
| calories | double | existing | No change |
| fatCalories | double | existing | No change |
| protein | double | existing | No change |
| fiber | double | existing | No change |
| **carbs** | **double** | **new** | Sum of `serving_count * carbohydrates` from food_entries |
| **fat** | **double** | **new** | Sum of `serving_count * total_fat` from food_entries |

**Constructor**: `DailyTotals(double calories, double fatCalories, double protein, double fiber, double carbs, double fat)`

**Zero factory**: `DailyTotals.zero()` returns all fields as 0.

### food_entries (no change)

Existing columns used — no migration needed:
- `carbohydrates REAL` — per-serving carbs (snapshot from food_list at entry time)
- `total_fat REAL` — per-serving total fat (snapshot from food_list at entry time)
- `serving_count REAL` — multiplier applied in SQL aggregation

### SheetEntry (no change)

Already exposes serving-multiplied values:
- `getCarbohydratesTotal()` — `carbs * servingCount`
- `getTotalFatTotal()` — `totalFat * servingCount`

## SQL Changes

### getDailyTotals(date)

Add two columns to SELECT:
```sql
COALESCE(SUM(serving_count * carbohydrates), 0) AS carbs,
COALESCE(SUM(serving_count * total_fat), 0) AS fat
```

### getWeeklyTotals(endDate)

Same addition to SELECT with GROUP BY date.

## Relationships

```
food_entries (SQLite)
    ↓ getDailyTotals() / getWeeklyTotals()
DailyTotals (value object) ← new: carbs, fat
    ↓ displayed by
DashboardActivity / MealDetailActivity

food_entries (SQLite)
    ↓ getByDate() / getByDateAndMeal()
SheetEntry (already has carbs, fat)
    ↓ MealTotalsService.compute()
DailyTotals (value object) ← new: carbs, fat
    ↓ displayed by
MealDetailActivity
```
