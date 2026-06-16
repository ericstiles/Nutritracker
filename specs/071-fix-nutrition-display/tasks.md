# Tasks: Fix Nutrition Display Bugs on Dashboard and Meal Pages

**Input**: Design documents from `/specs/071-fix-nutrition-display/`  
**Branch**: `071-fix-nutrition-display`  
**TDD**: All tasks follow RED → GREEN → REFACTOR. Write and run the failing test before implementing the fix.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: User story this task belongs to (US1–US4)
- Exact file paths in all descriptions

---

## Phase 1: Setup

**Purpose**: Confirm the test harness is green before making any changes

- [x] T001 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew :app:testDebugUnitTest` and confirm all existing tests pass — record current pass count as baseline

---

## Phase 2: Foundational — Fix `FoodEntryDao.getByDate()` (blocks US4 and Bug 3 fix)

**Purpose**: `getByDate()` currently returns `SheetEntry` with all-zero nutrition totals because the SQL omits all 12 snapshot columns. Every downstream fix depends on this query returning real values.

**⚠️ CRITICAL**: US4 (meal page) cannot be fixed until this phase is complete. The push fix (Phase 3) also depends on `getByDate()` returning populated `SheetEntry` objects.

**Independent Test**: After these tasks, `FoodEntryDaoTest.getByDate_includesNutritionSnapshot()` must pass (RED first, then GREEN).

- [x] T002 Write failing test `getByDate_includesNutritionSnapshot` in `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java`: insert a row with `dao.insert(date, "Food", 2.0, BREAKFAST, 100.0, 10.0, 20.0, 5.0, 2.0, 15.0, 12.0, 3.0, 1.0, 0.0, 100.0, 200.0)`; call `dao.getByDate(date).get(0)`; assert `entry.getCaloriesTotal() == 200.0` (100 × 2) and `entry.getFiberTotal() == 6.0` (3 × 2) and `entry.getSatFatTotal() == 4.0` (2 × 2); run test and confirm RED

- [x] T003 Fix `getByDate()` query in `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java` line 66: expand SELECT to include all 12 snapshot columns (`calories, fat_calories, protein, total_fat, sat_fat, carbohydrates, net_carbs, fiber, sugar, cholesterol, sodium, potassium`); in the cursor loop, change `new SheetEntry(foodName, servingCount, mealCategory, id)` to the 16-param constructor populating `caloriesTotal = servingCount * calories`, etc.; run test and confirm GREEN

**Checkpoint**: `FoodEntryDaoTest` all passing — user story work can now begin

---

## Phase 3: User Story 1 — Dashboard Shows Correct Calories (P1)

**Goal**: Dashboard calories total reflects actual entry values, not zero, even after a push-then-pull cycle.

**Root cause**: `SheetsEntryRepository.pushDayToSheets()` (line 889) creates `new FoodEntry(name, servings, meal)` — discarding all nutrition. On the next pull-from-Sheets, `hasSnapshot(e) = false`, falling back to the food-list where `calories` may be 0 or absent, ultimately storing 0 in `food_entries.calories`.

**Independent Test**: `pushDayToSheets_preservesNutritionValues` must pass. Push a populated SheetEntry; read back via `buildEntryRowValues`; assert calories column ≠ 0.

- [x] T004 [US1] Write failing test `pushDayToSheets_preservesNutritionValues` in `app/src/test/java/com/nutritrack/app/repository/SheetsEntryRepositoryTest.java`: create a `SheetEntry` with `caloriesTotal=200.0, servingCount=2.0` (200/2 = 100 cal/serving); call `SheetsEntryRepository.buildEntryRowValues(FoodEntry)` (static helper) via the existing test boundary — or, if buildEntryRowValues is not directly testable with a SheetEntry, write the test at the `toFoodEntry` round-trip level: create a `SheetEntry` with populated nutrition totals, convert via `SheetsMealSyncAdapter.toFoodEntry()`, verify `foodEntry.getCaloriesPerServing() == 100.0`; also write a test that verifies the 3-param `FoodEntry` path currently produces zero: create `new FoodEntry("x", 1.0, BREAKFAST)` and assert `getCaloriesPerServing() == 0.0` (should be GREEN immediately, confirming the bug); run all tests, confirm the round-trip test is RED

- [x] T005 [US1] Fix `pushDayToSheets()` in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java` line 889: replace `new FoodEntry(entry.getFoodName(), entry.getServingCount(), entry.getMealCategory())` with `new FoodEntry(entry.getFoodName(), entry.getServingCount(), entry.getMealCategory(), entry.getCaloriesTotal() / entry.getServingCount(), entry.getFatCaloriesTotal() / entry.getServingCount(), entry.getProteinTotal() / entry.getServingCount(), entry.getTotalFatTotal() / entry.getServingCount(), entry.getSatFatTotal() / entry.getServingCount(), entry.getCarbohydratesTotal() / entry.getServingCount(), entry.getNetCarbsTotal() / entry.getServingCount(), entry.getFiberTotal() / entry.getServingCount(), entry.getSugarTotal() / entry.getServingCount(), entry.getCholesterolTotal() / entry.getServingCount(), entry.getSodiumTotal() / entry.getServingCount(), entry.getPotassiumTotal() / entry.getServingCount())`; guard `entry.getServingCount() > 0` (fall back to 3-param constructor if servings ≤ 0); run tests and confirm GREEN

