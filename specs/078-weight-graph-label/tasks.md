---
description: "Task list for feature 078-weight-graph-label"
---

# Tasks: Always Show Date Label for Recorded Weight Points

**Input**: Design documents from `/specs/078-weight-graph-label/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, quickstart.md

**Tests**: Included — this project's constitution mandates TDD (write a failing test before implementation, RED → GREEN → REFACTOR) for every bug fix/feature.

**Organization**: This spec has a single user story (P1) and requires no foundational/data-layer prerequisite work — the fix reuses 077's existing `WeightEntry`/`DailySnapshotRepository` output and `labelIntervalForDays` unchanged, confined to one method's label-building loop.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1)
- Paths are absolute-from-repo-root under `app/src/...`, matching plan.md's Project Structure section

---

## Phase 1: Setup

**Purpose**: Establish a known-good baseline before making changes

- [X] T001 Run `JAVA_HOME="$(jenv prefix 17)" ./gradlew testDebugUnitTest` to confirm the existing suite (including 077's `WeightProgressActivityTest` cases) is green before any changes

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: N/A — no foundational work required. This feature reuses 077's already-committed `WeightEntry` list, `DailySnapshotRepository.getWeightHistory(endDate, days)`, and `labelIntervalForDays(days)` exactly as they are; the entire change is a single condition inside `WeightProgressActivity.loadWeightData`'s existing label-building loop. Proceed directly to Phase 3.

---

## Phase 3: User Story 1 - See the date for every recorded weight point (Priority: P1) 🎯 MVP

**Goal**: On the 30-day and 90-day views, any day with a recorded weight always shows its date label on the x-axis, even when that day falls off the regular thinning interval (every 5th / every 9th day). Days without a recorded weight and off the interval remain unlabeled, unchanged from 077.

**Independent Test**: Per quickstart.md — record a weight on a day that doesn't land on the regular thinning interval for the 30-day and 90-day views, select each chip, and verify that day's date label shows in addition to the regular interval labels, while other non-recorded off-interval days stay unlabeled.

### Tests for User Story 1 (write first, confirm they FAIL before implementing)

- [X] T002 [P] [US1] Add a failing test in `app/src/test/java/com/nutritrack/app/ui/WeightProgressActivityTest.java` seeding a weight 2 days ago (not a multiple of the 30-day view's 5-day thinning interval), selecting the 30-day chip, and asserting: (a) `IndexAxisValueFormatter.getValues()` has a non-empty, correctly-formatted date label at the index for "2 days ago", and (b) an unrelated non-recorded, off-interval day (e.g. 3 days ago) still has an empty label, per FR-001/FR-002. Run the suite and confirm this test FAILS against the current implementation. **RED confirmed.** (Also added an `@After` teardown clearing `daily_snapshots` — `DatabaseProvider`'s singleton was bleeding seeded rows across test methods in this file, causing an unrelated 077 test to fail once these new seeds were added.)
- [X] T003 [P] [US1] Add a failing test in `app/src/test/java/com/nutritrack/app/ui/WeightProgressActivityTest.java` seeding a weight 4 days ago (not a multiple of the 90-day view's 9-day thinning interval), selecting the 90-day chip, and asserting the same pair of conditions as T002 (label shown for the recorded day, label still empty for an unrelated non-recorded off-interval day), per FR-001/FR-002. Run the suite and confirm this test FAILS. **RED confirmed.**

### Implementation for User Story 1

- [X] T004 [US1] In `app/src/main/java/com/nutritrack/app/ui/WeightProgressActivity.java`, change the label-building condition in `loadWeightData` (currently `distanceFromToday % labelInterval == 0 ? formatDateLabel(weightEntry.date) : ""`) to also show the label whenever `weightEntry.weightLbs != null` — the same null-check already used one line earlier to decide whether the day gets a plotted `Entry` — so the label prints when the day is on the thinning interval OR has a recorded weight, per research.md Decision 1. Depends on T002, T003.
- [X] T005 [US1] Run T002–T003 and confirm both now PASS; run the full suite (`JAVA_HOME="$(jenv prefix 17)" ./gradlew testDebugUnitTest`) to confirm no regressions in 077's existing tests (sparse 7-day entries, single-point-no-line, thinning-still-occurs, full-day-count assertions). Depends on T004. **All GREEN, full suite passes (BUILD SUCCESSFUL, 13 tests in WeightProgressActivityTest).**

**Checkpoint**: User Story 1 fully functional and independently testable — the entire feature is delivered (single-story spec).

---

## Phase 4: Polish & Cross-Cutting Concerns

**Purpose**: Final verification and cleanup

- [X] T006 [P] Manually walk through `specs/078-weight-graph-label/quickstart.md` on a debug build/emulator to confirm real chart rendering matches the automated test assertions. **Discovered a pre-existing, unmerged-077 rendering bug during this step (see T006a/T006b) — after fixing it, verified via screenshots that 30-day, 90-day, and 7-day views all render correctly, including the forced label for the recorded-but-off-interval day.**
- [X] T006a **[Unplanned, discovered during T006]** `WeightProgressActivity.configureChart()` never set `xAxis.setGranularityEnabled`/label-count controls, so on a real device MPAndroidChart's default "nice round number" axis-label positions (e.g. 0,5,10,...,25) never align with the today-anchored thinning positions (e.g. 4,9,14,...,29) — result: **zero x-axis labels rendered at all** on the 30-day/90-day views (7-day view was unaffected since its small range happens to align). This is a pre-existing bug from **077** (already committed, unmerged), invisible to Robolectric tests since they only assert the formatter's backing string array, never actual on-screen rendering. A first fix attempt (`xAxis.setLabelCount(days, true)`) was tried and rejected — see T006b.
- [X] T006b **[Unplanned, discovered during T006]** Decompiled the pinned `MPAndroidChart-v3.1.0.aar` (`javap` on `AxisBase`, `XAxisRenderer`, `IndexAxisValueFormatter`) and confirmed `AxisBase.setLabelCount(int)` silently clamps to a maximum of 25, so `setLabelCount(30/90, true)` never produces one position per day — it produces 25 fractional-interval positions, most of which `IndexAxisValueFormatter` rejects (it only shows text at near-exact integer positions). Implemented `com.nutritrack.app.util.WeightChartXAxisRenderer` (new class, overrides `computeAxisValues` to place exactly one integer position per day, bypassing the 25-cap entirely) and wired it in via `chartWeight.setXAxisRenderer(...)` in `configureChart()`. Removed the ineffective `setLabelCount`/`setGranularityEnabled` calls. Added `WeightChartXAxisRendererTest` (2 unit tests) since `util/` isn't excluded from the 70% coverage gate. Confirmed via on-device screenshots (30-day, 90-day, 7-day) that labels now render correctly, including the forced label for the recorded-but-off-interval day.
- [X] T007 Run `JAVA_HOME="$(jenv prefix 17)" ./gradlew jacocoCoverageVerification` to confirm the 70% non-UI coverage gate still passes. **PASS** (the new `WeightChartXAxisRenderer` class lives in `util/`, not excluded from the gate like `ui/`/`adapter/`, so a dedicated test was added for it — see T006b).
- [X] T008 Run `JAVA_HOME="$(jenv prefix 17)" ./gradlew lint` and address any new warnings introduced in `WeightProgressActivity.java` or `WeightChartXAxisRenderer.java`. **PASS — no new warnings.**

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — run first.
- **Foundational (Phase 2)**: N/A — nothing to complete, proceed directly to Phase 3.
- **User Story 1 (Phase 3)**: Depends on Setup completion.
- **Polish (Phase 4)**: Depends on User Story 1 completion.

### Within Phase 3

- T002, T003 (tests, RED) MUST be written and confirmed failing before T004 (implementation).
- T004 before T005 (confirm GREEN + no regressions after the implementation change).

### Parallel Opportunities

- T002 and T003 are both `[P]` — different assertions in the same test file; safe to author in parallel conceptually, but since they land in the same file (`WeightProgressActivityTest.java`), merge the edits sequentially to avoid conflicts.
- T006 (manual quickstart walkthrough) can run in parallel with T007/T008 (automated gates).

---

## Parallel Example: Phase 3 Tests

```bash
# These can be drafted in parallel (conceptually independent assertions),
# understanding T002-T003 land in the same file and need sequential merge:
Task: "Add off-interval 30-day forced-label test in WeightProgressActivityTest.java"
Task: "Add off-interval 90-day forced-label test in WeightProgressActivityTest.java"
```

---

## Implementation Strategy

### MVP = Entire Feature

This spec has exactly one (P1) user story and no foundational prerequisite, so Phase 1 → Phase 3 delivers the complete feature. Phase 4 is verification/polish, not new behavior.

1. Complete Phase 1: Setup (baseline)
2. Complete Phase 3: User Story 1 (tests RED → one-condition implementation change → tests GREEN)
3. Complete Phase 4: Polish (manual quickstart pass, coverage gate, lint)

---

## Notes

- [P] tasks touch different assertions within a shared test file — see Parallel Opportunities above for the one caveat (T002–T003 share a file).
- Verify each RED test actually fails before writing the implementation that turns it GREEN — this project's constitution makes this mandatory, not optional.
- Commit after the task group, using conventional commit format per project convention.
- No `contracts/` tasks — this feature has no external interface (see plan.md).
