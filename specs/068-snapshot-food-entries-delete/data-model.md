# Data Model: Snapshot Nutrition on Log & Enable Food List Deletion

**Feature**: 068-snapshot-food-entries-delete | **Date**: 2026-06-14

## Migration: V6FoodEntryNutritionSnapshot

`NutriTrackDatabase.DB_VERSION` is incremented from 5 to 6 (per project
convention — every new `Migration` increments `DB_VERSION` by 1).

### `food_entries` — 12 new columns

```sql
ALTER TABLE food_entries ADD COLUMN calories      REAL NOT NULL DEFAULT 0;
ALTER TABLE food_entries ADD COLUMN fat_calories  REAL NOT NULL DEFAULT 0;
ALTER TABLE food_entries ADD COLUMN protein       REAL NOT NULL DEFAULT 0;
ALTER TABLE food_entries ADD COLUMN total_fat     REAL NOT NULL DEFAULT 0;
ALTER TABLE food_entries ADD COLUMN sat_fat       REAL NOT NULL DEFAULT 0;
ALTER TABLE food_entries ADD COLUMN carbohydrates REAL NOT NULL DEFAULT 0;
ALTER TABLE food_entries ADD COLUMN net_carbs     REAL NOT NULL DEFAULT 0;
ALTER TABLE food_entries ADD COLUMN fiber         REAL NOT NULL DEFAULT 0;
ALTER TABLE food_entries ADD COLUMN sugar         REAL NOT NULL DEFAULT 0;
ALTER TABLE food_entries ADD COLUMN cholesterol   REAL NOT NULL DEFAULT 0;
ALTER TABLE food_entries ADD COLUMN sodium        REAL NOT NULL DEFAULT 0;
ALTER TABLE food_entries ADD COLUMN potassium     REAL NOT NULL DEFAULT 0;
```

All values are **per-serving** (same unit convention as `food_list`). The
existing `serving_count` column is the multiplier applied at read time.

#### Backfill (same migration, after the ALTERs)

For each of the 12 columns above, run a correlated-subquery update:

```sql
UPDATE food_entries
SET calories = COALESCE(
  (SELECT fl.calories FROM food_list fl WHERE fl.name = food_entries.food_name), 0)
WHERE EXISTS (
  SELECT 1 FROM food_list fl WHERE fl.name = food_entries.food_name);
-- ...repeated for fat_calories, protein, total_fat, sat_fat, carbohydrates,
--    net_carbs, fiber, sugar, cholesterol, sodium, potassium
```

Entries whose `food_name` has no matching `food_list.name` (food already removed
before this feature shipped) are left at the column default `0`, matching prior
`LEFT JOIN ... COALESCE(..., 0)` behavior for those rows (FR-013).

### `recipe_ingredients` — 1 new column

```sql
ALTER TABLE recipe_ingredients ADD COLUMN ingredient_name TEXT;

UPDATE recipe_ingredients
SET ingredient_name = (
  SELECT fl.name FROM food_list fl WHERE fl.id = recipe_ingredients.ingredient_food_list_id);
```

Snapshotted at write time going forward (see `RecipeDao.insertIngredient`,
below), so it survives deletion of the referenced `food_list` row (FR-012).

---

## Entity Changes

### FoodEntry (model: `com.nutritrack.app.model.FoodEntry`)

Gains 12 new fields — one per nutrient, **per-serving**:

| Field | Type | Source |
|---|---|---|
| `caloriesPerServing` | `double` | `Food.getCalories()` at log time |
| `fatCaloriesPerServing` | `double` | `Food.getFatCalories()` |
| `proteinPerServing` | `double` | `Food.getProtein()` |
| `totalFatPerServing` | `double` | `Food.getTotalFat()`* |
| `satFatPerServing` | `double` | `Food.getSatFat()`* |
| `carbohydratesPerServing` | `double` | `Food.getCarbohydrates()`* |
| `netCarbsPerServing` | `double` | `Food.getCarbs()` (net carbs) |
| `fiberPerServing` | `double` | `Food.getFiber()` |
| `sugarPerServing` | `double` | `Food.getSugar()`* |
| `cholesterolPerServing` | `double` | `Food.getCholesterol()`* |
| `sodiumPerServing` | `double` | `Food.getSodium()`* |
| `potassiumPerServing` | `double` | `Food.getPotassium()`* |

\* `Food` currently exposes only `calories, fatCalories, protein, fiber, carbs
(net carbs), defaultServings`. Fields marked `*` are not currently on `Food` and
must be added (sourced from the corresponding `food_list` columns, which already
exist) so the full snapshot in FR-001 can be captured at logging time.

### FoodEntryDao (`com.nutritrack.app.db.FoodEntryDao`)

- `insert(date, foodName, servingCount, mealCategory, <12 nutrition params>)` —
  signature gains the 12 per-serving values, persisted via `ContentValues`.
- `update(id, newServingCount, newMealCategory)` — **unchanged** signature;
  nutrition columns are immutable after insert (only `serving_count` /
  `meal_category` are editable), satisfying FR-004/FR-014.
- `getDailyTotals(date)` / `getWeeklyTotals(endDate)` — rewritten to
  `SUM(fe.serving_count * fe.<nutrient>)`, no `JOIN food_list`. Return type
  `DailyTotals` is unchanged (4 fields).

### RecipeIngredient (model: `com.nutritrack.app.model.RecipeIngredient`)

- `food: Food` → `food: Food` (nullable — `null` when the underlying food list
  row has been deleted)
- + `ingredientName: String` (always populated, from `recipe_ingredients.ingredient_name`)
- + `deleted: boolean` (`true` when `food == null`, i.e. `fl.id IS NULL` in the
  `LEFT JOIN`)

### RecipeDao (`com.nutritrack.app.db.RecipeDao`)

- `insertIngredient(recipeFoodListId, ingredientFoodListId, ingredientName, servingCount)`
  — gains `ingredientName`.
- `getIngredients(recipeFoodListId)` — `JOIN food_list` → `LEFT JOIN food_list`;
  selects `ri.ingredient_name` and `(fl.id IS NULL)` as `deleted`; constructs
  `RecipeIngredient` with `food = null` and `deleted = true` when the join misses.

### FoodListSyncService (`com.nutritrack.app.service.FoodListSyncService`)

- `deleteFoodItem(foodName, localDeleter, sheetsDeleter, pubSubEnabled)` —
  reordered per [[research.md#7]]: Sheets delete → PubSub publish (no longer
  silently swallowed) → local delete. Throws on Sheets or PubSub failure without
  performing the local delete (FR-015).

---

## Entity Relationship Summary

```text
food_list (unchanged columns; rows can now be hard-deleted)
   ▲                                  ▲
   │ (no FK — decoupled by snapshot)  │ ingredient_food_list_id (FK, may dangle
   │                                  │  after delete; ingredient_name preserves
   │                                  │  identity)
food_entries                  recipe_ingredients
 - existing: id, date, food_name,     - existing: id, recipe_food_list_id,
   serving_count, meal_category         ingredient_food_list_id, serving_count
 - NEW: 12 per-serving nutrition       - NEW: ingredient_name
   columns (snapshot at log time)
```

## Validation Rules

- All 12 new `food_entries` columns: `REAL NOT NULL DEFAULT 0`, no range
  validation (mirrors `food_list`, which also has no range validation).
- `recipe_ingredients.ingredient_name`: `TEXT`, nullable only for pre-migration
  rows until backfilled (backfill runs in the same migration, so effectively
  always populated post-upgrade).
