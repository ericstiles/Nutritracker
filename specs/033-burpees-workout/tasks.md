# Tasks: Add Burpees to Workout Choices

**Input**: Design documents from `/specs/033-burpees-workout/`  
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓, quickstart.md ✓

**TDD**: Constitution mandates Red-Green-Refactor. Test tasks are written FIRST and must FAIL before implementation begins.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete tasks)
- **[Story]**: User story this task belongs to
- Exact file paths are included in every task

---

## Phase 1: Setup

**Purpose**: No new project setup is required — this is an existing Android project with all dependencies in place.

*(No tasks — existing infrastructure is sufficient)*

---

## Phase 2: Foundational (Blocking Prerequisite)

**Purpose**: `WorkoutInputKind.COUNT` must exist before `WorkoutType.BURPEES` can reference it. This phase has one task that blocks all user story work.

**⚠️ CRITICAL**: Complete before starting Phase 3.

- [x] T001 Add `COUNT` value to the `WorkoutInputKind` enum in `app/src/main/java/com/nutritrack/app/model/WorkoutInputKind.java`

**Checkpoint**: `WorkoutInputKind.COUNT` compiles — user story work can begin.

---

## Phase 3: User Story 1 — Log a Burpees Workout (Priority: P1)

**Goal**: User can select Burpees from the workout spinner, enter an integer count, and save it to the Workouts sheet.

**Independent Test**: Open Add Workout, select Burpees, type "50", tap Save — a new row appears in the Workouts sheet with today's date, "Burpees", and "50". See `quickstart.md` for the full manual scenario.

### Tests for User Story 1 (Write FIRST — must FAIL before implementation)

> ⚠️ **TDD**: Run `./gradlew test` after writing each test file. Tests MUST fail (RED) before you implement the corresponding production code.

- [x] T002 [P] [US1] Update `WorkoutTypeTest`: change `values_containsExactlyFourTypes` to assert 5 values, and add `burpees_hasDisplayLabelBurpeesAndCountInputKind` test in `app/src/test/java/com/nutritrack/app/model/WorkoutTypeTest.java`
- [x] T003 [P] [US1] Add `burpees_validator_rejectsZeroCount`, `burpees_validator_acceptsPositiveCount`, and `burpees_validator_acceptsLargeCount` tests to `app/src/test/java/com/nutritrack/app/ui/AddWorkoutActivityTest.java` — these test a new package-private helper `isZeroCountRejected(WorkoutInputKind, String)` that will be extracted from `onSaveClicked()`; covers zero-rejection (FR-005), positive-acceptance (FR-003), and 99999 edge case

**Checkpoint (RED)**: `./gradlew test` fails on the new tests — proceed to implementation.

### Implementation for User Story 1

- [x] T004 [P] [US1] Add `BURPEES("Burpees", WorkoutInputKind.COUNT)` to the `WorkoutType` enum in `app/src/main/java/com/nutritrack/app/model/WorkoutType.java` (makes T002 tests pass)
- [x] T005 [P] [US1] Add string resources `workout_label_count` ("Count") and `workout_error_zero_count` ("Count must be greater than zero") to `app/src/main/res/values/strings.xml`
- [x] T006 [US1] Add `case COUNT:` branch in `updateInputField()` using `InputType.TYPE_CLASS_NUMBER` (integers only, no decimal flag) with hint `R.string.workout_label_count`; extract package-private `isZeroCountRejected(WorkoutInputKind kind, String value)` helper; add zero-rejection check in `onSaveClicked()` using `R.string.workout_error_zero_count` — all in `app/src/main/java/com/nutritrack/app/ui/AddWorkoutActivity.java` (makes T003 tests pass)

**Checkpoint (GREEN)**: `./gradlew test` — all tests pass. Verify: T002 tests pass (5 types, BURPEES correct), T003 tests pass (validator rejects zero, accepts positive).

### Refactor

- [x] T007 [US1] Review `AddWorkoutActivity.updateInputField()` and `onSaveClicked()` for duplication or clarity — refactor if needed while keeping all tests green (`./gradlew test` after each change)

**Checkpoint**: All tests still green after refactor.

---

## Phase 4: Polish & Verification

- [x] T008 Run `./gradlew test` and confirm all existing tests still pass (regression check for FR-006 — existing workout types untouched)
- [ ] T009 Deploy to emulator with `/deploy` and manually verify the quickstart.md scenarios: Burpees appears in spinner, integer keyboard shown, 50 saves correctly, 0 shows error, switching types resets input

---

## Dependencies & Execution Order

### Phase Dependencies

- **Foundational (Phase 2)**: No dependencies — start immediately
- **User Story 1 (Phase 3)**: Depends on T001 (COUNT in WorkoutInputKind)
  - T002 and T003 (tests) can run in parallel after T001
  - T004 and T005 can run in parallel after T001, and after T002/T003 are confirmed RED
  - T006 depends on T004 (BURPEES in WorkoutType) and T005 (string resources)
  - T007 depends on T006
- **Polish (Phase 4)**: Depends on Phase 3 complete

### Within User Story 1

```
T001 (COUNT enum)
  ├── T002 [P] (WorkoutTypeTest — RED)
  ├── T003 [P] (AddWorkoutActivityTest — RED)
  ├── T004 [P] (WorkoutType — GREEN for T002)
  └── T005 [P] (strings.xml)
        └── T006 (AddWorkoutActivity — GREEN for T003)
              └── T007 (refactor)
```

---

## Parallel Example: User Story 1

```bash
# After T001 completes, launch tests in parallel (confirm RED):
Task: "Update WorkoutTypeTest with BURPEES tests"       → T002
Task: "Add zero-validator tests to AddWorkoutActivityTest" → T003

# After RED confirmed, implement in parallel:
Task: "Add BURPEES to WorkoutType"   → T004
Task: "Add string resources"          → T005
```

---

## Implementation Strategy

### MVP (this feature is entirely User Story 1)

1. Complete Phase 2: T001 — COUNT in WorkoutInputKind
2. Write T002, T003 — confirm tests are RED
3. Implement T004, T005 in parallel
4. Implement T006 — confirm T002 and T003 tests turn GREEN
5. T007 — refactor if needed
6. T008 — full regression run
7. T009 — manual verification on emulator

### Key Invariant

FR-006 (existing workout types untouched) is verified by the existing `WorkoutTypeTest` tests for WALKING, ELLIPTICAL, WORKOUT, PILATES — they must remain green throughout.
