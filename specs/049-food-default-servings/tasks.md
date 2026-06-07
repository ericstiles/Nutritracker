# Tasks: Per-Food Default Serving Count

**Input**: Design documents from `/specs/049-food-default-servings/`
**Prerequisites**: plan.md ✅ spec.md ✅ research.md ✅ data-model.md ✅ quickstart.md ✅

> **Key finding**: `food_list.default_servings` already exists in the schema and `FoodDetailActivity` already pre-populates the serving stepper from `food.getDefaultServings()`. US1 (pre-population) is **already implemented**. This feature adds only the missing write path: a DAO update method + a UI field to configure the default. Total diff: ~60 lines across 3 files.

---

## Phase 1: Setup

*No new project initialization required — existing Android + SQLite + Gradle structure is reused. No schema migration needed.*

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Add the DAO write method that US2 depends on and verify the full read round-trip for US1.

- [x] T001 Add `updateDefaultServings(String foodName, double value)` test to `app/src/test/java/com/nutritrack/app/db/FoodListDaoTest.java` — failing test: insert food with default_servings 1.0, call `updateDefaultServings("name", 8.0)`, call `getAll()`, assert `food.getDefaultServings() == 8.0`; also add read-back test confirming `FoodDetailActivity` pre-population logic (`> 0 ? value : 1.0` fallback when default is 0)
- [x] T002 Add `updateDefaultServings(String foodName, double value)` to `app/src/main/java/com/nutritrack/app/db/FoodListDao.java` — `ContentValues values = new ContentValues(); values.put("default_servings", value); db.update("food_list", values, "name = ?", new String[]{foodName});` — all T001 tests must pass

---

## Phase 3: User Story 1 — Pre-populate Serving Count from Stored Default (P1)

**Story goal**: When the user opens a food item, the serving count field shows the stored default instead of 1.0. This is already implemented in `FoodDetailActivity` line 93 (`currentServings = food.getDefaultServings() > 0 ? food.getDefaultServings() : 1.0`). This phase verifies the end-to-end round-trip is correct.

**Independent test**: Call `updateDefaultServings("Coffee", 8.0)` on a test DB, read Coffee back via `getAll()`, confirm `Food.getDefaultServings()` returns 8.0.

- [x] T003 [US1] Verify in `app/src/test/java/com/nutritrack/app/db/FoodListDaoTest.java` that the full write→read round-trip works: after `updateDefaultServings`, `getAll()` returns the updated `default_servings` value via `Food.getDefaultServings()` (this test likely already passes after T002; if so, mark complete)

---

## Phase 4: User Story 2 — Set Default Serving Count from Food Detail Screen (P2)

**Story goal**: A "Default Servings" input field appears in `FoodDetailActivity`. When the user enters a valid value (≥ 0.25), it saves immediately to the database via `FoodListDao.updateDefaultServings()`. The field pre-populates with the food's current default on open.

**Independent test**: Open a food, type 8 in the Default Servings field, close and reopen — verify serving stepper shows 8.

- [x] T004 [US2] Add "Default Servings" input to `app/src/main/res/layout/activity_food_detail.xml` — add below the Quick Picks section: a `TextView` label ("Default Servings") and a `TextInputLayout`/`EditText` with `android:id="@+id/editDefaultServings"`, `android:inputType="numberDecimal"`, hint "e.g. 8"
- [x] T005 [US2] Wire auto-save in `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java` — in `onCreate` after `setupQuickPicks()`: (1) find `editDefaultServings`, (2) pre-populate with `food.getDefaultServings() > 0 ? food.getDefaultServings() : ""` as a string, (3) add `TextWatcher.afterTextChanged`: parse text as double, if valid (≥ 0.25) call `new FoodListDao(DatabaseProvider.getDatabase(this)).updateDefaultServings(food.getName(), value)` and clear error; if invalid or empty, set error hint "Min 0.25"

---

## Phase 5: Polish

- [x] T006 Run `./gradlew test` — all unit tests (including updated `FoodListDaoTest`) must pass with no failures
- [x] T007 Run `./gradlew lint` — no new lint errors or warnings introduced by this feature

---

## Dependencies

```
T001 → T002 → T003 (verify round-trip)
T002 → T005 (US2 wiring needs the DAO method)
T004 → T005 (layout must exist before wiring)
T006, T007 (final, after all implementation tasks)
```

**Story dependency order**: US1 (pre-population) depends only on the existing data pipeline — already working. US2 depends on T002 (DAO method). T004 and T005 are sequential (layout before wiring).

---

## Parallel Execution

**T004 and T001 are parallel** — different files, no shared dependencies.

---

## Implementation Strategy

**MVP (single phase)**: T001 → T002 → T003 → T004 → T005 → T006 → T007

The feature is so minimal that all tasks run sequentially in one pass. No phased delivery needed — the entire change is ~60 lines across 3 files.

**Recommended order**: T001 (test) → T002 (DAO method, tests pass) → T003 (verify round-trip) → T004 (layout) → T005 (wiring) → T006 → T007
