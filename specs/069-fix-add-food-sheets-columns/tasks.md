# Tasks: Fix Add Food to List Sheets Column Mapping

**Input**: Design documents from `/specs/069-fix-add-food-sheets-columns/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/list-tab-row.md, quickstart.md

**Tests**: Included per constitution's TDD requirement (RED before GREEN).

**Organization**: Tasks are grouped by user story. Both stories touch the same single file
(`SheetsFoodRepository.java`) and its test file, so most tasks are sequential rather than
parallel.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files / no shared-file conflicts)
- **[Story]**: US1 or US2

## Path Conventions

- Production: `app/src/main/java/com/nutritrack/app/repository/SheetsFoodRepository.java`
- Tests: `app/src/test/java/com/nutritrack/app/repository/SheetsFoodRepositoryTest.java`

---

## Phase 1: Setup

*No setup needed — no new dependencies, no project structure changes (existing single
Android module, existing test framework).*

## Phase 2: Foundational

*No blocking prerequisites — both user stories fix the same single class
(`SheetsFoodRepository`), which already exists, and reuse existing `NewFoodListEntry`/`Food`
constructors with no model changes.*

---

## Phase 3: User Story 1 - Add a new food with full nutrition data (Priority: P1) 🎯 MVP

**Goal**: `addFoodToList()` writes a complete, correctly-ordered 17-column (A:Q) row to the
"List" tab, and `refreshFoodList()`/`parseRow()` read that row back into a `Food` with all
17 fields populated.

**Independent Test**: Per `quickstart.md` User Story 1 — add a food with all fields filled
with distinct non-zero values, verify every "List" tab column (A:Q), then refresh and
verify the parsed `Food` matches.

### Tests for User Story 1 ⚠️

> Write these tests FIRST in `SheetsFoodRepositoryTest.java`. Run `./gradlew test` and
> confirm they FAIL before starting implementation tasks.

- [X] T001 [US1] Add failing test `addFoodToList_appendsFullSeventeenColumnRowInCorrectOrder` in `app/src/test/java/com/nutritrack/app/repository/SheetsFoodRepositoryTest.java`: build a `NewFoodListEntry` with distinct non-zero values for every field, stub `mockValues.append(...)` to return a mocked `Sheets.Spreadsheets.Values.Append`, call `repo.addFoodToList(entry)`, capture the `ValueRange` passed to `append`, and assert: (a) the append range argument is `"List!A:Q"`, and (b) `capturedValueRange.getValues().get(0)` equals `entry.toRowValues()` exactly (same 17 values, same order). Also stub the spreadsheet/sort calls used by `sortFoodListByName` (as the existing `sortFoodListByName_*` tests do) so the call doesn't throw.

- [X] T002 [US1] Add failing test `parseRow_seventeenColumnRowPopulatesAllNutritionFields` in `app/src/test/java/com/nutritrack/app/repository/SheetsFoodRepositoryTest.java`: construct a 17-element `List<Object>` row matching the `contracts/list-tab-row.md` column layout (A:Q) with distinct non-zero values for every numeric field and a non-empty category in column B. Call `SheetsFoodRepository.parseRow(row)` and assert the returned `Food`'s `getName`, `getServingSize`, `getServingUnit`, `getCalories`, `getFatCalories`, `getProtein`, `getTotalFat`, `getSatFat`, `getCarbs` (net carbs), `getCarbohydrates`, `getFiber`, `getSugar`, `getCholesterol`, `getSodium`, `getPotassium`, and `getDefaultServings` all match the corresponding row values (columns C–Q per the contract).

### Implementation for User Story 1

- [X] T003 [US1] In `app/src/main/java/com/nutritrack/app/repository/SheetsFoodRepository.java`, replace the hand-built 9-value `row` in `addFoodToList()` with `entry.toRowValues()`, and change the `.append(spreadsheetId, "List!A:J", body)` call to use range `"List!A:Q"`. Remove the now-unused `fatCalories`/manual `row.add(...)` lines and the `ArrayList` import if it becomes unused.

- [X] T004 [US1] In `app/src/main/java/com/nutritrack/app/repository/SheetsFoodRepository.java`, change `FOOD_LIST_RANGE` from `"List!A2:J"` to `"List!A2:Q"`. Leave the existing `firstRow.size() < 9` validation and its error message as-is (it remains a correct minimum for legacy rows).

- [X] T005 [US1] In `app/src/main/java/com/nutritrack/app/repository/SheetsFoodRepository.java`, extend `parseRow(List<Object> row)`: at the top of the method, add a branch for `row.size() >= 17` that reads the full 17-column layout per `contracts/list-tab-row.md` (A=name index 0, C=servingSize index 2, D=defaultServings index 3, E=servingUnit index 4, F=calories index 5, G=fatCalories index 6, H=protein index 7, I=totalFat index 8, J=satFat index 9, K=netCarbs index 10, L=carbohydrates index 11, M=fiber index 12, N=sugar index 13, O=cholesterol index 14, P=sodium index 15, Q=potassium index 16; column B/category is read but not passed to `Food`) and constructs the result via the existing 17-arg `Food` constructor (`name, servingSize, servingUnit, calories, fatCalories, protein, totalFat, satFat, carbohydrates, netCarbs, fiber, sugar, cholesterol, sodium, potassium, defaultServings, isRecipe=false`). Preserve the existing `row.size() < 9 → null` check and the existing 9/10-column offset-detection logic unchanged for `row.size() < 17`. Wrap numeric parsing in the existing `toDouble`/`toDoubleOrZero` helpers and keep the existing `NumberFormatException` → `null` + log-warning behavior.

- [X] T006 [US1] Run `./gradlew test --tests "com.nutritrack.app.repository.SheetsFoodRepositoryTest"` and confirm T001 and T002 now PASS, and all pre-existing tests in this file (`sortFoodListByName_*`, `shouldParseValidRowIntoFood`, `shouldParseStringNumbersIntoDoubles`, `shouldReturnNullForRowWithTooFewColumns`, `shouldParseMultipleRows`, `shouldSkipInvalidRowsWhenParsingMultiple`, `shouldReturnEmptyListForEmptyRows`, `shouldParseTenColumnRowWithCategoryColumn`, `shouldParseMultipleTenColumnRows`, `shouldReadDefaultColumnValue`, `shouldDefaultToZeroWhenDefaultColumnIsBlank`, `deleteFoodFromList_*`) remain PASSING (regression check for legacy row parsing, FR-005 backward compatibility).

**Checkpoint**: User Story 1 fully functional — full nutrition data round-trips through
`addFoodToList()`/`parseRow()` via the 17-column A:Q "List" tab contract.

---

## Phase 4: User Story 2 - Add a food leaving optional fields blank (Priority: P2)

**Goal**: Fields left at their default (zero) value land as `0` in their correct columns
without shifting or corrupting other columns.

**Independent Test**: Per `quickstart.md` User Story 2 — add a food with several nutrient
fields left blank/zero, verify the "List" tab row shows `0` in exactly those columns and
correct values elsewhere.

### Tests for User Story 2 ⚠️

- [X] T007 [P] [US2] Add failing test `addFoodToList_writesZeroForUnsetOptionalFields` in `app/src/test/java/com/nutritrack/app/repository/SheetsFoodRepositoryTest.java`: build a `NewFoodListEntry` where several nutrient fields (e.g., sugar, cholesterol, sodium, potassium) are `0.0` and other fields (name, category, servingSize, measurement, calories, protein, totalFat, satFat, netCarbs, carbohydrates, fiber) are distinct non-zero values. Call `repo.addFoodToList(entry)`, capture the `ValueRange`, and assert the captured row equals `entry.toRowValues()` — specifically asserting the zero-valued columns (N, O, P, Q) are `0.0` (not null, not blank) and the non-zero columns retain their correct values/positions.

### Implementation for User Story 2

- [X] T008 [US2] Run `./gradlew test --tests "com.nutritrack.app.repository.SheetsFoodRepositoryTest"` and confirm T007 PASSES with no production code changes (it is covered by T003's switch to `entry.toRowValues()`, which already defaults unset numeric fields to `0.0` per `NewFoodListEntry`'s constructor — see `research.md` Decision 4 and `data-model.md` Validation Rules). If T007 fails, fix `SheetsFoodRepository.addFoodToList()` (T003) rather than the test.

**Checkpoint**: User Stories 1 and 2 both pass independently — full and partial nutrition
entries both write/read correctly via the 17-column A:Q contract.

---

## Phase 5: Polish & Cross-Cutting Concerns

- [X] T009 Run `./gradlew test` (full unit test suite) and confirm all tests pass.
- [X] T010 Run the `android-lint` check (per project mandatory hooks) and confirm PASS or PASS WITH WARNINGS (no new errors).
- [X] T011 Run the `java-code-review` check (per project mandatory hooks) on the diff to `SheetsFoodRepository.java` and `SheetsFoodRepositoryTest.java`, and address any CRITICAL/HIGH findings.
- [ ] T012 Manually walk through `quickstart.md` (User Story 1, User Story 2, and the legacy-row regression check) on a device/emulator with a connected Google Sheet, per `/deploy`.

---

## Dependencies & Execution Order

- **Setup / Foundational**: N/A (no tasks).
- **User Story 1 (T001–T006)**: No dependencies on other stories. T001–T002 (tests) before T003–T005 (implementation) before T006 (verify). T003, T004, T005 all edit the same file/method area and should be done sequentially, not in parallel.
- **User Story 2 (T007–T008)**: Depends on T003 (uses `entry.toRowValues()`) being complete. T007 is a new test in the same shared test file as T001/T002 — write it after T001/T002 are committed to avoid merge conflicts within the file, but it is otherwise independent of US1's assertions.
- **Polish (T009–T012)**: After both user stories complete.

## Parallel Execution Notes

Because both stories converge on `SheetsFoodRepository.java` and
`SheetsFoodRepositoryTest.java`, true parallelism is limited. The only safe parallel pair is
T001 and T002 (both new test methods, additive, low collision risk) — even then, prefer
adding them as sequential edits to the same file in one pass to avoid edit conflicts.

## Implementation Strategy

### MVP First (User Story 1 Only)

1. T001, T002 (RED)
2. T003, T004, T005 (GREEN)
3. T006 (verify, including regression)
4. **STOP and VALIDATE**: Run `quickstart.md` User Story 1 manually.

### Then User Story 2

5. T007 (RED — likely already GREEN given T003, confirming no regression)
6. T008 (verify)
7. Polish: T009–T012
