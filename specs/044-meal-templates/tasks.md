# Tasks: Recipes

**Input**: Design documents from `/specs/044-meal-templates/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, contracts/ ✅, quickstart.md ✅

**Tests**: TDD required per constitution — test tasks are written first and MUST fail before implementation.

**Organization**: Tasks grouped by user story. Phase 2 (Foundation) blocks all stories. Phases 3–6 implement user stories in priority order.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no shared dependencies)
- **[Story]**: User story label (US1–US4)
- Exact file paths included in all descriptions

---

## Phase 1: Setup

**Purpose**: Project setup checks — no new dependencies or project structure changes needed for this feature (existing Android project with existing migration infrastructure).

- [ ] T001 Verify DB_VERSION is 2 in `app/src/main/java/com/nutritrack/app/db/NutriTrackDatabase.java` and confirm V2 migration exists in `MigrationRegistry.java` before starting

---

## Phase 2: Foundational — Database Layer (Blocking Prerequisites)

**Purpose**: Schema changes and DAO layer that all user stories depend on. No story work can begin until this phase is complete.

**⚠️ CRITICAL**: US1–US4 all read/write recipes via the DB layer created here.

### Tests — Write First, Verify RED

> **Write these tests FIRST, run `./gradlew test`, confirm compilation failure or test failure before implementing.**

- [ ] T002 [P] Write `RecipeDaoTest` in `app/src/test/java/com/nutritrack/app/db/RecipeDaoTest.java` — test `insertIngredient`, `getIngredients`, `deleteIngredientsForRecipe` using Robolectric; verify RED
- [ ] T003 [P] Write `RecipeDetailValidationTest` in `app/src/test/java/com/nutritrack/app/ui/RecipeDetailValidationTest.java` — test static `parseServings()` logic (empty, below 0.25, valid 1.5, valid 2.0); verify RED

### Implementation

- [ ] T004 Create migration `V3RecipeIngredients.java` in `app/src/main/java/com/nutritrack/app/db/migrations/V3RecipeIngredients.java` — ALTER TABLE food_list ADD COLUMN is_recipe INTEGER NOT NULL DEFAULT 0; CREATE TABLE recipe_ingredients (id, recipe_food_list_id, ingredient_food_list_id, serving_count, UNIQUE constraint); CREATE INDEX idx_recipe_ingredients_recipe
- [ ] T005 Add `getNonRecipeFoods()`, `getRecipes()`, `updateRecipeNutrition()`, `deleteFoodListItem()`, `insertRecipe()` methods to `app/src/main/java/com/nutritrack/app/db/FoodListDao.java`
- [ ] T006 Create `RecipeDao.java` in `app/src/main/java/com/nutritrack/app/db/RecipeDao.java` — `insertIngredient(int recipeFoodListId, int ingredientFoodListId, double servingCount)`, `getIngredients(int recipeFoodListId)` returning `List<RecipeIngredient>`, `deleteIngredientsForRecipe(int recipeFoodListId)`
- [ ] T007 Register `V3RecipeIngredients` in `app/src/main/java/com/nutritrack/app/db/MigrationRegistry.java`
- [ ] T008 Bump `DB_VERSION` from 2 to 3 in `app/src/main/java/com/nutritrack/app/db/NutriTrackDatabase.java`
- [ ] T009 Run `./gradlew test` — T002 test must now pass (RecipeDao methods exist); T003 still RED (parseServings not yet created)

**Checkpoint**: DB layer complete. RecipeDao tests pass. Foundation ready for all user stories.

---

## Phase 3: User Story 1 — Create Recipe (Priority: P1) 🎯 MVP

**Goal**: User can create a named recipe by adding ingredient foods with serving counts. On save, a `food_list` row (is_recipe=1) is created with aggregated nutrition, and `recipe_ingredients` rows record the composition.

**Independent Test**: SC-1 from quickstart.md — "Morning Mix" recipe created with Oats (1.0) + Protein Powder (1.5) produces correct aggregated nutrition in food_list and two recipe_ingredients rows.

### Tests for US1 — Write First, Verify RED

- [ ] T010 [P] Write `RecipeRepositoryTest` in `app/src/test/java/com/nutritrack/app/repository/RecipeRepositoryTest.java` — test `createRecipe()` aggregates nutrition correctly, rejects empty name, rejects zero ingredients; verify RED

### Implementation for US1

- [ ] T011 Create `RecipeIngredient.java` in `app/src/main/java/com/nutritrack/app/model/RecipeIngredient.java` — immutable model with `Food food` + `double servingCount`; constructor + getters only
- [ ] T012 Create `RecipeRepository.java` in `app/src/main/java/com/nutritrack/app/repository/RecipeRepository.java` — `createRecipe(String name, List<RecipeIngredient> ingredients)` (transaction: insertRecipe then insertIngredient for each); `aggregateCalories/protein/fiber/fatCalories/netCarbs()` static helpers; `getRecipes()` delegates to `FoodListDao.getRecipes()`; `getRecipeIngredients(int foodListId)` delegates to `RecipeDao.getIngredients()`
- [ ] T013 Run `./gradlew test` — T010 RecipeRepositoryTest.createRecipe tests must now pass; T003 RecipeDetailValidationTest still RED (parseServings not yet in RecipeDetailActivity)
- [ ] T014 Create layout `app/src/main/res/layout/activity_recipe_detail.xml` — TextInputEditText for recipe name (id: `editRecipeName`); TextView for aggregated nutrition preview (id: `textNutritionPreview`); RecyclerView for ingredient list (id: `recyclerIngredients`); "Add Ingredient" Button (id: `btnAddIngredient`); "Save" Button (id: `btnSaveRecipe`)
- [ ] T015 Create layout `app/src/main/res/layout/item_recipe_ingredient.xml` — TextView for food name + TextView for serving count per row
- [ ] T016 Add recipe-builder strings to `app/src/main/res/values/strings.xml`: `recipe_name_hint`, `btn_add_ingredient`, `btn_save_recipe`, `label_recipe_nutrition_preview`, `error_recipe_name_empty`, `error_recipe_no_ingredients`, `dialog_edit_serving_title`, `error_invalid_serving`
- [ ] T017 Create `RecipeIngredientAdapter.java` in `app/src/main/java/com/nutritrack/app/ui/RecipeIngredientAdapter.java` — RecyclerView adapter binding `RecipeIngredient` list; row shows food name + serving count; tap callback for serving edit; `ItemTouchHelper` swipe-to-remove callback
- [ ] T018 Create `RecipeDetailActivity.java` in `app/src/main/java/com/nutritrack/app/ui/RecipeDetailActivity.java`:
  - Constants: `EXTRA_RECIPE_ID = "recipe_id"`, `REQUEST_ADD_INGREDIENT = 2001`
  - Static `parseServings(String raw)` throws `IllegalArgumentException` for null/empty/non-numeric/below-0.25
  - Create mode (no `EXTRA_RECIPE_ID`): empty title, empty ingredient list, Save disabled until title non-empty AND ≥1 ingredient
  - `btnAddIngredient` → `startActivityForResult(MainActivity intent with EXTRA_RECIPE_MODE=true, REQUEST_ADD_INGREDIENT)`
  - `onActivityResult(2001, RESULT_OK)` → extract `EXTRA_FOOD_NAME` + `EXTRA_SERVING_COUNT` → `FoodListDao.findByName()` → create `RecipeIngredient` → add to list → refresh adapter → update nutrition preview
  - Tap ingredient row → `AlertDialog` with serving count EditText + +/– stepper; on confirm call `parseServings()` → update list item → refresh nutrition preview
  - Swipe ingredient → remove from list → refresh nutrition preview
  - `updateNutritionPreview()` → aggregate calories/protein/fiber/carbs from in-memory list → update `textNutritionPreview`
  - Save (create mode): validate name non-empty + ≥1 ingredient → `RecipeRepository.createRecipe()` → `finish()`
- [ ] T019 Modify `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java` — add constant `EXTRA_RECIPE_MODE = "recipe_mode"`; in `onCreate` detect recipe mode; if recipe mode: hide `mealSelectionGroup` (GONE), set `btnInsert` text to "Add to Recipe"; in `setupInsertButton()` recipe-mode branch: `parseServings()` → on success build result Intent with `EXTRA_FOOD_NAME` + `EXTRA_SERVING_COUNT` → `setResult(RESULT_OK, result)` → `finish()` (no DB write)
- [ ] T020 Modify `app/src/main/java/com/nutritrack/app/ui/MainActivity.java` — add constant `EXTRA_RECIPE_MODE = "recipe_mode"` and `REQUEST_ADD_INGREDIENT = 2001`; in `onCreate` detect recipe mode → use `FoodListDao.getNonRecipeFoods()` instead of `getAll()`; tap food in recipe mode → `startActivityForResult(FoodDetailActivity, REQUEST_ADD_INGREDIENT)` with `EXTRA_RECIPE_MODE=true`; `onActivityResult(2001, RESULT_OK, data)` → `setResult(RESULT_OK, data)` → `finish()`
- [ ] T021 Declare `RecipeDetailActivity` in `app/src/main/AndroidManifest.xml`
- [ ] T022 Run `./gradlew test` — T003 `RecipeDetailValidationTest` must now pass (parseServings exists); T010 `RecipeRepositoryTest` still passing

**Checkpoint**: User Story 1 MVP complete. User can open recipe builder (directly via intent), add ingredients, see nutrition preview, save recipe. Verify manually: create "Morning Mix" recipe with 2 ingredients, confirm food_list row and recipe_ingredients rows created correctly (SC-1).

---

## Phase 4: User Story 3 — View/Edit Recipe (Priority: P3)

**Goal**: User can see a list of saved recipes, tap one to open it in the builder (edit mode), modify ingredients or name, and save — updating the food_list nutrition row and replacing recipe_ingredients rows.

**Independent Test**: SC-3 from quickstart.md — open "Morning Mix", add Banana (1.0 serving), save → food_list row updated to calories=420; recipe_ingredients has 3 rows.

### Tests for US3 — Write First, Verify RED

- [ ] T023 [P] Add `updateRecipe()` and `deleteRecipe()` test cases to `RecipeRepositoryTest` in `app/src/test/java/com/nutritrack/app/repository/RecipeRepositoryTest.java`; verify RED on updateRecipe (method doesn't exist yet)

### Implementation for US3

- [ ] T024 Add `updateRecipe(int foodListId, String name, List<RecipeIngredient> ingredients)` to `RecipeRepository.java` — transaction: update food_list nutrition fields via `FoodListDao.updateRecipeNutrition()`, delete all existing recipe_ingredients, re-insert all from updated list
- [ ] T025 Add edit mode to `RecipeDetailActivity.java` — in `onCreate` if `EXTRA_RECIPE_ID` present: load recipe name from food_list → populate `editRecipeName`; load ingredients via `RecipeRepository.getRecipeIngredients()` → populate list; `updateNutritionPreview()`; Save button always enabled; Save handler calls `RecipeRepository.updateRecipe()` instead of `createRecipe()`
- [ ] T026 Create layout `app/src/main/res/layout/item_recipe.xml` — TextView for recipe name + TextView for total calories per row
- [ ] T027 Create layout `app/src/main/res/layout/activity_recipe_list.xml` — Toolbar; RecyclerView (id: `recyclerRecipes`); FAB "New Recipe" (id: `fabNewRecipe`); empty-state TextView (id: `textEmptyRecipes`, shown when list empty)
- [ ] T028 Create `RecipeListAdapter.java` in `app/src/main/java/com/nutritrack/app/ui/RecipeListAdapter.java` — binds `Food` list (is_recipe=1 rows) showing name + calories; tap callback → edit mode
- [ ] T029 Create `RecipeListActivity.java` in `app/src/main/java/com/nutritrack/app/ui/RecipeListActivity.java` — loads `RecipeRepository.getRecipes()` in `onResume()`; tap row → `startActivity(RecipeDetailActivity intent with EXTRA_RECIPE_ID)`; FAB → `startActivity(RecipeDetailActivity)` (create mode, no extra); shows empty-state when list is empty
- [ ] T030 Add recipe-list strings to `app/src/main/res/values/strings.xml`: `title_recipes`, `btn_new_recipe`, `text_no_recipes`
- [ ] T031 Declare `RecipeListActivity` in `app/src/main/AndroidManifest.xml`
- [ ] T032 Run `./gradlew test` — T023 updateRecipe tests must now pass

**Checkpoint**: User Stories 1 + 3 complete. User can list recipes, create new, tap to edit, save edits. RecipeListActivity → RecipeDetailActivity (edit) → save → back to list shows updated nutrition.

---

## Phase 5: User Story 1 (Access Point) — Dashboard + Navigation Wiring

**Purpose**: Adds the Recipes chip to DashboardActivity so the user can navigate to RecipeListActivity. Independently deployable.

**Independent Test**: Tap "Recipes" chip on Dashboard → RecipeListActivity opens. Passes SC-1 end-to-end (Dashboard → Recipes chip → New Recipe → builder → save).

### Implementation

- [ ] T033 Add `chipDashRecipes` chip to `app/src/main/res/layout/activity_dashboard.xml` — full-width row below the 2×3 meal chip grid, styled like `chipWeight`; id: `chipDashRecipes`; text: "Recipes"
- [ ] T034 Wire chip in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` — `chipDashRecipes = findViewById(R.id.chipDashRecipes)`; `chipDashRecipes.setOnClickListener(v -> startActivity(new Intent(this, RecipeListActivity.class)))`