- [x] T006 [US1] Run full test suite and confirm all tests still pass

---

## Phase 4: User Story 2 — Dashboard Shows Correct Fiber, Not Saturated Fat (P1)

**Goal**: Dashboard fiber equals actual fiber; sat-fat value (11) does not appear in the fiber field.

**Root cause (to be pinpointed by failing test)**: `food_entries.fiber` stores the sat-fat value. This can happen via: (a) V6 migration backfill reading from a food_list.fiber column that contains sat_fat; (b) the food-list fallback in `SheetsMealSyncAdapter.toFoodEntry()` mapping sat_fat to the fiber position; or (c) the initial add-food insert storing sat_fat in the fiber column. The failing test below will reveal which path.

**Independent Test**: Insert a food with `sat_fat=11.0, fiber=22.0`; verify `food_entries.fiber = 22.0` (not 11.0) after insert; verify `getDailyTotals().getFiber() = 22.0`.

- [x] T007 [US2] Write failing test `fiberColumn_storesActualFiberNotSatFat` in `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java`: call `dao.insert("2026-06-15", "TestFood", 1.0, BREAKFAST, 200.0, 50.0, 10.0, 20.0, 11.0, 30.0, 25.0, 22.0, 5.0, 0.0, 0.0, 0.0)` (sat_fat=11.0 at position 9, fiber=22.0 at position 12); then query `db.rawQuery("SELECT sat_fat, fiber FROM food_entries WHERE food_name='TestFood'", null)`; assert `sat_fat == 11.0` and `fiber == 22.0`; also call `dao.getDailyTotals("2026-06-15")` and assert `totals.getFiber() == 22.0`; run test and observe pass/fail — if this test PASSES, the bug is not in FoodEntryDao.insert() and is upstream (V6 backfill or food-list fallback)

- [x] T008 [US2] Write failing test `toFoodEntry_mapsFieldsCorrectly` in `app/src/test/java/com/nutritrack/app/pubsub/SheetsMealSyncAdapterTest.java`: create a `SheetEntry` with `satFatTotal=11.0, fiberTotal=22.0, servingCount=1.0` (all-zero except satFat and fiber, so `hasSnapshot(e) = true`); call `SheetsMealSyncAdapter.toFoodEntry(entry, null)` (null foodListDao since snapshot present); assert `foodEntry.getSatFatPerServing() == 11.0` and `foodEntry.getFiberPerServing() == 22.0`; run test and observe pass/fail — if this test PASSES, the mapping in toFoodEntry is correct; note whether the fiber-column result is 11 or 22 to pinpoint the bug source

