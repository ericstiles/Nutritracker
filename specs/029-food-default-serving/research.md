# Research: Food Default Serving Value

**Feature**: 029-food-default-serving
**Date**: 2026-04-19

---

## Decision 1: US1 is already fully implemented

**Decision**: US1 (pre-fill serving quantity stepper from food's default value) requires NO implementation work.

**Rationale**: Code inspection reveals the full pipeline is already in place:
- `SheetsFoodRepository` reads col D from the Google Sheet into `Food.defaultServings` (line 104)
- `Food.java` has `defaultServings` field with `getDefaultServings()` getter
- `FoodDetailActivity.onCreate()` already pre-fills: `currentServings = food.getDefaultServings() > 0 ? food.getDefaultServings() : 1.0`

**Implication**: Only US2 requires implementation.

---

## Decision 2: US2 scope — what actually needs to change

**Decision**: Add an optional "Default Serving" `EditText` to the Add Food form. When filled in, it writes the user's value to col D. When left blank, col D mirrors the serving size (preserving existing behavior).

**Rationale**: `NewFoodListEntry.toRowValues()` currently hardcodes `servingSize` for col D. Adding a `defaultServings` field to `NewFoodListEntry` lets the user specify a different default (e.g., serving size = 1 egg, default serving = 2 eggs).

**Files affected**:
- `app/src/main/res/layout/activity_add_food_to_list.xml` — add `editDefaultServings` field
- `app/src/main/java/.../model/NewFoodListEntry.java` — add `defaultServings` field, update constructor and `toRowValues()`
- `app/src/main/java/.../ui/AddFoodToListActivity.java` — wire up the new field in initViews, filters, and buildEntry

**Alternatives considered**: Adding a dedicated "edit default" flow for existing foods — rejected per clarification (out of scope).

---

## Decision 3: Default value when field left blank

**Decision**: When the user leaves the Default Serving field blank, `buildEntry()` should pass `servingSize` as the default (col D mirrors col C, preserving current behavior for existing users).

**Rationale**: Maintains backward compatibility — foods added before this feature was built still get a sensible default (1× serving size), consistent with what the sheet already stores for those foods.
