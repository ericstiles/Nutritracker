# Data Model: Recipes

**Branch**: `044-meal-templates` | **Date**: 2026-06-04

## Schema Changes

### Migration V3: RecipeIngredients

DB_VERSION: 2 → **3**

**1. Alter food_list — add is_recipe column**

```sql
ALTER TABLE food_list ADD COLUMN is_recipe INTEGER NOT NULL DEFAULT 0;
```

All existing rows default to `is_recipe = 0` (regular food).

**2. Create recipe_ingredients table**

```sql
CREATE TABLE recipe_ingredients (
  id                      INTEGER PRIMARY KEY AUTOINCREMENT,
  recipe_food_list_id     INTEGER NOT NULL,
  ingredient_food_list_id INTEGER NOT NULL,
  serving_count           REAL    NOT NULL DEFAULT 1.0,
  UNIQUE(recipe_food_list_id, ingredient_food_list_id)
);
CREATE INDEX idx_recipe_ingredients_recipe ON recipe_ingredients(recipe_food_list_id);
```

- `recipe_food_list_id` → references `food_list.id` of the recipe row (where `is_recipe = 1`)
- `ingredient_food_list_id` → references `food_list.id` of the ingredient row (where `is_recipe = 0`)
- `serving_count` → how many servings of the ingredient are in this recipe (e.g., 2.0 = two servings)
- UNIQUE constraint prevents duplicate ingredients within a recipe

## Entities

### Recipe (stored in food_list WHERE is_recipe = 1)

Reuses existing `food_list` columns. Values set at recipe creation/save:

| Column | Value for recipes |
|--------|------------------|
| `name` | Recipe title (user-entered, must be unique across food_list) |
| `is_recipe` | `1` |
| `serving_size` | `1.0` (one serving = full batch) |
| `default_servings` | `1.0` |
| `measurement` | `"serving"` |
| `calories` | Sum of (ingredient.calories × ingredient.serving_count) |
| `fat_calories` | Sum of (ingredient.fat_calories × ingredient.serving_count) |
| `protein` | Sum of (ingredient.protein × ingredient.serving_count) |
| `fiber` | Sum of (ingredient.fiber × ingredient.serving_count) |
| `net_carbs` | Sum of (ingredient.net_carbs × ingredient.serving_count) |
| Other columns | 0.0 / null (not tracked for recipes) |

### RecipeIngredient (Java model)

```
RecipeIngredient {
    Food food          // the ingredient Food object (from FoodListDao)
    double servingCount // how many servings of this food in the recipe
}
```

Used transiently in RecipeDetailActivity to hold the in-progress ingredient list. Persisted to `recipe_ingredients` on save.

## Validation Rules

- Recipe name must be non-empty and unique in `food_list` (enforced by existing UNIQUE constraint on `food_list.name`)
- Recipe must have at least one ingredient before saving
- `serving_count` must be ≥ 0.25 (same minimum as the existing serving stepper)
- Ingredients must be non-recipe food_list items (`is_recipe = 0`)

## State Transitions

```
[Draft in RecipeDetailActivity] → Save → [Persisted in food_list + recipe_ingredients]
[Persisted] → Edit → [Draft in RecipeDetailActivity] → Save → [Updated in food_list + recipe_ingredients]
[Persisted] → Delete → [Removed from food_list + recipe_ingredients]
```

Editing replaces the food_list row's nutrition values in-place and clears/re-inserts all recipe_ingredients rows for that recipe.

## Impact on Existing Queries

| Query | Change |
|-------|--------|
| `FoodListDao.getAll()` | None — recipes appear in results (needed for Add Food meal logging) |
| `FoodListDao.findByName()` | None — finds recipes by name same as any food |
| `FoodListDao.importBatch()` | None — import always sets `is_recipe = 0` implicitly (DEFAULT) |
| New: `FoodListDao.getNonRecipeFoods()` | `WHERE is_recipe = 0` — used by ingredient picker |
| New: `FoodListDao.getRecipes()` | `WHERE is_recipe = 1` — used by RecipeListActivity |