- [x] T009 [US2] Based on test results from T007/T008, fix the identified mapping error:
  - If T007 fails (FoodEntryDao.insert maps incorrectly): inspect the 16-param `insert()` ContentValues in `FoodEntryDao.java` lines 43-61 — verify that the `fiber` ContentValues key receives `fiberPerServing` and not `satFatPerServing`
  - If T008 fails (toFoodEntry maps incorrectly): inspect `SheetsMealSyncAdapter.toFoodEntry()` lines 117-124 — verify the order of getXxxTotal()/servings calls matches the FoodEntry constructor parameter order (totalFat, satFat, carbohydrates, netCarbs, fiber)
  - Apply the minimal fix, run all tests, confirm GREEN

- [x] T010 [US2] [P] Write additional test `getDailyTotals_fiberDistinctFromSatFat` in `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java`: insert two entries with `sat_fat=11.0, fiber=22.0` each; call `getDailyTotals()`; assert `totals.getFiber() == 44.0` and that fiber ≠ satFat total; run test and confirm GREEN

---

## Phase 5: User Story 3 — Dashboard Shows Correct Fat Calories (P2)

**Goal**: Dashboard fat calories equals the sum of fat-calorie snapshot values, not an incorrect derived value.

**Context**: fat_calories=712 on the dashboard points to the food-list fallback computing `totalFat * 9 ≈ 712`. After fixing Bug 3 (Phase 3), the next push will write correct fat_calories. The test below verifies the existing SQL aggregation is correct.

**Independent Test**: `getDailyTotals` returns `fat_calories == sum(fat_calories_per_serving × servings)`.

- [x] T011 [US3] Write failing test `getDailyTotals_fatCaloriesUsesSnapshotNotDerived` in `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java`: insert entry with `fat_calories=284.0, total_fat=31.5, servings=1.0`; call `getDailyTotals()`; assert `fatCalories == 284.0` (snapshot value), NOT `31.5 * 9 = 283.5`; run test — this should be GREEN (the SQL already reads the snapshot column) — if GREEN, add a note confirming the aggregation SQL is correct and the fix from Phase 3 is the only change needed for US3; if RED, investigate `getDailyTotals()` query

- [x] T012 [US3] Confirm Phase 3 fix (T005) fully resolves US3 by verifying that a push+pull round-trip preserves fat_calories: write test `pushRoundTrip_preservesFatCalories` in `SheetsEntryRepositoryTest.java` — create `SheetEntry` with `fatCaloriesTotal=284.0, servingCount=1.0`; verify `buildEntryRowValues` produces `284.0` at the fat_calories column index (index 1 in the 14-column output); run and confirm GREEN

---

## Phase 6: User Story 4 — Meal Page Shows Nutrition Values (P2)

**Goal**: Meal page shows non-zero nutrition totals and per-item previews from the entry snapshot, without any food-list lookup.

**Root cause**: (a) `FoodEntryDao.getByDate()` returned all-zero SheetEntry totals (fixed in Phase 2); (b) `MealTotalsService.compute()` returns zero when the `foods` list is empty; (c) `buildNutritionMap()` in `MealDetailActivity` does a food-list lookup by name.

**Independent Test**: `MealTotalsServiceTest.compute_fromEntrySnapshot_ignoresFoodList` must pass — a non-empty entries list with non-zero totals returns correct DailyTotals even when `foods` list is empty.

- [x] T013 [US4] Create `app/src/test/java/com/nutritrack/app/service/MealTotalsServiceTest.java`; write failing test `compute_fromEntrySnapshot_ignoresFoodList`: create a list with one `SheetEntry` that has `caloriesTotal=284.0, fatCaloriesTotal=100.0, proteinTotal=20.0, fiberTotal=22.0, servingCount=1.0`; call `MealTotalsService.compute(entries, Collections.emptyList())`; assert `result.getCalories() == 284.0`, `result.getFiber() == 22.0`; run test and confirm RED (current code returns zero when foods list is empty)

- [x] T014 [US4] Write failing test `compute_sumsMealEntryTotals` in `MealTotalsServiceTest.java`: create two SheetEntry objects — first with `caloriesTotal=100.0`, second with `caloriesTotal=150.0`; call `compute(entries, emptyList())`; assert `result.getCalories() == 250.0`; run and confirm RED

