# Tasks: Food Form Text Select-All on Focus

**Input**: Design documents from `/specs/016-food-form-text-select/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, quickstart.md ✓

**Note**: The numeric fields in `AddFoodToListActivity` already implement select-all on focus. This feature extends that behavior to the three text fields: Food Name, Category, Measurement.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to

---

## Phase 1: Setup

**Purpose**: Verify existing behavior and confirm test infrastructure

- [X] T001 Verify existing select-all behavior on numeric fields in `app/src/main/java/com/nutritrack/app/ui/AddFoodToListActivity.java` (lines 128–130) — confirm it works as the pattern to extend
- [X] T002 Confirm `app/src/androidTest/java/com/nutritrack/app/` exists and Espresso test infrastructure is in place

---

## Phase 2: User Story 1 — Text Fields Select-All on Focus (Priority: P1) 🎯 MVP

**Goal**: Text fields (Food Name, Category, Measurement) select all content on focus, matching the existing numeric field behavior.

**Independent Test**: Launch `AddFoodToListActivity`, tap Food Name field, verify text is selected. Tap Category field, verify selected. Tap Measurement field, verify selected.

### Tests for User Story 1 (TDD — write first, must FAIL before implementation)

- [X] T003 [US1] Write failing Espresso test: tapping Food Name field selects all text in `app/src/androidTest/java/com/nutritrack/app/ui/AddFoodToListActivityTest.java`
- [X] T004 [US1] Write failing Espresso test: tapping Category field selects all text in `app/src/androidTest/java/com/nutritrack/app/ui/AddFoodToListActivityTest.java`
- [X] T005 [US1] Write failing Espresso test: tapping Measurement field selects all text in `app/src/androidTest/java/com/nutritrack/app/ui/AddFoodToListActivityTest.java`
- [X] T006 [US1] Run tests — confirm T003, T004, T005 all FAIL (RED)

### Implementation for User Story 1

- [X] T007 [US1] Add `applyTextFieldSelectAll()` method to `AddFoodToListActivity` that calls `v.post(() -> ((EditText) v).selectAll())` on focus for `editFoodName`, `editCategory`, `editMeasurement` in `app/src/main/java/com/nutritrack/app/ui/AddFoodToListActivity.java`
- [X] T008 [US1] Call `applyTextFieldSelectAll()` from `onCreate()` after `initViews()` in `app/src/main/java/com/nutritrack/app/ui/AddFoodToListActivity.java`
- [X] T009 [US1] Run tests — confirm T003, T004, T005 all PASS (GREEN)

**Checkpoint**: User Story 1 complete — all text fields select on focus

---

## Phase 3: Polish & Validation

- [X] T010 [P] Verify numeric fields still behave correctly (no regression) — run full `AddFoodToListActivityTest` suite
- [X] T011 Manual verification per quickstart.md: build, install, tap each text field on device
- [X] T012 Commit changes with message: `feat: extend select-all on focus to text fields in AddFoodToListActivity`

---

## Dependencies & Execution Order

- **Phase 1**: No dependencies — start immediately
- **Phase 2**: Depends on Phase 1
  - T003–T005 (test writing) can run in parallel
  - T006 depends on T003–T005
  - T007–T008 (implementation) depend on T006 (tests must fail first)
  - T009 depends on T007–T008
- **Phase 3**: Depends on Phase 2 completion

---

## Implementation Strategy

### MVP (Single Story)

1. Complete Phase 1: Verify test infrastructure
2. Write failing tests (T003–T006) — RED
3. Implement `applyTextFieldSelectAll()` (T007–T008) — GREEN
4. Verify all tests pass (T009)
5. Polish and commit (T010–T012)

---

## Notes

- The `v.post(() -> selectAll())` pattern is required — without `post()`, Android clears the selection on the touch event that caused focus
- Total tasks: 12
- Parallel opportunities: T003–T005 (test writing), T010–T011 (polish)
- Suggested MVP: All tasks (single story, minimal scope)
