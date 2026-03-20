# Quickstart: Meal Detail Nutrition Fix (010)

## What Was Fixed

Two bugs on the Meal Detail page (`MealDetailActivity`):

1. **Nutrition summary card showed all zeros** — calories, fat calories, protein, and fiber always displayed as 0 even when entries were logged.
2. **Per-entry nutrition line was invisible** — each entry row showed only the food name and serving count, never the `Cal: X | Protein: Xg | Fiber: Xg` secondary line.

**Root cause**: `loadEntriesAndTotals()` only called `refreshFoodList()` when the local food cache was empty. A populated-but-stale cache was never refreshed, so food name lookups returned null → totals stayed zero → nutrition map was empty → per-entry lines were hidden.

## The Fix

**One change** in `MealDetailActivity.loadEntriesAndTotals()`:

```java
// BEFORE (bug): only refreshes when cache is empty
List<Food> foods = foodRepo.getFoodList();
if (foods.isEmpty()) {
    foodRepo.refreshFoodList();
    foods = foodRepo.getFoodList();
}

// AFTER (fix): always refreshes, matching MainActivity behavior
foodRepo.refreshFoodList();
List<Food> foods = foodRepo.getFoodList();
```

No other files changed.

## Affected File

| File | Change |
|------|--------|
| `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java` | `loadEntriesAndTotals()`: always calls `refreshFoodList()` before `getFoodList()` |

## Running the Tests

```bash
# Unit tests (no device needed)
./gradlew :app:test

# Instrumented UI tests (requires connected device or emulator)
./gradlew :app:connectedAndroidTest
```

## Manual Verification Checklist

1. Open the app and sign in
2. Log at least one food entry under Breakfast for today (if not already logged)
3. Tap the Breakfast chip on the dashboard → Meal Detail opens
4. **Verify**: Nutrition summary card shows **non-zero** values for calories, fat calories, protein, and fiber
5. **Verify**: Each entry row shows a secondary line: `Cal: X | Protein: Xg | Fiber: Xg`
6. Confirm the totals in the summary card match the sum of the individual entry values
7. Navigate back to dashboard and tap a different meal chip (e.g., Lunch) with entries
8. **Verify**: Same correct behavior — non-zero summary and per-entry nutrition lines

## Why This Works

`SheetsFoodRepository.refreshFoodList()` fetches the current food list from Google Sheets and saves it to the local cache. Calling it unconditionally ensures the `Food` objects used for lookup always have names that match the `SheetEntry.foodName` values loaded from the daily sheet. `MealTotalsService.compute()` and `buildNutritionMap()` can then find every entry's food and compute correct values.

This matches the behavior of `MainActivity.loadFoodList()`, which always calls `refreshFoodList()` when the food search screen opens.
