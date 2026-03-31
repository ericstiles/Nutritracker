# Research: Meal-Context Add Food Flow and UI Density

**Branch**: `024-meal-context-add-food` | **Date**: 2026-03-31

## Implementation Status

The core feature is already implemented. This research documents what is done and what gaps remain.

---

## Decision: Activity Back Stack via startActivityForResult

**Decision**: Use `startActivityForResult` chain: MealDetailActivity → MainActivity → FoodDetailActivity. On `RESULT_OK`, MainActivity auto-finishes (`finish_after_add=true`), returning the user to MealDetailActivity.

**Rationale**: Already implemented and working. `startActivityForResult` is the standard Android pattern for this flow. The back stack collapses naturally: FoodDetailActivity finishes → MainActivity sees RESULT_OK → finishes itself → MealDetailActivity is on top.

**Alternatives considered**: Navigation component with shared ViewModel — rejected because the existing codebase uses Activity-based navigation throughout; switching patterns would require a large refactor.

---

## Decision: Meal Category Pre-selection via Intent Extras

**Decision**: Pass `meal_category` (String enum name) and `finish_after_add` (boolean) as Intent extras from MealDetailActivity to MainActivity. MainActivity forwards `meal_category` to FoodDetailActivity.

**Rationale**: Already implemented. Simple, stateless, and consistent with how the app passes data between activities.

**Alternatives considered**: Static shared state (like `sharedCredential`) — rejected; static state is brittle and being phased out per architectural improvement goals.

---

## Decision: Hide Meal Chip Row via View.GONE

**Decision**: When `meal_category` extra is present in FoodDetailActivity, the meal selection group is hidden with `View.GONE`.

**Rationale**: Already implemented. `GONE` removes the view from layout (no wasted space), which is correct for the pre-set meal context flow.

---

## Remaining Gaps (Implementation Required)

| Gap | File | Current | Target |
|-----|------|---------|--------|
| Root padding | `activity_main.xml` line 6 | `16dp` | `8dp` |
| Nutrition label text size | `activity_food_detail.xml` multiple lines | `16sp` | `15sp` |
| Stepper button height | `activity_food_detail.xml` lines 38, 55 | `48dp` | `32dp` |

**Note on stepper button padding=32dp**: Lines 26 and 35 in `activity_main.xml` show `android:padding="32dp"` on child views (search field padding items). These are not root padding and are not targeted for change in this spec.

---

## Decision: No New Dependencies

This feature requires no new libraries, APIs, or build changes. All changes are layout XML edits and no Java code changes are needed for the remaining gaps.
