# Quickstart: Macro Totals Display

**Feature**: 073-macro-display | **Date**: 2026-06-17

## What This Feature Does

Adds carbohydrate and total fat gram totals to two screens:
1. **Dashboard** — daily totals alongside existing calories/protein/fiber
2. **MealDetail** — per-meal totals in the summary row

## Prerequisites

- Android project builds successfully (`./gradlew assembleDebug`)
- Existing food entries in local SQLite with populated `carbohydrates` and `total_fat` columns

## Key Files

| File | What to change |
|------|---------------|
| `model/DailyTotals.java` | Add `carbs` and `fat` fields, update constructor and `zero()` |
| `db/FoodEntryDao.java` | Add carbs/fat to `getDailyTotals()` and `getWeeklyTotals()` SQL |
| `service/MealTotalsService.java` | Sum `getCarbohydratesTotal()` and `getTotalFatTotal()` from SheetEntry |
| `ui/DashboardActivity.java` | Bind new DailyTotals fields to new TextViews |
| `ui/MealDetailActivity.java` | Bind new DailyTotals fields to new TextViews |
| `res/layout/activity_dashboard.xml` | Add 2 TextViews for carbs and fat |
| `res/layout/activity_meal_detail.xml` | Add 2 TextViews for carbs and fat |

## Change Flow

```
DailyTotals (add fields) → FoodEntryDao (update SQL) → MealTotalsService (sum new fields)
→ Dashboard + MealDetail Activities (bind to UI) → XML layouts (add TextViews)
```

## Verification

1. Run unit tests: `./gradlew testDebugUnitTest`
2. Build APK: `./gradlew assembleDebug`
3. Manual check: open Dashboard with logged entries, verify carbs and fat display correct sums
4. Manual check: open any meal, verify per-meal carbs and fat match entry sums
