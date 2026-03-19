# Quickstart: Meal Detail View (009)

## What Was Built

A new `MealDetailActivity` that opens when the user taps any of the six meal chips
(Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3) on the Today's Nutrition dashboard.

The page shows:
- A nutrition summary card with meal-level totals (calories, fat calories, protein with %
  of goal, fiber with % of goal)
- A scrollable list of food entries for that meal and date only
- Swipe-to-delete and edit-entry interactions (same as Edit Entries page)
- An empty state message when the meal has no entries

## New Files

| File | Purpose |
|------|---------|
| `app/src/.../ui/MealDetailActivity.java` | New activity: filtered list + meal totals |
| `app/src/main/res/layout/activity_meal_detail.xml` | Layout: totals card + RecyclerView |
| `app/src/.../service/MealTotalsService.java` | Aggregates `DailyTotals` from filtered `SheetEntry` list + food cache |
| `app/src/test/.../service/MealTotalsServiceTest.java` | Unit tests for `MealTotalsService` |
| `app/src/androidTest/.../ui/MealDetailActivityTest.java` | Espresso UI tests |

## Modified Files

| File | Change |
|------|--------|
| `app/src/.../ui/DashboardActivity.java` | Chip click handlers call `launchMealDetail(MealCategory)` instead of `launchFoodSearchWithMeal(MealCategory)` |
| `app/src/main/AndroidManifest.xml` | Register `MealDetailActivity` |

## Running the Tests

```bash
# Unit tests (no device needed)
./gradlew :app:test

# Instrumented UI tests (requires connected device or emulator)
./gradlew :app:connectedAndroidTest
```

## Manual Verification Checklist

1. Open the app and sign in
2. Navigate to Today's Nutrition (dashboard)
3. Tap "Breakfast" chip → Meal Detail opens titled "Breakfast" with only Breakfast entries
4. Verify nutrition totals card shows values that match the sum of Breakfast entries
5. Tap "Snack 1" chip → opens "Snack 1" detail with zero entries (if none logged) and
   empty state message
6. On a meal with entries, swipe left on an entry → entry disappears, totals update
7. Tap edit icon on an entry → Edit Entry screen opens; save a change → return to Meal
   Detail, verify updated entry and refreshed totals
8. Press back → returns to Today's Nutrition dashboard

## Key Decisions

- Meal totals are computed from `FoodListCache` (SharedPreferences) — no extra network call
- `DailyTotals` is reused as the meal-level totals type (same four fields)
- Entries are fetched via the existing `EntryRepository.getEntries(date)` and filtered
  client-side by `MealCategory`
