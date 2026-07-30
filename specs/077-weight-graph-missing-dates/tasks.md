---
description: "Task list for feature 077-weight-graph-missing-dates"
---

# Tasks: Weight Graph Shows Full Date Range

**Input**: Design documents from `/specs/077-weight-graph-missing-dates/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, quickstart.md

**Tests**: Included — this project's constitution mandates TDD (write a failing test before implementation, RED → GREEN → REFACTOR) for every bug fix/feature.

**Organization**: This spec has a single user story (P1), so Foundational work covers the shared data-layer prerequisite, and everything user-facing is grouped under User Story 1.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1)
- Paths are absolute-from-repo-root under `app/src/...`, matching plan.md's Project Structure section

---

## Phase 1: Setup

**Purpose**: Establish a known-good baseline before making changes

- [X] T001 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew testDebugUnitTest` to confirm the existing suite is green before any changes (baseline for comparing new failures introduced by RED tests below)

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Generalize the existing "full 7-day history with gaps" pattern in the repository layer to accept a variable day count (7/30/90), per research.md Decision 1. This is a prerequisite for User Story 1 — the chart cannot render a full range without it.

**⚠️ CRITICAL**: Must complete before Phase 3 work begins.

- [X] T002 [P] Add failing unit tests in `app/src/test/java/com/nutritrack/app/repository/DailySnapshotRepositoryTest.java` for a new `getWeightHistory(String endDate, int days)` overload: assert it returns exactly `days` items (test with 30 and 90), most-recent-first ordering (mirroring the existing 7-day method), and `null` `weightLbs` on dates with no recorded weight. Run the suite and confirm these new tests FAIL (method doesn't exist yet).
- [X] T003 Implement `getWeightHistory(String endDate, int days)` in `app/src/main/java/com/nutritrack/app/repository/DailySnapshotRepository.java`, generalizing the existing fixed-7-day loop (loop `i = 0..days-1`, call `dao.getWeightsForDateRange(startDate, endDate)` once, build one `WeightEntry` per day using `weightMap.get(date)`, `null` when absent). Refactor the existing `getWeightHistory(String endDate)` to delegate to this overload with `days = 7` so behavior for existing 7-day callers (e.g. `WeightHistoryAdapter`) is unchanged. Run T002's tests and confirm they now PASS.

**Checkpoint**: Repository can produce a full date-range list (with gaps) for any period length. User Story 1 implementation can now begin.

---

## Phase 3: User Story 1 - See the full selected period on the weight graph (Priority: P1) 🎯 MVP

**Goal**: The weight graph on `WeightProgressActivity` always shows the full 7/30/90-day axis, with points only on dates that have a recorded weight, a straight connecting line across gap days, thinned labels on the 30/90-day views, and no more hiding the chart when fewer than 2 points exist.

**Independent Test**: Per quickstart.md — record weights on only 2 non-adjacent days within the last 7, select each of the 7/30/90-day chips, and verify the axis always spans the full period while points appear only on the recorded dates.

### Tests for User Story 1 (write first, confirm they FAIL before implementing)

- [X] T004 [P] [US1] Update `app/src/test/java/com/nutritrack/app/ui/WeightProgressActivityTest.java`: change `weightProgressActivity_showsEmptyStateWhenNoData` and `weightProgressActivity_showsEmptyStateWhenOneDataPoint` to assert the OPPOSITE of current behavior — the chart (`R.id.chartWeight`) MUST be `View.VISIBLE` and the empty-state text (`R.id.textEmptyState`) MUST be `View.GONE` even with 0 or 1 recorded weight, per FR-004. Run the suite and confirm these two tests now FAIL against the current implementation (which still hides the chart). **RED confirmed.**
- [X] T005 [P] [US1] Add a failing test in `app/src/test/java/com/nutritrack/app/ui/WeightProgressActivityTest.java` seeding exactly 2 non-adjacent weights within a 7-day range, selecting the 7-day chip, and asserting: (a) the chart's dataset has exactly 2 `Entry` objects (sparse — only recorded days), (b) `chartWeight.getXAxis().getAxisMinimum() == 0f` and `getAxisMaximum() == 6f` (full 7-day span forced regardless of entry count), and (c) the `IndexAxisValueFormatter`'s `getValues()` array has length 7, per FR-001 and FR-003. **RED confirmed.**
- [X] T006 [P] [US1] Add a failing test in `app/src/test/java/com/nutritrack/app/ui/WeightProgressActivityTest.java` seeding exactly 1 recorded weight in the selected period, selecting each chip, and asserting the chart's dataset has exactly 1 `Entry` (a single point can't form a line, so no connecting line is drawn — no special-case code needed), per FR-004a. **RED confirmed.**
- [X] T007 [P] [US1] Add a failing test in `app/src/test/java/com/nutritrack/app/ui/WeightProgressActivityTest.java` selecting the 30-day and 90-day chips and asserting the `IndexAxisValueFormatter`'s label list has fewer non-empty labels than total days (i.e. label thinning occurred) while the entry/index count still equals the full period length, per FR-007. **RED confirmed.**
- [X] T008 [P] [US1] Add a failing Espresso test in `app/src/androidTest/java/com/nutritrack/app/ui/WeightProgressActivityEspressoTest.java` (new file) verifying `R.id.chartWeight` is displayed (not hidden) when the weight database has zero recorded weights for the selected period, covering the actual rendered UI state that Robolectric unit tests can't fully verify. **Written; cannot execute in this environment — no connected device/emulator available (`adb devices` returns empty), consistent with this project's existing androidTest convention.**

