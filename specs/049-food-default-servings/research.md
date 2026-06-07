# Research: Per-Food Default Serving Count

**Branch**: `049-food-default-servings` | **Date**: 2026-06-07

## Decision 1: Storage Strategy — Reuse Existing Column

**Decision**: Reuse the existing `food_list.default_servings REAL` column. No schema migration required.

**Rationale**: The column already exists (added in V1InitialSchema), is read by `FoodListDao` on every query, is modeled in `Food.getDefaultServings()`, and is already consumed by `FoodDetailActivity` to initialize `currentServings`. The entire data pipeline is already in place. Adding a new column or table would be redundant and introduce a migration for no benefit.

**Alternatives considered**:
- Adding a new `user_food_prefs` table: rejected — unnecessary indirection; the `food_list` table is already per-user (single-user app) and the column is already there.
- SharedPreferences keyed by food name: rejected — would drift out of sync with food list deletes and doesn't use existing infrastructure.

---

## Decision 2: Pre-population Is Already Implemented

**Decision**: `FoodDetailActivity.onCreate()` already runs `currentServings = food.getDefaultServings() > 0 ? food.getDefaultServings() : 1.0`. No new code is needed for User Story 1 (pre-population) beyond ensuring the stored value is correct.

**Rationale**: The pre-population logic was written in a prior feature (029-food-default-serving) but the UI to *set* the value from FoodDetailActivity was never exposed. US1 is essentially already done; US2 (the configuration UI) is the only missing piece.

**Implication**: MVP can be delivered by implementing US2 only — no foundational changes needed.

---

## Decision 3: Auto-save via TextWatcher on Debounce

**Decision**: Use an `EditText` with a `TextWatcher`. When the text is a valid number ≥ 0.25, save immediately to the database. Invalid input (non-numeric, below 0.25, empty) is silently ignored — the field shows an inline error hint but does not save. No "Save" button is needed.

**Rationale**: Matches the clarified UX requirement (auto-save on change, consistent with quick pick chip behavior). A `TextWatcher` is the standard Android pattern for reactive text input. The save call is a single DB write (O(1)), so no debounce delay is necessary.

**Alternatives considered**:
- Debouncing with a Handler: unnecessary — the write is trivial in cost.
- Saving only on `onPause`/`onDestroy`: rejected — if the user force-quits the app, unsaved changes would be lost, violating the auto-save requirement.

---

## Decision 4: DAO Update Method — By Food Name

**Decision**: Add `updateDefaultServings(String foodName, double value)` to `FoodListDao`, using `UPDATE food_list SET default_servings = ? WHERE name = ?`.

**Rationale**: `FoodDetailActivity` has the food name available (`food.getName()`); it does not have the food list ID. Updating by name is consistent with how `meal_quick_picks` identifies foods. The `name` column has a UNIQUE constraint in `food_list`, so the update is safe and unambiguous.

**Alternatives considered**:
- Update by ID: would require passing the ID through `Food` model or looking it up — unnecessary complexity given the unique name constraint.
