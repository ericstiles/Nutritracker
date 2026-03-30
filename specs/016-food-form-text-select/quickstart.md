# Quickstart: Food Form Text Select-All on Focus

## What Changed

`AddFoodToListActivity` gains a new `applyTextFieldSelectAll()` method that adds select-all-on-focus behavior to the three text fields (Food Name, Category, Measurement). The numeric fields already had this behavior via `applyNumericFilters()`.

## How to Verify

1. Build and install: `bin/redeploy`
2. Navigate to the Add to Food List page (from the food list / search screen)
3. Tap the **Food Name** field — the existing text (if any) should be fully selected
4. Start typing — the selection should be replaced by the new input
5. Repeat for **Category** and **Measurement**
6. Verify numeric fields (Calories, Protein, etc.) still behave the same way

## Files Changed

| File | Change |
|------|--------|
| `app/src/main/java/com/nutritrack/app/ui/AddFoodToListActivity.java` | Add `applyTextFieldSelectAll()`, call from `onCreate()` |
| `app/src/androidTest/java/com/nutritrack/app/ui/AddFoodToListActivityTest.java` | New Espresso tests for focus-select behavior |