- [x] T015 [US4] Fix `MealTotalsService.compute()` in `app/src/main/java/com/nutritrack/app/service/MealTotalsService.java`: remove the `foods == null || foods.isEmpty()` early return; replace the `findFood(foods, name)` loop body with direct reads from `entry.getCaloriesTotal()`, `entry.getFatCaloriesTotal()`, `entry.getProteinTotal()`, `entry.getFiberTotal()`; remove the `findFood()` private method and the `Food` import since the food-list is no longer needed; run tests and confirm GREEN for T013 and T014

- [x] T016 [US4] Write failing test `buildNutritionMap_usesEntrySnapshotNotFoodList` in `app/src/test/java/com/nutritrack/app/ui/MealDetailActivityTest.java` (if UI test infrastructure exists) OR verify the behaviour via the existing Espresso test suite; if no UI test infrastructure, skip this task and add a comment noting that `buildNutritionMap` fix (T017) is validated by manual verification only

- [x] T017 [US4] Fix `buildNutritionMap()` in `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java` starting at line 200: replace the food-by-name lookup with direct construction of `NutritionPreview` from `SheetEntry` fields (`entry.getCaloriesTotal()`, `entry.getFatCaloriesTotal()`, `entry.getProteinTotal()`, `entry.getFiberTotal()`); the map key stays `entry.getRowIndex()`; remove the unused `foods` parameter pass to this method if the method signature can be safely changed (check all call sites at lines 176 and 307)

- [x] T018 [US4] Run full test suite; confirm all tests pass; note that `MealTotalsService.compute()` no longer depends on a food list so `loadEntriesAndTotals()` in `MealDetailActivity` can remove the `getFoodList()` call if it is no longer used elsewhere in that method

---

## Phase 7: Polish & Cross-Cutting

- [x] T019 [P] Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew :app:testDebugUnitTest` — confirm all tests pass and overall count is higher than the Phase 1 baseline
- [x] T020 [P] Review `MealDetailActivity.loadEntriesAndTotals()`: if `getFoodList()` is now only used by `buildNutritionMap()` and that method no longer needs it, remove the `List<Food> foods` fetch to eliminate an unnecessary SQLite round-trip
- [x] T021 Commit all changes with `fix: fix nutrition display — dashboard calories, fiber, fat-calories, and meal page totals`

---

## Dependencies

```
T001 (baseline)
  └─ T002 → T003 (Bug 1: getByDate foundation)
       ├─ T004 → T005 → T006 (US1: push fix)
       │    └─ T011 → T012 (US3: fat calories verification)
       ├─ T007 → T008 → T009 → T010 (US2: fiber fix)
       └─ T013 → T014 → T015 → T017 → T018 (US4: meal page)
T016 is independent (UI test, optional)
T019 → T020 → T021 (polish, must be last)
```

## Parallel Opportunities

Within US1 (Phase 3): T004 and T007 (different files — SheetsEntryRepositoryTest vs FoodEntryDaoTest) can be written in parallel.

Within US2+US3 (Phases 4–5): After T003, T007/T008 (US2 failing tests) and T011 (US3 verification test) can be written in parallel.

Within Phase 7: T019 and T020 can run in parallel.

## Implementation Strategy

**MVP**: Phase 2 + Phase 6 (Bugs 1 and 2) — fixes the meal page immediately with no Sheets dependency.  
**Full fix**: All phases in order — restores correct data for past entries pushed with the Bug 3 zero-nutrition issue.  
**Note**: Bug 4 (fiber=satFat) only affects data already corrupted by the V6 migration backfill or previous add-food cycles; fixing Bug 4's code path prevents future corruption but does not retroactively fix existing `food_entries` rows. If historical data correction is needed, a one-time `UPDATE food_entries SET fiber = (SELECT fl.fiber FROM food_list fl WHERE fl.name = food_entries.food_name)` re-backfill may be required after the mapping bug is fixed.
