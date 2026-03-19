# Intent Contract: MealDetailActivity

## Overview

`MealDetailActivity` is launched via an Android `Intent` from `DashboardActivity`
when the user taps a meal chip. It requires two mandatory extras.

## Launch Intent

```java
Intent intent = new Intent(context, MealDetailActivity.class);
intent.putExtra(MealDetailActivity.EXTRA_DATE, date);           // String
intent.putExtra(MealDetailActivity.EXTRA_MEAL_CATEGORY, meal.name()); // String (enum name)
startActivity(intent);
```

## Extras

| Extra Constant | Type | Required | Description |
|---------------|------|----------|-------------|
| `EXTRA_DATE` | String | Yes | Date string in the format used by the daily Sheets tab (e.g., `"2026-03-19"`) |
| `EXTRA_MEAL_CATEGORY` | String | Yes | `MealCategory.name()` value (e.g., `"BREAKFAST"`, `"SNACK_1"`) |

## Preconditions

- `MainActivity.sharedCredential` must be set (user is signed in)
- `FoodListCache` should be populated in SharedPreferences for meal totals to be non-zero;
  if empty, totals display as zero and entries still load

## Behaviour on Missing Extras

If either extra is absent, the activity calls `finish()` immediately and logs an error,
identical to the pattern in `EditEntriesActivity`.

## Result

`MealDetailActivity` does not return a result (`Activity.RESULT_CANCELED` by default).
The caller does not need to use `startActivityForResult`.

## Related Contracts

- `EditEntryActivity` is launched from within `MealDetailActivity` using the same extras
  as when launched from `EditEntriesActivity` (see `EditEntryActivity.EXTRA_*` constants).