### Implementation for User Story 1

- [X] T009 [US1] In `app/src/main/java/com/nutritrack/app/ui/WeightProgressActivity.java`, replace the direct `DailySnapshotDao snapshotDao` usage with a `DailySnapshotRepository` field (`private DailySnapshotRepository snapshotRepository;`), instantiated in `onCreate` as `new DailySnapshotRepository(snapshotDao)`, so the Activity consumes the new full-range repository method instead of querying the DAO's sparse map directly.
- [X] T010 [US1] Rewrite `loadWeightData(int days)` in `WeightProgressActivity.java` to call `snapshotRepository.getWeightHistory(endDate, days)`, reverse the most-recent-first list to chronological (oldest-first) order, and build the `Entry` list containing ONLY days with a non-null `weightLbs`, using each day's fixed offset within the period (0..days-1) as the `Entry`'s x-value (`new Entry(dayIndex, weightValue)`) — do NOT add an entry for gap days. Then set `chartWeight.getXAxis().setAxisMinimum(0f)` and `.setAxisMaximum(days - 1f)` so the axis always spans the full period regardless of how many entries exist (per research.md Decision 2, revised). Depends on T003, T009.
- [X] T011 [US1] In `WeightProgressActivity.java`, remove the `if (weights.size() < 2) { ...hide chart... }` guard from `loadWeightData` entirely; the chart is now always set visible and the empty-state text always hidden once `loadWeightData` runs, per FR-004. Depends on T010.
- [X] T012 [US1] In `WeightProgressActivity.java`, implement axis label thinning for the `IndexAxisValueFormatter` passed to `chartWeight.getXAxis()`: compute a thinning interval from `days` (e.g. label every index for 7-day, every 5th index for 30-day, every 9th index for 90-day) and supply an empty string for indices not on the interval, while the labels list itself still has exactly `days` entries (one per axis position) so index-to-position mapping stays intact, per FR-007. Depends on T010.
- [X] T013 [US1] Run T004–T008 and confirm all now PASS; run the full suite (`JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew testDebugUnitTest`) to confirm no regressions elsewhere (e.g. `WeightHistoryAdapter` consumers of the unchanged 7-day `getWeightHistory` overload). Depends on T011, T012. **All GREEN, full suite passes.**

