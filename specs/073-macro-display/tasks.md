# Tasks: Macro Totals Display

**Input**: Design documents from `/specs/073-macro-display/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, quickstart.md

**Tests**: Included per constitution TDD requirement (RED-GREEN-REFACTOR).

**Organization**: Tasks grouped by user story for independent implementation and testing.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2)
- Exact file paths included in descriptions

---

## Phase 1: Setup

**Purpose**: No project initialization needed — existing project, existing branch.

*(No tasks — project structure and dependencies already in place.)*

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Extend `DailyTotals` model with carbs and fat fields — MUST complete before either user story.

**⚠️ CRITICAL**: Both US1 and US2 depend on this phase.

### Tests

- [x] T001 Write unit tests for DailyTotals with carbs and fat fields in `app/src/test/java/com/nutritrack/app/model/DailyTotalsTest.java` — test constructor sets all 6 fields, test getters return correct values, test `zero()` returns 0 for all 6 fields. Tests MUST FAIL (RED) before T002.

### Implementation

- [x] T002 Add `carbs` and `fat` fields to `DailyTotals` in `app/src/main/java/com/nutritrack/app/model/DailyTotals.java` — add private final double fields, update constructor to accept 6 params, add `getCarbs()` and `getFat()` getters, update `zero()` to return 6 zeros. Run T001 tests — MUST PASS (GREEN).

**Checkpoint**: DailyTotals model extended. All downstream code will fail to compile until call sites are updated — this is expected and resolved in US1/US2 phases.

---

## Phase 3: User Story 1 — Dashboard Daily Macro Summary (Priority: P1) 🎯 MVP

**Goal**: Display daily total protein (g), carbs (g), and total fat (g) on the Dashboard alongside existing calories/fat-calories/fiber.

**Independent Test**: Navigate to Dashboard on any date with logged entries → carbs and fat display correct summed values. Navigate to a date with no entries → carbs and fat show 0g.

### Tests for User Story 1

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [x] T003 [US1] Write unit test for `FoodEntryDao.getDailyTotals()` verifying carbs and fat are aggregated with serving-count multiplier in `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java` — insert test entries with known carbohydrates/total_fat values and serving counts, assert `getDailyTotals()` returns correct sums. Test MUST FAIL (RED).
- [x] T004 [US1] Write unit test for `FoodEntryDao.getWeeklyTotals()` verifying carbs and fat are aggregated per day in `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java` — insert entries across multiple dates, assert each `DailyTotals` in returned list has correct carbs and fat. Test MUST FAIL (RED).

### Implementation for User Story 1

- [x] T005 [US1] Update `FoodEntryDao.getDailyTotals()` SQL in `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java` — add `COALESCE(SUM(serving_count * carbohydrates), 0) AS carbs` and `COALESCE(SUM(serving_count * total_fat), 0) AS fat` to SELECT; read new columns from cursor; pass to 6-param `DailyTotals` constructor. Run T003 — MUST PASS (GREEN).
- [x] T006 [US1] Update `FoodEntryDao.getWeeklyTotals()` SQL in `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java` — same SQL additions as T005 for the weekly grouped query; read new columns from cursor; pass to 6-param constructor. Run T004 — MUST PASS (GREEN).
- [x] T007 [US1] Add carbs and fat TextViews to Dashboard layout in `app/src/main/res/layout/activity_dashboard.xml` — add two new TextViews following the existing style of `textDashProtein` / `textDashFiber` in the nutrition summary card.
- [x] T008 [US1] Bind carbs and fat in `DashboardActivity.displayTotals()` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` — declare TextViews, find by ID in `onCreate`, format and set text in `displayTotals()` as `"Carbs: Xg"` and `"Fat: Xg"` (matching existing formatting pattern for protein/fiber).

**Checkpoint**: Dashboard shows all macros (calories, fat calories, protein, fiber, carbs, fat). Independently testable by opening Dashboard with logged entries.

---

## Phase 4: User Story 2 — Meal Detail Per-Meal Macro Summary (Priority: P2)

