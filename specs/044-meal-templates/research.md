# Research: Recipes

**Branch**: `044-meal-templates` | **Date**: 2026-06-04

## Decision 1: Storing Recipes in food_list vs. a Separate Table

**Decision**: Store recipes as rows in the existing `food_list` table, distinguished by a new `is_recipe INTEGER DEFAULT 0` column.

**Rationale**: Recipes need to appear in the Add Food search flow exactly like regular foods (FR-007). Storing them in `food_list` means zero changes to the search query — they appear automatically. The only additions are (a) an `is_recipe` flag for filtering in the recipe list screen, and (b) a `recipe_ingredients` table for composition.

**Alternatives considered**:
- Separate `recipes` table that mirrors food_list columns: More tables, duplicate schema, more joins needed to expose recipes in food search.
- Polymorphic type column with separate nutrition storage: More complex, no benefit here.

## Decision 2: Adding is_recipe Column via Migration

**Decision**: Add `is_recipe INTEGER NOT NULL DEFAULT 0` via `ALTER TABLE food_list ADD COLUMN` in V3. SQLite supports `ADD COLUMN` natively. Existing rows default to 0 (regular food). DB_VERSION increments from 2 → 3.

**Rationale**: Consistent with existing migration pattern (V1InitialSchema, V2DailySnapshot via MigrationRunner). Non-destructive — existing data unaffected.

## Decision 3: Passing Recipe Mode Through Food Search Flow

**Decision**: Use intent extras to thread recipe mode through the activity chain:
- `RecipeDetailActivity` → `startActivityForResult(MainActivity, REQUEST_ADD_INGREDIENT)` with `EXTRA_RECIPE_MODE = true`
- `MainActivity` in recipe mode → `startActivityForResult(FoodDetailActivity, REQUEST_ADD_INGREDIENT)` forwarding the mode extra, and filtering food list to non-recipe foods
- `FoodDetailActivity` in recipe mode → replaces "Insert" with "Add to Recipe", hides meal selection, calls `setResult(RESULT_OK, data)` with food name + serving count
- `MainActivity` → on receiving `RESULT_OK` with ingredient data, calls `setResult(RESULT_OK, data)` and finishes
- `RecipeDetailActivity.onActivityResult` → receives ingredient, adds to in-progress list

**Rationale**: Follows Android's standard `startActivityForResult` / `onActivityResult` pattern already used in this codebase (see `REQUEST_WEIGHT_ENTRY = 1004` in DashboardActivity). Clean, no shared mutable state.

**Result code**: `REQUEST_ADD_INGREDIENT = 2001` (arbitrary, does not conflict with existing codes).

## Decision 4: Ingredient Edit in Recipe Builder

**Decision**: Tap an ingredient row in RecipeDetailActivity → show an AlertDialog with a +/– stepper and an EditText for the serving count (reuses the `parseServings` pattern from `FoodDetailActivity` / `EditEntryActivity`). No new Activity needed.

**Rationale**: The serving count is a single number. An in-place dialog is lower friction than launching a new screen. Pattern is consistent with the stepper already implemented in FoodDetailActivity.

## Decision 5: Recipe Nutrition Calculation

**Decision**: At save time, compute aggregated nutrition inline in RecipeDetailActivity:
- For each ingredient: load its `Food` object from `FoodListDao.findByName()` (already loaded into the in-memory list)
- Aggregate: `totalCalories += ingredient.getCalories() * ingredient.getServingCount()`
- Same for fatCalories, protein, fiber, net_carbs

The food_list item for the recipe stores these aggregated totals. `serving_size = 1.0`, `measurement = "serving"`, `default_servings = 1.0`.

**Rationale**: Simple, correct, no dependencies on external computation. Consistent with `NutritionCalculator.calculate()` already in the codebase.

## Decision 6: FoodListDao Filter Strategy

**Decision**: 
- `FoodListDao.getAll()` continues to return ALL food_list rows (including recipes) — this preserves existing Add Food search behavior, letting recipes appear in meal food search.
- New method `FoodListDao.getNonRecipeFoods()` returns `WHERE is_recipe = 0` — used exclusively by the ingredient picker in recipe mode to prevent recipe nesting (FR-014).
- New method `FoodListDao.getRecipes()` returns `WHERE is_recipe = 1` — used by RecipeListActivity.

**Rationale**: Minimal surgical changes to FoodListDao; zero impact on existing food search paths.
