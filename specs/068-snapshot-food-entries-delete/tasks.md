# Tasks: Snapshot Nutrition on Log & Enable Food List Deletion

**Input**: Design documents from `/specs/068-snapshot-food-entries-delete/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md

**Tests**: Included per project constitution (TDD is mandatory — write failing tests before implementation).

**Organization**: Tasks are grouped by user story (US1/US2/US3 from spec.md) to enable independent implementation and testing.

## Path Conventions

Single Android app module:
- Main source: `app/src/main/java/com/nutritrack/app/`
- Unit tests: `app/src/test/java/com/nutritrack/app/`
- Instrumented/integration tests: `app/src/androidTest/java/com/nutritrack/app/`

---

## Phase 1: Setup

**Purpose**: Extend the `Food` model with the 7 nutrients not yet exposed, so callers (logging flows, recipe ingredients) can read a complete 12-nutrient snapshot from a `Food` object.

- [x] T001 [P] Add `totalFat`, `satFat`, `carbohydrates`, `sugar`, `cholesterol`, `sodium`, `potassium` fields + getters to `app/src/main/java/com/nutritrack/app/model/Food.java`; add a new constructor overload accepting all 12 nutrients while keeping existing constructors for backward compatibility with existing call sites.
- [x] T002 [P] Update `cursorToFood(...)` in `app/src/main/java/com/nutritrack/app/db/FoodListDao.java` to read `total_fat`, `sat_fat`, `carbohydrates`, `sugar`, `cholesterol`, `sodium`, `potassium` from the cursor (columns already exist in `food_list`) and pass them into the new `Food` constructor from T001.

**Checkpoint**: `Food` objects returned by `FoodListDao` now carry all 12 nutrients needed for the snapshot.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Schema migration that both US1 (`food_entries` snapshot columns) and US2 (`recipe_ingredients.ingredient_name`) depend on.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete.

- [x] T003 Write a failing instrumented test in `app/src/androidTest/java/com/nutritrack/app/db/V6FoodEntryNutritionSnapshotMigrationTest.java` (in-memory SQLite via `SQLiteDatabase.create(null)`, following the 046 pattern) that: (a) runs migrations V1-V5 then inserts a `food_list` row and a `food_entries` row referencing it by name, plus a `recipe_ingredients` row referencing that `food_list` row by id; (b) runs V6; (c) asserts the 12 new `food_entries` columns exist and were backfilled from the matching `food_list` row's nutrition values; (d) asserts a `food_entries` row whose `food_name` has NO matching `food_list` row keeps all 12 new columns at `0`; (e) asserts `recipe_ingredients.ingredient_name` was backfilled from `food_list.name` via `ingredient_food_list_id`. Run it — it MUST fail (V6 doesn't exist yet).

  > Note: implemented as `app/src/test/java/com/nutritrack/app/db/V6FoodEntryNutritionSnapshotMigrationTest.java` (Robolectric unit test), matching the established `V2DailySnapshotMigrationTest` migration-test convention in this codebase rather than `androidTest`.
- [x] T004 Implement `app/src/main/java/com/nutritrack/app/db/migrations/V6FoodEntryNutritionSnapshot.java` implementing `Migration` (`getVersion()` returns `6`): `ALTER TABLE food_entries ADD COLUMN <col> REAL NOT NULL DEFAULT 0` for `calories, fat_calories, protein, total_fat, sat_fat, carbohydrates, net_carbs, fiber, sugar, cholesterol, sodium, potassium`; for each, run a correlated-subquery `UPDATE food_entries SET <col> = (SELECT fl.<col> FROM food_list fl WHERE fl.name = food_entries.food_name) WHERE EXISTS (SELECT 1 FROM food_list fl WHERE fl.name = food_entries.food_name)`; then `ALTER TABLE recipe_ingredients ADD COLUMN ingredient_name TEXT` and `UPDATE recipe_ingredients SET ingredient_name = (SELECT fl.name FROM food_list fl WHERE fl.id = recipe_ingredients.ingredient_food_list_id)`. Follow the structure of `V5WorkoutTime.java`.
- [x] T005 Register `V6FoodEntryNutritionSnapshot` in `app/src/main/java/com/nutritrack/app/db/MigrationRegistry.java` (add to the `Arrays.asList(...)` after `V5WorkoutTime`) and bump `DB_VERSION` from `5` to `6` in `app/src/main/java/com/nutritrack/app/db/NutriTrackDatabase.java`.
- [x] T006 Run the test from T003 — verify it now PASSES (GREEN).

**Checkpoint**: `food_entries` and `recipe_ingredients` schema is ready. User story implementation can now begin.

---

## Phase 3: User Story 1 - Logged meals keep their nutrition after a food is deleted (Priority: P1) 🎯 MVP

**Goal**: Capture a per-serving nutrition snapshot on every `food_entries` row at log time, and compute daily/weekly totals entirely from `food_entries` (no `food_list` dependency).

**Independent Test**: Log a meal, edit the source food's nutrition values, delete the source food, edit the entry's serving count — at every step the entry's displayed nutrition and the daily totals reflect only the original snapshot × current serving count (per quickstart.md US1).

### Tests for User Story 1 ⚠️

- [x] T007 [P] [US1] Write failing unit test in `app/src/test/java/com/nutritrack/app/model/FoodEntryTest.java` asserting `FoodEntry` exposes 12 per-serving nutrition getters (`getCaloriesPerServing()`, `getFatCaloriesPerServing()`, `getProteinPerServing()`, `getTotalFatPerServing()`, `getSatFatPerServing()`, `getCarbohydratesPerServing()`, `getNetCarbsPerServing()`, `getFiberPerServing()`, `getSugarPerServing()`, `getCholesterolPerServing()`, `getSodiumPerServing()`, `getPotassiumPerServing()`) returning values passed to a new constructor.
- [x] T008 [P] [US1] Write failing unit test in `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java` (in-memory SQLite) asserting `FoodEntryDao.insert(...)` with the extended signature persists all 12 nutrition columns on the inserted `food_entries` row, readable back via a raw query.
- [x] T009 [P] [US1] Add failing unit tests to `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java` asserting `getDailyTotals(date)` and `getWeeklyTotals(endDate)` compute `calories`/`fatCalories`/`protein`/`fiber` as `SUM(serving_count * <col>)` directly from `food_entries`, and that totals are unaffected when the corresponding `food_list` row is deleted or its values changed after the entry was inserted (no `food_list` join).

Run T007-T009 — all MUST fail before proceeding.

### Implementation for User Story 1

- [x] T010 [US1] In `app/src/main/java/com/nutritrack/app/model/FoodEntry.java`, add the 12 per-serving nutrition fields and getters from T007, and a new constructor `FoodEntry(String foodName, double actualServings, MealCategory mealCategory, <12 double params>)`. Keep the existing 3-arg constructor (delegating to the new one with zeros) for callers not yet updated.
- [x] T011 [US1] Extend `FoodEntryDao.insert(...)` in `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java` to accept the 12 per-serving nutrition values and persist them via `ContentValues` (column names match T004: `calories, fat_calories, protein, total_fat, sat_fat, carbohydrates, net_carbs, fiber, sugar, cholesterol, sodium, potassium`). Keep the old 4-arg signature delegating to the new one with zeros only if still referenced after T014/T015/T016 (otherwise remove it).
- [x] T012 [US1] Rewrite `getDailyTotals(String date)` in `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java` to `SELECT COALESCE(SUM(serving_count * calories),0) AS calories, COALESCE(SUM(serving_count * fat_calories),0) AS fat_calories, COALESCE(SUM(serving_count * protein),0) AS protein, COALESCE(SUM(serving_count * fiber),0) AS fiber FROM food_entries WHERE date = ?` — remove the `LEFT JOIN food_list`.
- [x] T013 [US1] Rewrite `getWeeklyTotals(String endDate)` in `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java` with the same `SUM(serving_count * <col>)` pattern as T012, grouped by `fe.date`, removing the `LEFT JOIN food_list`.
- [x] T014 [US1] Update `replaceAll(String date, List<FoodEntry> entries)` in `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java` to call the new 16-arg `insert(...)` (T011), passing `e.get*PerServing()` from each `FoodEntry`.
- [x] T015 [US1] Update `SqliteEntryRepository.insertEntry(FoodEntry entry, String tabName)` in `app/src/main/java/com/nutritrack/app/repository/SqliteEntryRepository.java` to call the new `entryDao.insert(...)` (T011), passing `entry.get*PerServing()`.
- [x] T016 [US1] In `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java`, update the `FoodEntry entry = new FoodEntry(food.getName(), servings, selectedMealCategory)` construction (manual + recipe logging share this path) to use the new 12-nutrient constructor, passing `food.getCalories()`, `food.getFatCalories()`, `food.getProtein()`, `food.getTotalFat()`, `food.getSatFat()`, `food.getCarbohydrates()`, `food.getCarbs()` (net carbs), `food.getFiber()`, `food.getSugar()`, `food.getCholesterol()`, `food.getSodium()`, `food.getPotassium()` — these are per-serving values from the `Food` object (T001/T002), satisfying FR-001/FR-002 for both manual foods and recipes (a recipe's `Food` already carries its own aggregated totals).

**Checkpoint**: User Story 1 is fully functional — run T007-T009 again (GREEN), then walk through quickstart.md US1 steps manually.

---

## Phase 4: User Story 2 - Permanently remove a food from the food list (Priority: P2)

**Goal**: Hard-delete a food list item with all-or-nothing semantics (Sheets + PubSub before local delete), and show "(deleted)" placeholders for removed recipe ingredients.

**Independent Test**: Delete an unused food item (disappears from list/search/Sheets, propagates via PubSub); delete an offline food item (fails, item remains); delete a food item used as a recipe ingredient (recipe shows "<Name> (deleted)", totals unchanged) — per quickstart.md US2.

### Tests for User Story 2 ⚠️

- [x] T017 [P] [US2] Write failing unit test in `app/src/test/java/com/nutritrack/app/service/FoodListSyncServiceTest.java` for `deleteFoodItem(...)`: (a) verify call order is `sheetsDeleter.delete()` → `notificationPort.publishChange()` → `localDeleter.delete()`; (b) verify that if `sheetsDeleter.delete()` throws, neither `publishChange` nor `localDeleter.delete()` is called and the exception propagates; (c) verify that if `notificationPort.publishChange()` throws `PublishException`, `localDeleter.delete()` is NOT called and the exception propagates (no longer swallowed).
- [x] T018 [P] [US2] Write failing unit tests in `app/src/test/java/com/nutritrack/app/db/RecipeDaoTest.java` (in-memory SQLite, post-V6 schema): `insertIngredient(recipeId, ingredientId, ingredientName, servingCount)` persists `ingredient_name`; `getIngredients(recipeId)` returns a `RecipeIngredient` with `deleted=false` and non-null `food` when the ingredient's `food_list` row exists, and `deleted=true`, `food=null`, `ingredientName` populated when the `food_list` row has been deleted.

Run T017-T018 — both MUST fail before proceeding.

### Implementation for User Story 2

- [x] T019 [US2] Reorder `deleteFoodItem(...)` in `app/src/main/java/com/nutritrack/app/service/FoodListSyncService.java`: call `sheetsDeleter.delete(foodName)` first, then (if `pubSubEnabled`) build the `ChangeEvent` and call `notificationPort.publishChange(event)` letting `PublishException` propagate (remove the `try/catch` that logs-and-swallows), then call `localDeleter.delete(foodName)` last. If `pubSubEnabled` is false, proceed directly from the Sheets delete to the local delete.
- [x] T020 [US2] In `app/src/main/java/com/nutritrack/app/model/RecipeIngredient.java`, make `food` nullable, add `ingredientName` (String, always populated) and `deleted` (boolean) fields with getters, and add a constructor `RecipeIngredient(Food food, String ingredientName, double servingCount, boolean deleted)`. Keep the existing `RecipeIngredient(Food food, double servingCount)` constructor delegating to the new one with `ingredientName = food.getName()` and `deleted = false`.
- [x] T021 [US2] Update `insertIngredient(...)` in `app/src/main/java/com/nutritrack/app/db/RecipeDao.java` to `insertIngredient(int recipeFoodListId, int ingredientFoodListId, String ingredientName, double servingCount)`, adding `values.put("ingredient_name", ingredientName)`.
- [x] T022 [US2] Update `getIngredients(int recipeFoodListId)` in `app/src/main/java/com/nutritrack/app/db/RecipeDao.java`: change `JOIN food_list fl` to `LEFT JOIN food_list fl`, add `ri.ingredient_name` to the `SELECT`, and construct each `RecipeIngredient` using the T020 constructor — when `fl.id` is NULL (check via `cursor.isNull(...)` on a `food_list`-only column like `fl.name`), pass `food = null`, `ingredientName = <ri.ingredient_name>`, `deleted = true`; otherwise build `Food` as before with `deleted = false` and `ingredientName = fl.name`.
- [x] T023 [US2] Update both call sites of `recipeDao.insertIngredient(...)` in `app/src/main/java/com/nutritrack/app/repository/RecipeRepository.java` (in `createRecipe` and `updateRecipe`) to pass `ri.getFood().getName()` as the new `ingredientName` argument.
- [x] T024 [US2] Update `app/src/main/java/com/nutritrack/app/ui/RecipeIngredientAdapter.java` to render `ri.getIngredientName() + " (deleted)"` (and disable/skip the tap-to-edit action) when `ri.isDeleted()` is true, otherwise render as today using `ri.getFood()`.
- [x] T025 [US2] In `app/src/main/java/com/nutritrack/app/ui/ManageFoodListActivity.java` and `app/src/main/res/layout/item_manage_food_list.xml`, add a per-row delete affordance (e.g. overflow/menu icon button) that shows a confirmation `AlertDialog` ("Delete '<name>'? This cannot be undone.") and, on confirm, invokes `FoodListSyncService.deleteFoodItem(...)` (T019) wired to the existing `FoodListDao.deleteByName`, `SheetsFoodRepository.deleteFoodFromList`, and `ChangeNotificationPort` (from 058/059/062). On success, remove the row from the adapter's list (FR-007).
- [x] T026 [US2] In `app/src/main/java/com/nutritrack/app/ui/ManageFoodListActivity.java`, catch exceptions from `FoodListSyncService.deleteFoodItem(...)` (T025) and show a `Toast`/dialog error message indicating the deletion did not complete and the item was not removed (FR-015), leaving the row in place.

**Checkpoint**: User Story 2 is fully functional — run T017-T018 again (GREEN), then walk through quickstart.md US2 steps manually (including the offline and recipe-ingredient cases).

---

## Phase 5: User Story 3 - Google Sheets meal log shows fixed nutrition values (Priority: P3)

**Goal**: Each per-date sheet entry row carries literal (non-formula) nutrition values per [[contracts/sheets-entry-row.md]], and the totals row sums those per-entry columns.

**Independent Test**: Log an entry, confirm its row has literal nutrition values in Sheets; edit/delete the source food and re-sync; confirm the previously-synced row is unchanged — per quickstart.md US3.

### Tests for User Story 3 ⚠️

- [x] T027 [P] [US3] Write failing unit test in `app/src/test/java/com/nutritrack/app/repository/SheetsEntryRepositoryTest.java` (mocked `Sheets` service per existing patterns in that test package) asserting `insertEntry(FoodEntry entry, String tabName)` writes a literal value range covering columns `B` through `O` of the target row: `B`=food name, `C`=serving count, `D`..`O` = each of the 12 `entry.get*PerServing()` values multiplied by `entry.getActualServings()`, in the order defined by [[contracts/sheets-entry-row.md]].

Run T027 — it MUST fail before proceeding.

### Implementation for User Story 3

- [x] T028 [US3] In `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`, change `insertEntry(...)`'s write range from `B{row}:C{row}` to `B{row}:O{row}` and build the row's value list as `[foodName, servingCount, calories, fatCalories, protein, totalFat, satFat, carbohydrates, netCarbs, fiber, sugar, cholesterol, sodium, potassium]` where each nutrition value is `entry.get*PerServing() * entry.getActualServings()`, per [[contracts/sheets-entry-row.md]].
- [x] T029 [US3] In `app/src/main/java/com/nutritrack/app/model/SheetEntry.java`, add the 12 per-entry nutrition total fields (already-multiplied values, matching columns D:O) with getters, and a constructor overload accepting them; keep the existing constructor delegating with zeros for callers not yet updated.
- [x] T030 [US3] Update `parseEntries(...)` in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java` to read columns `A:O` (was `A:C`) and populate the 12 new `SheetEntry` fields from columns D:O (T029), defaulting to `0` for rows where those columns are blank (pre-068 rows not yet carrying snapshot values). Update the corresponding range strings (`date + "!A:C"` → `date + "!A:O"`) in `getEntries`, `loadDailyData`, and any other read paths in this file that fetch entry rows.
- [x] T031 [US3] Update `updateEntry(...)` in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`: in the "same meal" branch, no change needed (only `C` changes); in the "different meal" branch, when clearing the old row extend the cleared range from `B{row}:C{row}` to `B{row}:O{row}`, and when writing to the new row extend the write range from `B{row}:C{row}` to `B{row}:O{row}`, carrying `oldEntry`'s 12 nutrition values (T029) through to the new row unchanged.
- [x] T032 [US3] Update `deleteEntry(...)` in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java` to clear `B{row}:O{row}` instead of `B{row}:C{row}`.
- [x] T033 [US3] In `ensureDailyTabExists(...)` in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`, after duplicating the "Base" tab for a new date, overwrite the totals row (`E3:N3` → extend to `D3:O3` if needed to match T028's columns) with `SUM` formulas over each meal section's per-entry `D:O` columns, replacing any `List`-tab-referencing formula inherited from "Base" (FR-010/FR-011).
- [x] T034 [US3] Update `app/src/main/java/com/nutritrack/app/pubsub/SheetsMealSyncAdapter.java` (`toFoodEntries`) and the sync path in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` (~line 564) that construct `new FoodEntry(e.getFoodName(), e.getServingCount(), e.getMealCategory())` from a `SheetEntry`: use the new `FoodEntry` constructor (T010), passing `e.get*Total() / e.getServingCount()` (converting T029's per-entry totals back to per-serving) when `e.getServingCount() > 0` and the sheet row carried non-zero D:O values; otherwise fall back to a `FoodListDao` lookup by `e.getFoodName()` (same backfill pattern as T004) for rows synced before this feature shipped.

**Checkpoint**: User Story 3 is fully functional — run T027 again (GREEN), then walk through quickstart.md US3 steps manually.

---

## Final Phase: Polish & Cross-Cutting Concerns

- [x] T035 [P] Run the full unit test suite (`./gradlew testDebugUnitTest`) and instrumented suite (`./gradlew connectedDebugAndroidTest`) — all tests including T003/T006-T009/T017-T018/T027 must pass.
- [x] T036 Walk through the "Backfill Verification (FR-013)" section of `quickstart.md`: upgrade a pre-068 database (DB_VERSION 5) through V6 and confirm a pre-existing `food_entries` row's nutrition/totals are unchanged after the upgrade.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — can start immediately.
- **Foundational (Phase 2)**: Independent of Phase 1 but both must complete before any user story phase begins (T011/T016 need T001/T002's `Food` getters; T011/T021 need T004's new columns).
- **User Story 1 (Phase 3)**: Depends on Phase 1 + Phase 2.
- **User Story 2 (Phase 4)**: Depends on Phase 2 (T021/T022 need `recipe_ingredients.ingredient_name` from T004). Independent of Phase 3.
- **User Story 3 (Phase 5)**: Depends on Phase 3 (T028/T034 use the `FoodEntry` per-serving getters from T010 and `entry.getActualServings()`).
- **Polish (Final Phase)**: Depends on all desired user stories being complete.

### User Story Dependencies

- **US1 (P1)**: No dependencies on US2/US3 — can be delivered as MVP on its own.
- **US2 (P2)**: No dependencies on US1's snapshot work for its core delete flow (T019, T025, T026); the recipe-ingredient sub-feature (T020-T024) only needs Phase 2's `ingredient_name` column.
- **US3 (P3)**: Builds on US1's `FoodEntry`/snapshot getters (T010) — implement after US1.

### Within Each User Story

- Tests (T007-T009, T017-T018, T027) MUST be written and FAIL before their corresponding implementation tasks.
- Model changes before DAO changes before repository/service changes before UI changes.

### Parallel Opportunities

- T001 and T002 (Phase 1) can run in parallel.
- T007, T008, T009 (US1 tests) can run in parallel (different assertions, but T008/T009 share a file — coordinate or split into separate methods written together).
- T017 and T018 (US2 tests) can run in parallel — different files.
- T035 can run anytime after all desired stories are complete.

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1 (Setup) + Phase 2 (Foundational).
2. Complete Phase 3 (US1).
3. **STOP and VALIDATE**: Run quickstart.md US1 steps — confirm snapshot capture and totals recompute work end-to-end.
4. This alone delivers the core "don't lose nutrition history" guarantee (FR-001 through FR-004, FR-014), even before deletion (US2) exists.

### Incremental Delivery

1. Setup + Foundational → schema and `Food` model ready.
2. US1 → snapshot capture + totals recompute (MVP).
3. US2 → hard delete with Sheets/PubSub cascade + recipe "(deleted)" placeholders.
4. US3 → Sheets per-entry literal nutrition columns (depends on US1's `FoodEntry` shape).
5. Polish → full test run + backfill verification.
