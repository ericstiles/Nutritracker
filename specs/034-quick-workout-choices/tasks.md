# Tasks: Add Quick Workout Choices

**Input**: Design documents from `/specs/034-quick-workout-choices/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓, quickstart.md ✓

**Organization**: Tasks grouped by user story. TDD (Red → Green) enforced per constitution.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to

---

## Phase 1: Setup

No setup required — feature is a pure enum extension with no new files or dependencies.

---

## Phase 2: Foundational (Blocking Prerequisite)

**Purpose**: Update the existing type-count assertion to reflect the post-feature total. This test is RED until both new types are added; it blocks story completion validation.

- [x] T001 Update `values_containsExactlyFiveTypes` in `app/src/test/java/com/nutritrack/app/model/WorkoutTypeTest.java`: rename to `values_containsExactlySevenTypes` and change expected count from 5 to 7. Verify test now FAILS (RED).

**Checkpoint**: T001 is RED — foundational guard in place. Story implementation can begin.

---

## Phase 3: User Story 1 — Log a Quick Rep Pushup Workout (Priority: P1) 🎯 MVP

**Goal**: "Quick Rep Pushup" appears in the workout type list and can be saved with a user-entered integer count.

**Independent Test**: Open Add Workout → select "Quick Rep Pushup" → enter a count → Save → verify row in Workouts sheet with label "Quick Rep Pushup" and the entered count.

### Tests for User Story 1 (write first — must FAIL before implementation)

- [x] T002 [US1] Add failing test `quickRepPushup_hasDisplayLabelAndCountInputKind` to `app/src/test/java/com/nutritrack/app/model/WorkoutTypeTest.java`: assert `WorkoutType.QUICK_REP_PUSHUP.getDisplayLabel()` equals `"Quick Rep Pushup"` and `getInputKind()` equals `WorkoutInputKind.COUNT`. Verify RED.
- [x] T003 [US1] Add failing test `quickRepPushup_acceptsRepCount` to `app/src/test/java/com/nutritrack/app/ui/AddWorkoutActivityTest.java`: construct `new WorkoutEntry("5/14", WorkoutType.QUICK_REP_PUSHUP, "15")` and assert label is `"Quick Rep Pushup"` and value is `"15"`. Verify RED.

### Implementation for User Story 1

- [x] T004 [US1] Add enum constant `QUICK_REP_PUSHUP("Quick Rep Pushup", WorkoutInputKind.COUNT)` to `app/src/main/java/com/nutritrack/app/model/WorkoutType.java`. Verify T002 and T003 turn GREEN.

**Checkpoint**: User Story 1 complete. T001 still RED (only 6 types); T002, T003, T004 GREEN.

---

## Phase 4: User Story 2 — Log a Quick Rep Light Squat Workout (Priority: P1)

**Goal**: "Quick Rep Light Squat" appears in the workout type list and can be saved with a user-entered integer count.

**Independent Test**: Open Add Workout → select "Quick Rep Light Squat" → enter a count → Save → verify row in Workouts sheet with label "Quick Rep Light Squat" and the entered count.

### Tests for User Story 2 (write first — must FAIL before implementation)

- [x] T005 [US2] Add failing test `quickRepLightSquat_hasDisplayLabelAndCountInputKind` to `app/src/test/java/com/nutritrack/app/model/WorkoutTypeTest.java`: assert `WorkoutType.QUICK_REP_LIGHT_SQUAT.getDisplayLabel()` equals `"Quick Rep Light Squat"` and `getInputKind()` equals `WorkoutInputKind.COUNT`. Verify RED.
- [x] T006 [US2] Add failing test `quickRepLightSquat_acceptsRepCount` to `app/src/test/java/com/nutritrack/app/ui/AddWorkoutActivityTest.java`: construct `new WorkoutEntry("5/14", WorkoutType.QUICK_REP_LIGHT_SQUAT, "20")` and assert label is `"Quick Rep Light Squat"` and value is `"20"`. Verify RED.

### Implementation for User Story 2

- [x] T007 [US2] Add enum constant `QUICK_REP_LIGHT_SQUAT("Quick Rep Light Squat", WorkoutInputKind.COUNT)` to `app/src/main/java/com/nutritrack/app/model/WorkoutType.java`. Verify T005, T006, and T001 all turn GREEN (enum now has 7 values).

**Checkpoint**: Both user stories complete. All tests GREEN.

---

## Phase 5: Polish & Validation

- [x] T008 Run full unit test suite and verify all tests pass: `./gradlew testDebugUnitTest`
- [ ] T009 Execute quickstart.md manual scenarios 1–5 on a device/emulator to confirm both new types appear in the spinner, save correctly to Sheets, reject zero/empty counts, and leave existing types unaffected.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Foundational (Phase 2)**: No dependencies — start immediately
- **User Story 1 (Phase 3)**: Depends on T001 being written (can start in parallel)
- **User Story 2 (Phase 4)**: Depends on T001 being written; independent of Phase 3
- **Polish (Phase 5)**: Depends on Phases 3 and 4 complete

### User Story Dependencies

- **US1 and US2**: Both depend only on T001 (foundational count test). They are fully independent of each other and can proceed in parallel.

### Within Each User Story

- Tests (T002/T003 for US1; T005/T006 for US2) MUST be written and RED before implementation
- Implementation (T004 for US1; T007 for US2) comes after tests are RED

### Parallel Opportunities

- T002 and T003 can be written in parallel (different files)
- T005 and T006 can be written in parallel (different files)
- After T001: US1 (Phase 3) and US2 (Phase 4) can be worked in parallel

---

## Parallel Example: Both User Stories Together

```text
After T001 is written (RED):

  Agent A — User Story 1:
    T002: Write failing test in WorkoutTypeTest.java
    T003: Write failing test in AddWorkoutActivityTest.java
    T004: Add QUICK_REP_PUSHUP to WorkoutType.java

  Agent B — User Story 2:
    T005: Write failing test in WorkoutTypeTest.java
    T006: Write failing test in AddWorkoutActivityTest.java
    T007: Add QUICK_REP_LIGHT_SQUAT to WorkoutType.java

Note: T004 and T007 both write to WorkoutType.java — serialize these if running in parallel.
```

---

## Implementation Strategy

### MVP (User Story 1 Only)

1. T001 — write foundational guard (RED)
2. T002, T003 — write US1 tests (RED)
3. T004 — add QUICK_REP_PUSHUP (GREEN for US1 tests; T001 still RED)
4. Validate US1 manually (quickstart scenarios 1, 3, 4, 5)

### Full Delivery (Both Stories)

Continue from MVP:
5. T005, T006 — write US2 tests (RED)
6. T007 — add QUICK_REP_LIGHT_SQUAT (all tests GREEN)
7. T008, T009 — validate

---

## Notes

- Both new types reuse `WorkoutInputKind.COUNT` — no changes to `AddWorkoutActivity`, `SheetsWorkoutRepository`, or any layout files
- The `toString_returnsDisplayLabel` test in `WorkoutTypeTest.java` does not need updating — it tests specific existing types, not all types
- [P] tasks involve different files and have no shared-write conflicts (except T004/T007 both touch `WorkoutType.java` — write sequentially)
