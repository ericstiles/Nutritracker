# Spec 021: Meal-Context Add Food Flow

> **Status:** Backlog
> **Created:** 2026-04-15
> **Priority:** medium

# Spec 021: Meal-Context Add Food Flow

## Problem

The "Add Food" button on the Dashboard is global — users must manually select which meal they're adding to inside FoodDetailActivity. This is a redundant step since users often navigate to a meal chip first anyway. Additionally, all screens have excessive padding and margins that waste screen space.

## Solution

1. **Remove "Add Food" from Dashboard** — the button at the bottom of Today's Nutrition is removed.
2. **Add "Add Food" to MealDetailActivity** — after tapping a meal chip and viewing that meal's entries, the user can add food directly. The meal category is pre-selected and the chip selector is hidden on FoodDetailActivity. After a successful insert the user is returned to MealDetailActivity.
3. **Reduce padding/margins** across all layouts for a denser, more efficient UI.

## New Flow

```
Dashboard → tap meal chip → MealDetailActivity → "Add Food" button
    → MainActivity (Search Foods, meal pre-set)
        → FoodDetailActivity (meal chip pre-selected, no re-selection needed)
            → insert succeeds → finish() → back to MainActivity → auto-finish → MealDetailActivity
```

## Behaviour Details

- `MealDetailActivity` passes its `mealCategory` and `date` to `MainActivity` via extras: `meal_category` and `finish_after_add = true`
- `MainActivity` reads `finish_after_add`; uses `startActivityForResult` to launch `FoodDetailActivity`; on `RESULT_OK` and `finish_after_add` set → calls `finish()` to collapse back to `MealDetailActivity`
- `FoodDetailActivity` sets `setResult(RESULT_OK)` before `finish()` on successful insert
- The meal chip row in `FoodDetailActivity` is hidden (not removed) when `meal_category` is already provided
- Back-button behaviour: pressing back on `FoodDetailActivity` → `MainActivity` → `MealDetailActivity` (normal back stack)

## Padding / Margin Targets

| Element | Before | After |
|---------|--------|-------|
| Root layout padding | 24dp | 8dp |
| Between nutrition rows | 12dp | 4dp |
| Card inner padding | 16dp | 8dp |
| Between section groups | 16dp | 6dp |
| Button height / padding | default | compact (32dp height, 4dp vertical padding) |
| Text size labels | 18sp | 15sp |
