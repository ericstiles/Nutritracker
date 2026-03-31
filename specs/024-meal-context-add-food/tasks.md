# Tasks: Meal-Context Add Food Flow and UI Density

**Input**: Design documents from `/specs/024-meal-context-add-food/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, quickstart.md ✅

**Note**: The meal-context Add Food flow (US1 + US2) is already fully implemented. Only 3 XML layout attribute changes remain (US3). Tasks focus on verifying the implemented flow and completing the layout gaps.

---

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete tasks)
- **[Story]**: Which user story this task belongs to

---

## Phase 1: Setup

- [x] T001 Verify existing implementation: confirm meal-context Add Food flow is working in `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java`, `MainActivity.java`, `FoodDetailActivity.java`, and `DashboardActivity.java`

---

## Phase 2: User Story 1 — Add Food Directly from a Meal (Priority: P1) 🎯 MVP

**Goal**: Users can tap "Add Food" from a Meal Detail screen and be returned there automatically after a successful add, with no redundant meal selection step.

**Independent Test**: From MealDetailActivity for Breakfast, tap Add Food, select a food, confirm — verify auto-return to MealDetailActivity with no meal chip selector shown.

- [x] T002 [US1] Verify `MealDetailActivity.java` has Add Food button launching `MainActivity` with `meal_category` and `finish_after_add=true` extras in `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java`
- [x] T003 [US1] Verify `MainActivity.java` reads `finish_after_add` and calls `finish()` on `RESULT_OK` from `FoodDetailActivity` in `app/src/main/java/com/nutritrack/app/ui/MainActivity.java`
- [x] T004 [US1] Verify `FoodDetailActivity.java` hides `mealSelectionGroup` when `meal_category` extra is present and calls `setResult(RESULT_OK)` before `finish()` in `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java`

---

## Phase 3: User Story 2 — No Add Food on Dashboard (Priority: P2)

**Goal**: Dashboard has no global Add Food button — meal chips are the only entry point for adding food.

**Independent Test**: Open Dashboard and confirm no Add Food button exists at any scroll position.

- [x] T005 [US2] Verify `DashboardActivity.java` has no Add Food button and `activity_dashboard.xml` has no `btnAddFood` view in `app/src/main/res/layout/activity_dashboard.xml`

---

## Phase 4: User Story 3 — Denser UI Layout (Priority: P3)

**Goal**: All screens use 8dp root padding, 4dp row margins, 8dp card padding, 15sp nutrition labels, and 32dp stepper buttons.

**Independent Test**: Open FoodDetailActivity — nutrition labels show at 15sp and stepper buttons are visibly compact (32dp height). Open MainActivity — search field area is not cramped.

- [ ] T006 [US3] Change root `LinearLayout` `android:padding` from `16dp` to `8dp` in `app/src/main/res/layout/activity_main.xml` (line 6)
- [ ] T007 [P] [US3] Change all nutrition card label `TextView` `android:textSize` from `16sp` to `15sp` in `app/src/main/res/layout/activity_food_detail.xml` (lines ~85, 91, 107, 113, 129, 135) — do NOT change serving size display (18sp) or stepper button text (20sp)
- [ ] T008 [P] [US3] Change both stepper `ImageButton` `android:layout_height` from `48dp` to `32dp` in `app/src/main/res/layout/activity_food_detail.xml` (lines ~38, 55)

---

## Final Phase: Polish & Verification

- [ ] T009 Run unit test suite and confirm all pass: `./gradlew test` in repo root
- [ ] T010 Run connected Espresso tests and confirm no regressions: `./gradlew connectedAndroidTest` (requires connected device or emulator)
- [ ] T011 Manual verification per quickstart.md scenarios 1–6: build and install on device, walk through all 6 scenarios
- [ ] T012 Delete backlog spec `specs/_backlog/021-meal-add-food-flow/` — superseded by this spec
- [ ] T013 Commit all changes: `feat: complete UI density layout fixes for meal-context add food spec`

---

## Dependencies

```
T001 (verify existing implementation)
  ├── T002 (verify MealDetailActivity — US1)
  ├── T003 (verify MainActivity — US1)
  ├── T004 (verify FoodDetailActivity — US1)
  └── T005 (verify Dashboard — US2)

T006 (activity_main.xml padding — US3)
T007 (activity_food_detail.xml text sizes — US3, parallel with T008)
T008 (activity_food_detail.xml button heights — US3, parallel with T007)

T009, T010, T011 — final verification, must follow T006–T008
T012, T013 — cleanup and commit
```

## Parallel Execution

- **T002, T003, T004, T005** — all are read-only verification tasks in different files; can run in parallel
- **T006, T007, T008** — T007 and T008 are in the same file (`activity_food_detail.xml`); do them sequentially. T006 is in a different file and can be done in parallel with T007+T008
- **T009, T010** — unit and Espresso tests can be initiated in parallel

## Implementation Strategy

**MVP** (US1 + US2 already done): T001 → T002 → T003 → T004 → T005

**Full delivery**: adds T006–T008 (3 layout attribute changes) then T009–T013 (verification and cleanup).

Total remaining implementation: 3 XML attribute edits across 2 files.
