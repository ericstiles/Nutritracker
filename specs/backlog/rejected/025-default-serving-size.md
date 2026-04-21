# 025 — Default Serving Size

> **Status:** Rejected
> **Rejected:** 2026-04-20
> **Reason:** already implemented
> **Created:** 2026-04-15
> **Priority:** medium

# 025 — Default Serving Size

## What
The food list sheet now has a "Default" column (col D, between ServingSize and ServingUnit) that stores a default serving multiplier for each food. When a user adds a food to a meal, the serving count stepper should start at this default value instead of always defaulting to 1.0.

## Why
Some foods are almost always logged at a specific quantity (e.g. 2 eggs, 3 strips of bacon). Pre-filling the serving count saves taps and reduces friction when logging common portions.

## Sheet layout (for reference)
```
A: Name
B: Category (optional)
C: ServingSize
D: Default  ← new column (already parsed/skipped by the app as of fix in main)
E: ServingUnit (Measurement)
F: Calories
G: FatCalories
H: Protein
I: Fiber
J: Carbs
```

## Acceptance
- When `Default` column has a value (e.g. `2`), `FoodDetailActivity` opens with `currentServings = 2.0` instead of `1.0`
- When `Default` column is blank or `0`, falls back to `1.0` (current behaviour unchanged)
- `Food` model carries the default serving value
- The parser reads and stores it (currently the column is skipped)

## Notes
- The app already reads column D — it's just ignored. The spec work is: expose it on `Food`, read it in `parseRow`, pass it through to `FoodDetailActivity`.
- No UI changes needed — just the initial stepper value.
