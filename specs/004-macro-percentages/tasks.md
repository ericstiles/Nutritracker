# Tasks: Protein & Fiber Percentage on Daily Total

**Input**: Design documents from `/specs/004-macro-percentages/`
**Prerequisites**: plan.md (required), spec.md (required), research.md, data-model.md

**Tests**: Included — constitution requires TDD (Red-Green-Refactor cycle).

**Organization**: Tasks grouped by user story for independent implementation and testing.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2)
- Include exact file paths in descriptions

---

## Phase 1: Setup

**Purpose**: No new project setup needed — this feature modifies existing files only.

No setup tasks required.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Add the shared percentage calculation method that both user stories depend on.

**⚠️ CRITICAL**: Both user stories depend on this calculation method.

- [ ] T001 Write failing test for `calculatePercentageOfCalories(int grams, int totalCalories)` with standard inputs (150g, 2000 cal → 30%) in `app/src/test/java/com/nutritrack/app/service/NutritionCalculatorTest.java`
- [ ] T002 Write failing test for zero-calorie edge case (150g, 0 cal → 0%) in `app/src/test/java/com/nutritrack/app/service/NutritionCalculatorTest.java`
- [ ] T003 Write failing test for rounding behavior (e.g., 33g, 2000 cal → 7% not 6.6%) in `app/src/test/java/com/nutritrack/app/service/NutritionCalculatorTest.java`
- [ ] T004 Implement `calculatePercentageOfCalories(int grams, int totalCalories)` in `app/src/main/java/com/nutritrack/app/service/NutritionCalculator.java` — formula: `Math.round((grams * 4.0 / totalCalories) * 100)`, return 0 if totalCalories is 0
- [ ] T005 Verify all tests from T001-T003 pass

**Checkpoint**: Percentage calculation is tested and working. User story implementation can begin.

---

## Phase 3: User Story 1 - View Protein Percentage of Daily Calories (Priority: P1) 🎯 MVP

**Goal**: Display protein as "Xg (Y%)" in the daily totals view.

**Independent Test**: Log foods with known protein/calorie values, verify displayed percentage matches expected calculation.

### Implementation for User Story 1

- [ ] T006 [US1] Update protein display in `DashboardActivity.java` to call `NutritionCalculator.calculatePercentageOfCalories()` with protein grams and total calories, format as "Xg (Y%)" in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`
- [ ] T007 [US1] Verify protein text view in `app/src/main/res/layout/activity_dashboard.xml` has sufficient width for the longer "Xg (Y%)" format — widen if needed
- [ ] T008 [US1] Verify zero-calorie display shows "0g (0%)" for protein when no food is logged

**Checkpoint**: Protein percentage is visible on the dashboard. MVP is deliverable.

---

## Phase 4: User Story 2 - View Fiber Percentage of Daily Calories (Priority: P2)

**Goal**: Display fiber as "Xg (Y%)" in the daily totals view.

**Independent Test**: Log foods with known fiber/calorie values, verify displayed percentage matches expected calculation.

### Implementation for User Story 2

- [ ] T009 [US2] Update fiber display in `DashboardActivity.java` to call `NutritionCalculator.calculatePercentageOfCalories()` with fiber grams and total calories, format as "Xg (Y%)" in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`
- [ ] T010 [US2] Verify fiber text view in `app/src/main/res/layout/activity_dashboard.xml` has sufficient width — widen if needed
- [ ] T011 [US2] Verify zero-calorie display shows "0g (0%)" for fiber when no food is logged

**Checkpoint**: Both protein and fiber percentages are visible on the dashboard.

---

## Phase 5: Polish & Cross-Cutting Concerns

- [ ] T012 Verify percentages update on dashboard refresh after adding/editing food entries
- [ ] T013 Test edge case: percentage exceeds 100% (data inconsistency) — confirm it displays as-is (e.g., "120%")

---

## Dependencies & Execution Order

### Phase Dependencies

- **Foundational (Phase 2)**: No dependencies — can start immediately
- **User Story 1 (Phase 3)**: Depends on Foundational (T004 must be complete)
- **User Story 2 (Phase 4)**: Depends on Foundational (T004 must be complete) — can run in parallel with US1
- **Polish (Phase 5)**: Depends on both user stories being complete

### User Story Dependencies

- **User Story 1 (P1)**: Can start after Foundational — no dependencies on US2
- **User Story 2 (P2)**: Can start after Foundational — no dependencies on US1. Can run in parallel with US1.

### Within Each User Story

- Tests written and FAIL before implementation (T001-T003 before T004)
- UI update (DashboardActivity) depends on calculation method existing
- Layout verification follows display code change

### Parallel Opportunities

- T001, T002, T003 can all be written in parallel (different test methods, same file but independent)
- US1 and US2 can be implemented in parallel after Foundational phase (different display fields in same files, but independent logic)

---

## Parallel Example: Foundational Tests

```bash
# Write all failing tests in parallel:
Task: "T001 - Test standard percentage calculation"
Task: "T002 - Test zero-calorie edge case"
Task: "T003 - Test rounding behavior"
```

## Parallel Example: User Stories

```bash
# After Foundational phase, both stories can proceed:
Task: "T006 [US1] - Update protein display"
Task: "T009 [US2] - Update fiber display"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 2: Foundational (calculation method + tests)
2. Complete Phase 3: User Story 1 (protein percentage)
3. **STOP and VALIDATE**: Verify protein shows "Xg (Y%)" on dashboard
4. Deploy if ready — fiber percentage can follow

### Incremental Delivery

1. Foundational → calculation method tested ✓
2. Add US1 → protein percentage visible → Deploy (MVP!)
3. Add US2 → fiber percentage visible → Deploy
4. Polish → edge cases verified → Final

---

## Notes

- [P] tasks = different files, no dependencies
- [Story] label maps task to specific user story
- Constitution requires TDD — tests written before implementation
- Total: 13 tasks (5 foundational, 3 per user story, 2 polish)
- This is a small, focused feature — most work is in the foundational calculation + tests