**Checkpoint**: Full create-recipe flow navigable from Dashboard. End-to-end: Dashboard → Recipes chip → New Recipe → add ingredients → save → list shows new recipe.

---

## Phase 6: User Story 4 — Delete Recipe (Priority: P4)

**Goal**: User can delete a recipe from the recipe list. food_list row and recipe_ingredients rows are removed. Past food_entries using the recipe name are NOT deleted.

**Independent Test**: SC-4 from quickstart.md — delete "Morning Mix" (food_list.id=42) → food_list row gone, recipe_ingredients rows gone, food_entries rows with food_name="Morning Mix" unchanged.

### Tests for US4 — Write First, Verify RED

- [ ] T035 Add `deleteRecipe()` test to `RecipeRepositoryTest.java` — verify food_list row removed and recipe_ingredients rows removed; verify food_entries rows untouched; verify RED (deleteRecipe doesn't exist yet)

### Implementation for US4

- [ ] T036 Add `deleteRecipe(int foodListId)` to `RecipeRepository.java` — transaction: `RecipeDao.deleteIngredientsForRecipe(foodListId)` then `FoodListDao.deleteFoodListItem(foodListId)`
- [ ] T037 Add delete gesture to `RecipeListActivity.java` — long-press or swipe on recipe row → `AlertDialog` with "Delete [recipe name]?" confirmation → on confirm call `RecipeRepository.deleteRecipe()` → refresh list; if empty show empty-state
- [ ] T038 Add delete-confirmation strings to `app/src/main/res/values/strings.xml`: `dialog_delete_recipe_title`, `dialog_delete_recipe_message`, `btn_delete_confirm`
- [ ] T039 Run `./gradlew test` — T035 deleteRecipe test must now pass; all prior tests still passing

**Checkpoint**: All 4 user stories complete. Create, log (automatic), edit, delete all functional.

---

## Phase 7: User Story 2 — Log Recipe via Add Food (Priority: P2) — Validation Only

**Goal**: Recipes saved with is_recipe=1 appear in the standard Add Food search (via `FoodListDao.getAll()` which returns all rows). No new code is required — this works automatically because recipes are food_list rows.

**Independent Test**: SC-2 from quickstart.md — open Breakfast → Add Food → search "Morning Mix" → select → enter 1.0 serving → Insert → food_entries row created with 330 calories.

### Validation

- [ ] T040 [P] Manual smoke test: verify "Morning Mix" recipe appears in Add Food search after creation (FoodListDao.getAll() includes is_recipe=1 rows by design)
- [ ] T041 [P] Manual smoke test: log "Morning Mix" at 0.5 servings → meal card shows 165 calories (330 × 0.5), confirming SC-2 behavior

**Checkpoint**: All user stories validated. No code changes needed for US2 — recipes log exactly like regular foods.

---

## Phase 8: Polish & Cross-Cutting Concerns

- [ ] T042 Run full test suite `./gradlew test` — all tests pass (RecipeDaoTest, RecipeRepositoryTest, RecipeDetailValidationTest)
- [ ] T043 [P] Run `./gradlew lint` — no new lint errors introduced
- [ ] T044 [P] Verify all quickstart.md scenarios (SC-1 through SC-8) pass via manual device test or Espresso
- [ ] T045 Verify DB migration: fresh install (DB_VERSION=3, all 3 migrations run) and upgrade from V2 (only V3RecipeIngredients runs via MigrationRunner) both produce correct schema

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: No dependencies — start immediately
- **Phase 2 (Foundation — DB Layer)**: Depends on Phase 1 — **BLOCKS all user stories**
- **Phase 3 (US1 Create)**: Depends on Phase 2 — this is the MVP
- **Phase 4 (US3 Edit/View)**: Depends on Phase 3 (RecipeDetailActivity reused for edit mode, RecipeRepository extended)
- **Phase 5 (Dashboard chip)**: Depends on Phase 4 (RecipeListActivity must exist)
- **Phase 6 (US4 Delete)**: Depends on Phase 4 (RecipeListActivity gets delete gesture)
- **Phase 7 (US2 Log Validation)**: Depends on Phase 3 (recipe must exist to log)
- **Phase 8 (Polish)**: Depends on all phases

### User Story Dependencies (within stories)

- Tests MUST fail (RED) before implementation begins
- Model (RecipeIngredient) before Repository
- Repository before Activity
- Layout XML before Activity
- Activity before AndroidManifest declaration

### Parallel Opportunities

- T002 + T003 (test stubs): parallel (different files)
- T011 + T014 + T015 + T016: parallel (model, layouts, strings — no dependencies)
- T017 + T018: T017 (adapter) can be written without the activity, then wired in T018
- T033 + T034: both Dashboard changes; T033 (XML) before T034 (Java wire-up)
- T040 + T041: parallel manual validations

---

## Parallel Example: Phase 2 Foundation Tests

```bash
# Launch both foundation test stubs in parallel (both RED initially):
Task: "Write RecipeDaoTest stub in app/src/test/java/com/nutritrack/app/db/RecipeDaoTest.java"
Task: "Write RecipeDetailValidationTest stub in app/src/test/java/com/nutritrack/app/ui/RecipeDetailValidationTest.java"
```

## Parallel Example: Phase 3 US1 Layouts + Model

```bash
# After T012 (RecipeRepository test passes), launch these in parallel:
Task: "Create RecipeIngredient.java model"
Task: "Create activity_recipe_detail.xml layout"
Task: "Create item_recipe_ingredient.xml layout"
Task: "Add recipe-builder strings to strings.xml"
```

---

## Implementation Strategy

### MVP First (User Stories 1 only)

1. Complete Phase 1: Setup verification
2. Complete Phase 2: Foundation (DB layer + DAO tests) — CRITICAL
3. Complete Phase 3: US1 Create Recipe
4. **STOP and VALIDATE**: Create a recipe via RecipeDetailActivity intent, confirm food_list + recipe_ingredients rows (SC-1)
5. Add Phase 5: Dashboard chip — full navigation flow accessible

### Incremental Delivery

1. Phase 2 complete → DB ready
2. Phase 3 complete → Create recipe works (US1 MVP)
3. Phase 5 complete → Dashboard chip added (full create flow navigable)
4. Phase 4 complete → Edit + list view works (US3)
5. Phase 6 complete → Delete works (US4)
6. Phase 7 complete → Logging validated (US2 — no code, automatic)

---

## Notes

- `FoodListDao.getAll()` must NOT be changed — recipes intentionally appear in Add Food search (US2 is free)
- `DB_VERSION` MUST equal the total number of migrations (V3RecipeIngredients → DB_VERSION=3); without this, `onUpgrade()` never fires on existing installs
- `REQUEST_ADD_INGREDIENT = 2001` must match in both `RecipeDetailActivity` and `MainActivity` — use the same constant
- `EXTRA_RECIPE_MODE` constant defined in both `FoodDetailActivity` and `MainActivity` — keep names identical
- `parseServings()` in `RecipeDetailActivity` reuses the same logic as `FoodDetailActivity.parseServings()` and `EditEntryActivity.parseServings()` — minimum 0.25 servings
- Editing a recipe does NOT retroactively change `food_entries` rows (food_name is stored as a string snapshot at log time)
