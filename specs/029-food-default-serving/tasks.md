# Tasks: Food Default Serving Value

**Input**: Design documents from `/specs/029-food-default-serving/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓, quickstart.md ✓

> **Note**: US1 (pre-fill serving stepper from food default) is already fully implemented.
> Only US2 (Default Serving field in Add Food form) requires code changes.

---

## Phase 1: Setup

**Purpose**: No project initialization needed — adding a field to an existing form. Skip to Phase 2.

*n/a — existing Android project, no new dependencies*

---

## Phase 2: Foundational (Blocking Prerequisite)

**Purpose**: Update `NewFoodListEntry` model to carry `defaultServings`. This is required before the UI can wire the field and before the unit test is meaningful.

**⚠️ Per TDD (constitution): write the failing test first, then implement.**

- [x] T001 [US2] Write failing unit test for `NewFoodListEntry.toRowValues()` in `app/src/test/java/com/nutritrack/app/model/NewFoodListEntryTest.java` — test that col D equals explicit `defaultServings` when provided, and equals `servingSize` when `defaultServings` is 0. Run `./gradlew test` and confirm test FAILS before proceeding.
- [x] T002 [US2] Update `app/src/main/java/com/nutritrack/app/model/NewFoodListEntry.java`: add `double defaultServings` field; update constructor from 15 to 16 params (insert `defaultServings` after `servingSize`); update `toRowValues()` to write `defaultServings > 0 ? defaultServings : servingSize` to col D (index 3) instead of `servingSize`; add `getDefaultServings()` getter. Run `./gradlew test` — T001 must now PASS.

**Checkpoint**: `NewFoodListEntry` model updated, unit test green.

---

## Phase 3: User Story 2 — Default Serving Field in Add Food Form (Priority: P2)

**Goal**: Add an optional "Default Serving" input field to the Add Food to List screen. When filled, the user-entered value is saved to col D of the food list. When blank, col D mirrors the serving size.

**Independent Test**: Open the Add Food to List screen, enter a food with Default Serving = `2`, save, verify col D = `2` in the Google Sheet, then select that food from a meal chip and confirm the stepper shows `2.0`.

### Implementation for User Story 2

- [x] T003 [P] [US2] Update `app/src/main/res/layout/activity_add_food_to_list.xml`: add a `TextInputLayout` + `TextInputEditText` with id `editDefaultServings`, hint text "Default Serving (optional)", `inputType="numberDecimal"`, placed immediately after the Serving Size / Measurement row (before the Nutrition section header).
- [x] T004 [US2] Update `app/src/main/java/com/nutritrack/app/ui/AddFoodToListActivity.java`: (1) add `private EditText editDefaultServings;` field; (2) add `editDefaultServings = findViewById(R.id.editDefaultServings);` in `initViews()`; (3) add `editDefaultServings` to the `numericFields` array in `applyNumericFilters()` so it gets the decimal filter and select-all-on-focus; (4) update `buildEntry()` to read `parseDouble(editDefaultServings)` and pass it as the 16th constructor argument to `NewFoodListEntry`.
- [x] T005 [US2] Update `buildEntry()` call site in `AddFoodToListActivity.java` to use the updated 16-param `NewFoodListEntry` constructor. Confirm `./gradlew assembleDebug` builds without errors.

**Checkpoint**: Add Food form has Default Serving field; saving a food writes the user's value to col D.

---

## Phase 4: Polish & Verification

**Purpose**: Confirm all tests pass and the end-to-end flow works.

- [x] T006 Run `./gradlew test` and confirm all unit tests pass (including `NewFoodListEntryTest`)
- [x] T007 Run `./gradlew installDebug` to build and deploy to emulator/device; manually verify: (1) Default Serving field appears in Add Food form; (2) saving with a value writes to col D; (3) saving without a value mirrors serving size to col D; (4) existing food selection still pre-fills stepper correctly.

---

## Dependencies & Execution Order

- **T001 → T002**: Test must be written (and failing) before model is updated
- **T002 → T003, T004**: Model must be updated before the activity can call the new constructor
- **T003 ∥ T004**: XML layout and Java wiring are in different files — can run in parallel
- **T004 → T005**: Both edit `AddFoodToListActivity.java` — run sequentially
- **T005 → T006 → T007**: Build, test, deploy in order

### Parallel Opportunities

- T003 (XML) and T004 (Java) can be done simultaneously since they are in different files

---

## Implementation Strategy

### MVP (all of US2 in one pass — small scope)

1. T001 — Write failing test
2. T002 — Update model (test goes green)
3. T003 + T004 in parallel — XML field + Java wiring
4. T005 — Fix constructor call
5. T006 + T007 — Verify and deploy

---

## Notes

- [P] tasks = different files, no dependencies between them
- [US2] label maps task to User Story 2 (only story with remaining work)
- US1 is already fully implemented — no tasks needed for it
- `NewFoodListEntry` constructor currently has 15 params; becomes 16 after T002
- `FoodListCache` uses Gson serialization — `Food.defaultServings` is already round-tripped correctly; no cache changes needed
