# Tasks: Fix Push Button Writing Zero Nutrition Values to Sheets

**Input**: Design documents from `/specs/070-fix-push-nutrition-zeros/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/push-day-to-sheets-row.md, quickstart.md

**Tests**: Included per constitution's TDD requirement (RED before GREEN) and explicit user instruction.

**Organization**: Single user story (P1). Tasks are grouped by file: `FoodEntryDao`/`FoodEntryDaoTest`
(root cause #1) and `SheetsEntryRepository`/`SheetsEntryRepositoryTest` (root cause #2). The two
groups touch different files and are independent of each other, but each group's test must
precede its implementation.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files / no shared-file conflicts)
- **[Story]**: US1 (only user story — see spec.md)

## Path Conventions

- Production: `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java`,
  `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`
- Tests: `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java`,
  `app/src/test/java/com/nutritrack/app/repository/SheetsEntryRepositoryTest.java`

---

## Phase 1: Setup

*No setup needed — no new dependencies, no project structure changes.*

## Phase 2: Foundational

*No blocking prerequisites — both fix areas (`FoodEntryDao`, `SheetsEntryRepository`) are
independent existing classes with no model changes required (`SheetEntry`'s 15-arg constructor
and `*Total` getters already exist).*

---

## Phase 3: User Story 1 - Push button writes real nutrition totals to the daily Sheet (Priority: P1) 🎯 MVP

**Goal**: `FoodEntryDao.getByDate()` returns `SheetEntry`s with correct non-zero `*Total`
nutrition fields (per-serving × serving_count), and `SheetsEntryRepository.pushDayToSheets()`
writes those totals to columns D:O of the daily Sheet tab via a new
`buildEntryRowValues(SheetEntry)` overload.

**Independent Test**: Per `quickstart.md` User Story 1 — log a food entry with known
non-zero nutrition values and serving count > 1, tap "Push," and verify columns D:O in the
day's Sheet tab equal per-serving value × serving count.

### Tests for User Story 1 ⚠️

> Write these tests FIRST. Run `./gradlew test` and confirm they FAIL before starting
> implementation tasks.

- [X] T001 [P] [US1] Add failing test `getByDate_returnsSheetEntryWithNonZeroNutritionTotals` in `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java`: call `dao.insert("2026-05-17", "Banana", 2.0, MealCategory.BREAKFAST, 105, 3.6, 1.3, 0.4, 0.1, 27, 24, 3.1, 14, 0, 1, 422)` (per-serving values, matching the existing `insertEntry_buildsLiteralNutritionRowValuesForBThroughO` fixture in `SheetsEntryRepositoryTest`), call `List<SheetEntry> entries = dao.getByDate("2026-05-17")`, get the single entry, and assert: `getCaloriesTotal()==210.0`, `getFatCaloriesTotal()==7.2`, `getProteinTotal()==2.6`, `getTotalFatTotal()==0.8`, `getSatFatTotal()==0.2`, `getCarbohydratesTotal()==54.0`, `getNetCarbsTotal()==48.0`, `getFiberTotal()==6.2`, `getSugarTotal()==28.0`, `getCholesterolTotal()==0.0`, `getSodiumTotal()==2.0`, `getPotassiumTotal()==844.0` (each within 0.001 delta — i.e., per-serving value × 2.0 serving count).

- [X] T002 [P] [US1] Add failing test `buildEntryRowValues_sheetEntry_returnsTotalsDirectlyForBThroughO` in `app/src/test/java/com/nutritrack/app/repository/SheetsEntryRepositoryTest.java`: construct a `SheetEntry` via its 15-arg constructor with `foodName="Banana"`, `servingCount=2.0`, `mealCategory=MealCategory.BREAKFAST`, `rowIndex=1`, and totals `210.0, 7.2, 2.6, 0.8, 0.2, 54.0, 48.0, 6.2, 28.0, 0.0, 2.0, 844.0` (matching T001's expected totals). Call `List<Object> row = SheetsEntryRepository.buildEntryRowValues(entry)` (new `SheetEntry` overload — will not compile until T004 adds it) and assert `row.size()==14` and each element equals, in order: `"Banana"`, `2.0`, then the 12 totals above in D:O order (per `contracts/push-day-to-sheets-row.md`), each numeric value compared with `0.001` delta.

### Implementation for User Story 1

- [X] T003 [US1] In `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java`, modify `getByDate(String date)`: extend the `SELECT` to `SELECT id, food_name, serving_count, meal_category, calories, fat_calories, protein, total_fat, sat_fat, carbohydrates, net_carbs, fiber, sugar, cholesterol, sodium, potassium FROM food_entries WHERE date = ? ORDER BY id`. For each row, read the 12 nutrition columns as `double` via `cursor.getDouble(cursor.getColumnIndexOrThrow(...))`, then construct `new SheetEntry(foodName, servingCount, mealCategory, id, calories * servingCount, fatCalories * servingCount, protein * servingCount, totalFat * servingCount, satFat * servingCount, carbohydrates * servingCount, netCarbs * servingCount, fiber * servingCount, sugar * servingCount, cholesterol * servingCount, sodium * servingCount, potassium * servingCount)` using the existing 15-arg `SheetEntry` constructor. Run T001 and confirm it now PASSES.

- [X] T004 [US1] In `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`, add a new package-private static overload `static List<Object> buildEntryRowValues(SheetEntry entry)` near the existing `buildEntryRowValues(FoodEntry entry)` (around line 594). It MUST return a 14-element `List<Object>` via `Arrays.asList(entry.getFoodName(), entry.getServingCount(), entry.getCaloriesTotal(), entry.getFatCaloriesTotal(), entry.getProteinTotal(), entry.getTotalFatTotal(), entry.getSatFatTotal(), entry.getCarbohydratesTotal(), entry.getNetCarbsTotal(), entry.getFiberTotal(), entry.getSugarTotal(), entry.getCholesterolTotal(), entry.getSodiumTotal(), entry.getPotassiumTotal())` — no multiplication, per `contracts/push-day-to-sheets-row.md`. Add a one-line Javadoc comment distinguishing it from the `FoodEntry` overload (totals are pre-computed). Run T002 and confirm it now PASSES.

- [X] T005 [US1] In `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`, refactor `insertEntry(FoodEntry entry, String tabName)` (lines ~137-171): extract the row-placement and write logic (the `values.get(spreadsheetId, tabName + "!A:C")` call, `findInsertRow`, optional `insertBlankRow`, and the final `values.update(...)` to `tabName!B{row}:O{row}`) into a new private helper method `private void writeEntryRow(List<Object> rowValues, MealCategory mealCategory, String tabName) throws Exception`. `insertEntry(FoodEntry, String)` then becomes: build `mealLabel`/log line, call `writeEntryRow(buildEntryRowValues(entry), entry.getMealCategory(), tabName)`. Preserve all existing `Log.d` messages' content as closely as possible (move them into `writeEntryRow` using the passed `mealCategory`/`tabName`/`rowValues`).

- [X] T006 [US1] In `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`, modify `pushDayToSheets(String date, List<SheetEntry> entries)` (lines ~869-892): replace the loop body `insertEntry(new FoodEntry(entry.getFoodName(), entry.getServingCount(), entry.getMealCategory()), date);` with `writeEntryRow(buildEntryRowValues(entry), entry.getMealCategory(), date);` (using the helper from T005 and the new `SheetEntry` overload from T004). Remove the now-unused `FoodEntry` import if no longer referenced elsewhere in the file (it is still used by `buildEntryRowValues(FoodEntry)` and `insertEntry(FoodEntry, String)`, so the import will remain — verify before removing).

- [X] T007 [US1] Run `./gradlew test --tests "com.nutritrack.app.db.FoodEntryDaoTest" --tests "com.nutritrack.app.repository.SheetsEntryRepositoryTest"` and confirm T001 and T002 PASS, and all pre-existing tests in both files remain PASSING — especially `insertEntry_buildsLiteralNutritionRowValuesForBThroughO` (regression check that `buildEntryRowValues(FoodEntry)` is unchanged) and all existing `FoodEntryDaoTest` tests (`getByDate` shape/ordering tests, `shouldComputeDailyTotalsFromSnapshot`, etc.).

**Checkpoint**: User Story 1 fully functional — `getByDate()` returns real nutrition totals,
and `pushDayToSheets()` writes them to columns D:O via `buildEntryRowValues(SheetEntry)`.

---

## Phase 4: Polish & Cross-Cutting Concerns

- [X] T008 Run `./gradlew test` (full unit test suite) and confirm all tests pass.
- [X] T009 Run the `android-lint` check (per project mandatory hooks) and confirm PASS or PASS WITH WARNINGS (no new errors).
- [X] T010 Run the `java-code-review` check (per project mandatory hooks) on the diff to `FoodEntryDao.java`, `SheetsEntryRepository.java`, `FoodEntryDaoTest.java`, and `SheetsEntryRepositoryTest.java`, and address any CRITICAL/HIGH findings.
- [X] T011 Manually walk through `quickstart.md` (User Story 1, multi-entry check, re-push regression, zero-value entry regression) on a device/emulator with a connected Google Sheet, per `/deploy`.

---

## Dependencies & Execution Order

- **Setup / Foundational**: N/A (no tasks).
- **User Story 1 (T001–T007)**: T001 and T002 (RED tests) can run in parallel — different
  files. T003 depends on T001 (implements the DAO fix that makes T001 pass). T004 depends on
  T002 (implements the row-builder overload that makes T002 pass). T005 depends on T004 (the
  refactor extracts logic that T006 reuses; T004 must exist first so `writeEntryRow` can be
  called by both). T006 depends on T005 and T004. T007 depends on T003 and T006.
- **Polish (T008–T011)**: After User Story 1 complete.

## Parallel Execution Notes

T001 (`FoodEntryDaoTest`) and T002 (`SheetsEntryRepositoryTest`) are additive new tests in
different files with no shared state — write them in parallel. T003 (DAO fix) and
T004 (new `buildEntryRowValues(SheetEntry)` overload) are also in different files and can be
implemented in parallel once their respective RED tests (T001/T002) are written. T005/T006
must be sequential (same file, same method area) and depend on T004.

## Implementation Strategy

### MVP (only story)

1. T001, T002 (RED — write and run, confirm both FAIL)
2. T003, T004 (GREEN for T001/T002 — implement DAO read and new row-builder overload)
3. T005, T006 (wire `pushDayToSheets` to use the new overload via extracted helper)
4. T007 (verify, including regression)
5. Polish: T008–T011
