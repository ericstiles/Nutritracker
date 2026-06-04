# Activity Contracts: Recipes

**Branch**: `044-meal-templates` | **Date**: 2026-06-04

---

## RecipeListActivity

**Purpose**: Displays all saved recipes; entry point for create and edit flows.

**Navigation in**: `DashboardActivity` → tap Recipes chip → `startActivity(intent)`

**Intent extras (in)**: none

**Display**:
- RecyclerView list of food_list rows where `is_recipe = 1`, ordered by name
- Each row shows: recipe name, total calories
- "New Recipe" button (FAB or toolbar button)
- Empty state when no recipes exist

**Actions**:
- Tap "New Recipe" → `RecipeDetailActivity` (create mode, no extras)
- Tap recipe row → `RecipeDetailActivity` (edit mode, with `EXTRA_RECIPE_ID`)

---

## RecipeDetailActivity

**Purpose**: Recipe builder — create a new recipe or edit an existing one.

**Navigation in**: `RecipeListActivity` (both create and edit)

### Intent extras (in)

| Extra | Type | Required | Description |
|-------|------|----------|-------------|
| `EXTRA_RECIPE_ID` | `int` | No | food_list id of the recipe. Absent = create mode. |

### Behavior

**Create mode** (no `EXTRA_RECIPE_ID`):
- Title field: empty, hint = "Recipe name"
- Ingredient list: empty
- Save button: disabled until title non-empty AND ≥1 ingredient

**Edit mode** (`EXTRA_RECIPE_ID` present):
- Load recipe from food_list (name) and recipe_ingredients (ingredient rows)
- Title field: pre-filled with recipe name
- Ingredient list: pre-filled
- Save button: always enabled (existing recipe has valid state)

### Actions

| Action | Result |
|--------|--------|
| Tap "Add Ingredient" | `startActivityForResult(MainActivity, REQUEST_ADD_INGREDIENT=2001)` with `EXTRA_RECIPE_MODE=true` |
| Tap ingredient row | AlertDialog: serving count editor (+/– stepper + EditText); validates ≥0.25 |
| Swipe ingredient row | Remove from in-memory list |
| Tap Save (create) | Insert food_list row (`is_recipe=1`) + insert recipe_ingredients rows → finish() |
| Tap Save (edit) | Update food_list row nutrition + delete+re-insert recipe_ingredients rows → finish() |
| Back / Cancel | Discard in-memory state, finish() without saving |

### Result

Does not return a result to `RecipeListActivity` (RecipeListActivity refreshes on resume).

---

## MainActivity (modified — recipe mode)

**Purpose**: Food search. In recipe mode, filters to non-recipe foods and threads the result back to RecipeDetailActivity.

### New intent extras (in)

| Extra | Type | Required | Description |
|-------|------|----------|-------------|
| `EXTRA_RECIPE_MODE` | `boolean` | No | If `true`, food list shows only `is_recipe = 0` items; FoodDetailActivity launched with recipe mode; result is forwarded back. |

### Behavior change in recipe mode

- Food list source: `FoodListDao.getNonRecipeFoods()` instead of `getAll()`
- Tap food item → `startActivityForResult(FoodDetailActivity, REQUEST_ADD_INGREDIENT=2001)` with `EXTRA_RECIPE_MODE=true`
- `onActivityResult(REQUEST_ADD_INGREDIENT, RESULT_OK, data)` → `setResult(RESULT_OK, data)` → `finish()`

### Result extras (out, to RecipeDetailActivity)

| Extra | Type | Description |
|-------|------|-------------|
| `EXTRA_FOOD_NAME` | `String` | Name of the selected ingredient |
| `EXTRA_SERVING_COUNT` | `double` | Serving count chosen in FoodDetailActivity |

---

## FoodDetailActivity (modified — recipe mode)

**Purpose**: Food detail + serving selection. In recipe mode, replaces "Insert" with "Add to Recipe" and returns result.

### New intent extras (in)

| Extra | Type | Required | Description |
|-------|------|----------|-------------|
| `EXTRA_RECIPE_MODE` | `boolean` | No | If `true`, activates recipe mode (default `false`) |

### Behavior change in recipe mode

- Meal chip selection row: `GONE`
- `btnInsert` label: `"Add to Recipe"`
- `btnInsert` click: `parseServings(editServings.getText())` → on success → `setResult(RESULT_OK, data)` → `finish()` (no DB write)
- Validation errors: same as insert mode (inline error on `editServings`)

### Result extras (out)

| Extra | Type | Description |
|-------|------|-------------|
| `EXTRA_FOOD_NAME` | `String` | `food.getName()` |
| `EXTRA_SERVING_COUNT` | `double` | parsed serving count |

---

## DashboardActivity (modified — Recipes chip)

**New chip**: `chipDashRecipes` added to `activity_dashboard.xml` below the 2×3 meal chip grid (or as a 7th chip row).

**Click handler**: `startActivity(new Intent(this, RecipeListActivity.class))`

No result handling needed (navigation only).