**Goal**: Display per-meal macro totals (protein g, carbs g, total fat g) in the summary row on the Meal Detail screen.

**Independent Test**: Open a meal with 2+ food entries → summary row shows correct summed carbs and fat. Open a meal with no entries → summary shows 0g or is hidden.

### Tests for User Story 2

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [x] T009 [US2] Write unit test for `MealTotalsService.compute()` verifying carbs and fat are summed from SheetEntry in `app/src/test/java/com/nutritrack/app/service/MealTotalsServiceTest.java` — create test SheetEntries with known `carbohydratesTotal` and `totalFatTotal`, assert `compute()` returns DailyTotals with correct carbs and fat sums. Test MUST FAIL (RED).

### Implementation for User Story 2

- [x] T010 [US2] Update `MealTotalsService.compute()` in `app/src/main/java/com/nutritrack/app/service/MealTotalsService.java` — add `carbs` and `fat` accumulators in the loop, sum `entry.getCarbohydratesTotal()` and `entry.getTotalFatTotal()`, pass to 6-param `DailyTotals` constructor. Run T009 — MUST PASS (GREEN).
- [x] T011 [US2] Add carbs and fat TextViews to MealDetail layout in `app/src/main/res/layout/activity_meal_detail.xml` — add two new TextViews following the existing style of `textMealProtein` / `textMealFiber` in the meal summary card.
- [x] T012 [US2] Bind carbs and fat in `MealDetailActivity.bindTotals()` in `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java` — declare TextViews, find by ID, format and set text in `bindTotals()` matching existing pattern.

**Checkpoint**: MealDetail shows per-meal macros. Independently testable by opening any meal with entries.

---

## Phase 5: Polish & Cross-Cutting Concerns

**Purpose**: Build verification and edge-case validation.

- [x] T013 Build and run all unit tests via `./gradlew testDebugUnitTest` — all tests green.
- [x] T014 Build debug APK via `./gradlew assembleDebug` — no compilation errors.
- [x] T015 Run quickstart.md validation — manually verify Dashboard and MealDetail display correct values for dates with and without entries.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Foundational (Phase 2)**: No dependencies — start immediately
- **US1 (Phase 3)**: Depends on Phase 2 (DailyTotals model)
- **US2 (Phase 4)**: Depends on Phase 2 (DailyTotals model) — does NOT depend on US1
- **Polish (Phase 5)**: Depends on US1 and US2

### User Story Dependencies

- **User Story 1 (P1)**: Can start after Phase 2 — no dependency on US2
- **User Story 2 (P2)**: Can start after Phase 2 — no dependency on US1
- US1 and US2 can be implemented in parallel

### Within Each User Story

- Tests MUST be written and FAIL before implementation
- DAO/Service changes before UI changes
- Layout XML before Activity binding

### Parallel Opportunities

- T003 and T004 can run in parallel (same file but independent test methods)
- T007 and T008 are sequential (layout before binding)
- T011 and T012 are sequential (layout before binding)
- US1 (Phase 3) and US2 (Phase 4) can run in parallel after Phase 2

---

## Parallel Example: After Phase 2

```text
# US1 and US2 can start simultaneously:
Agent A: T003 → T004 → T005 → T006 → T007 → T008  (Dashboard)
Agent B: T009 → T010 → T011 → T012                  (MealDetail)
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 2: Foundational (DailyTotals model)
2. Complete Phase 3: User Story 1 (Dashboard macros)
3. **STOP and VALIDATE**: Test Dashboard independently
4. Deploy/demo if ready

### Incremental Delivery

1. Phase 2 → DailyTotals model ready
2. Add US1 → Dashboard shows macros → Validate (MVP!)
3. Add US2 → MealDetail shows macros → Validate
4. Phase 5 → Full build verification

---

## Notes

- No schema migration needed — `carbohydrates` and `total_fat` columns already exist in `food_entries`
- `SheetEntry` already multiplies by serving count — no changes needed there
- Existing protein display includes a percentage; carbs and fat show grams only per FR-009
- Fat calories field is unaffected — "fat" here means total fat grams, not fat calories
