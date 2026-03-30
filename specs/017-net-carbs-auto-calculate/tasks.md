# Tasks: Net Carbs Auto-Calculate

**Input**: Design documents from `/specs/017-net-carbs-auto-calculate/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, quickstart.md ✓

**Note**: Implementation is already complete. This task set adds 3 missing tests to reach 80% coverage of all acceptance scenarios and edge cases.

## Format: `[ID] [P?] [Story] Description`

---

## Phase 1: Setup

- [ ] T001 Audit existing 4 tests in `app/src/androidTest/java/com/nutritrack/app/ui/AddFoodToListActivityTest.java` against the 6 acceptance scenarios in spec.md — confirm which scenarios lack coverage

---

## Phase 2: User Story 1 — Net Carbs Auto-Calculate (Priority: P1) 🎯

**Goal**: All 6 acceptance scenarios and edge cases are covered by tests. 80%+ coverage on `setupNetCarbsAutoCompute()` logic.

**Independent Test**: Run `AddFoodToListActivityTest` suite — all tests pass, no acceptance scenario is untested.

### Tests for User Story 1 (TDD — write first, must FAIL or confirm pass)

- [ ] T002 [P] [US1] Write Espresso test: Net Carbs recalculates when Carbohydrates changes (scenario 3) in `app/src/androidTest/java/com/nutritrack/app/ui/AddFoodToListActivityTest.java`
- [ ] T003 [P] [US1] Write Espresso test: Net Carbs unchanged when Fiber is empty (scenario 6 / FR-004) in `app/src/androidTest/java/com/nutritrack/app/ui/AddFoodToListActivityTest.java`
- [ ] T004 [P] [US1] Write Espresso test: Net Carbs calculates correctly with decimal values (edge case) in `app/src/androidTest/java/com/nutritrack/app/ui/AddFoodToListActivityTest.java`
- [ ] T005 [US1] Build test APK and confirm new tests compile — `./gradlew assembleDebugAndroidTest`

### Implementation

- [ ] T006 [US1] No code changes required — implementation already complete in `AddFoodToListActivity.setupNetCarbsAutoCompute()`
- [ ] T007 [US1] Confirm all 7 Net Carbs tests would pass against the existing implementation

---

## Phase 3: Polish & Validation

- [ ] T008 [P] Build and run unit tests: `./gradlew test` — confirm no regressions
- [ ] T009 Manual verification per quickstart.md: build, install, step through all 7 scenarios on device
- [ ] T010 Commit: `feat: add net carbs auto-calculate tests for 80% coverage`

---

## Dependencies & Execution Order

- T001 first (audit)
- T002–T004 in parallel (different test methods, same file — write sequentially to avoid conflicts)
- T005 after T002–T004
- T006 is a no-op (implementation exists)
- T007–T010 after T005

---

## Notes

- Total tasks: 10
- Code changes: tests only (3 new test methods)
- Coverage target: 80%+ on `setupNetCarbsAutoCompute()` — 7 tests covering all 6 acceptance scenarios + decimal edge case achieves this