**Checkpoint**: User Story 1 fully functional and independently testable — the entire feature is delivered (single-story spec).

---

## Phase 4: Polish & Cross-Cutting Concerns

**Purpose**: Final verification and cleanup

- [ ] T014 [P] Manually walk through all 7 steps of `specs/077-weight-graph-missing-dates/quickstart.md` on a debug build (`./gradlew assembleDebug`) to confirm real chart rendering (line continuity across gaps, label thinning, single-point-no-line) matches the automated test assertions. **BLOCKED: no connected device/emulator available in this environment (`adb devices` returns empty) — needs to be run manually before merge.**
- [X] T015 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew jacocoCoverageVerification` to confirm the 70% non-UI coverage gate still passes with the new `DailySnapshotRepository` code paths covered. **PASS.**
- [X] T016 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew lint` and address any new warnings introduced in `WeightProgressActivity.java` or `DailySnapshotRepository.java`. **PASS — lint build successful, no warnings attributed to either changed file.**

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — run first.
- **Foundational (Phase 2)**: Depends on Setup completion — BLOCKS User Story 1.
- **User Story 1 (Phase 3)**: Depends on Foundational (Phase 2) completion.
- **Polish (Phase 4)**: Depends on User Story 1 completion.

### Within Phase 2

- T002 (tests, RED) before T003 (implementation, GREEN).

### Within Phase 3

- T004–T008 (tests, RED) MUST be written and confirmed failing before T009–T012 (implementation).
- T009 before T010 (repository field must exist before it's used).
- T010 before T011 and T012 (both depend on the new entry-building logic being in place).
- T013 (confirm GREEN + no regressions) after T011 and T012.

### Parallel Opportunities

- T002 has no sibling to parallelize within Phase 2 (single test file, single method).
- T004, T005, T006, T007, T008 are all `[P]` — different assertions that can be written in parallel by different contributors, though T004–T007 share one file (`WeightProgressActivityTest.java`) so parallel *authoring* is fine but the file edits themselves should be merged sequentially to avoid conflicts; T008 is a fully separate file and can proceed independently.
- T014 (manual quickstart walkthrough) can run in parallel with T015/T016 (automated gates).

---

## Parallel Example: Phase 3 Tests

```bash
# These can be drafted in parallel (conceptually independent assertions),
# understanding T004-T007 land in the same file and need sequential merge:
Task: "Update showsEmptyState tests to expect visible chart in WeightProgressActivityTest.java"
Task: "Add full-7-day-range entry-count test in WeightProgressActivityTest.java"
Task: "Add single-point-no-line test in WeightProgressActivityTest.java"
Task: "Add label-thinning test for 30/90-day chips in WeightProgressActivityTest.java"
Task: "Add Espresso zero-weights-visible-chart test in WeightProgressActivityEspressoTest.java"
```

---

## Implementation Strategy

### MVP = Entire Feature

This spec has exactly one (P1) user story, so there is no smaller MVP slice — Phase 1 → Phase 2 → Phase 3 delivers the complete feature. Phase 4 is verification/polish, not new behavior.

1. Complete Phase 1: Setup (baseline)
2. Complete Phase 2: Foundational (repository generalization) — CRITICAL, blocks Phase 3
3. Complete Phase 3: User Story 1 (tests RED → implementation → tests GREEN)
4. Complete Phase 4: Polish (manual quickstart pass, coverage gate, lint)

---

## Notes

- [P] tasks touch different files or are independent within a shared file's test additions — see Parallel Opportunities above for the one caveat (T004–T007 share a file).
- Verify each RED test actually fails before writing the implementation that turns it GREEN — this project's constitution makes this mandatory, not optional.
- Commit after each task or logical group, using conventional commit format per project convention.
- No `contracts/` tasks — this feature has no external interface (see plan.md).
