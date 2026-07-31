# Implementation Plan: Always Show Date Label for Recorded Weight Points

**Branch**: `078-weight-graph-label` | **Date**: 2026-07-30 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/078-weight-graph-label/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/plan-template.md` for the execution workflow.

## Summary

On the weight progress graph, force the x-axis date label to show for any day that has a recorded weight, even when that day falls off the regular label-thinning interval used on the 30-day and 90-day views (every 5th / every 9th day, per feature 077). The fix is a single-condition change to the existing label-building loop in `WeightProgressActivity.loadWeightData`: a label prints when the day is on the thinning interval **or** has a non-null recorded weight, not just the former.

## Technical Context

**Language/Version**: Java 11 (source and build tooling), Android SDK 34 (minSdk 26)
**Primary Dependencies**: MPAndroidChart (`com.github.mikephil.charting.charts.LineChart`, `IndexAxisValueFormatter`) — already in use, no new dependency
**Storage**: Local SQLite — `daily_snapshots` table (`weight_lbs`, `date`) via `DailySnapshotRepository.getWeightHistory(endDate, days)` — no schema changes, read-only consumer of existing 077 data shape
**Testing**: JUnit 4, Mockito 5.8.0, Robolectric 4.12.2 (existing `WeightProgressActivityTest` patterns)
**Target Platform**: Android (minSdk 26, target/compile SDK 34)
**Project Type**: mobile-app (single Android application module)
**Performance Goals**: N/A — unchanged O(days) loop, one extra boolean check per iteration (days ≤ 90)
**Constraints**: Must not regress 077's existing behavior (full 7/30/90-day axis span, sparse points, gap-day line continuity, existing thinning interval for non-recorded days)
**Scale/Scope**: Single method touch in `WeightProgressActivity.loadWeightData` (label-building loop only); no new files, no new classes, one existing test file updated

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **I. BDD**: Spec (`spec.md`) has Given/When/Then acceptance scenarios for the single P1 user story — PASS.
- **II. SOLID**: Change stays within `WeightProgressActivity`'s existing label-formatting responsibility; no new classes, no layering violation (UI-only change, no data/business-logic layer touched) — PASS.
- **III. TDD**: Plan requires a failing test (RED) added to `WeightProgressActivityTest` before the one-line implementation change (GREEN), per project convention — to be enforced in `/speckit.tasks` — PASS (planned).

No violations. Complexity Tracking section not needed.

## Project Structure

### Documentation (this feature)

```text
specs/078-weight-graph-label/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

No `contracts/` directory — this feature has no external interface (internal Activity-only UI behavior change).

### Source Code (repository root)

```text
android/  →  app/  (existing NutriTrack Android module; no new module/package)

app/src/main/java/com/nutritrack/app/ui/
└── WeightProgressActivity.java     # loadWeightData() label-building loop — the only production code change

app/src/test/java/com/nutritrack/app/ui/
└── WeightProgressActivityTest.java # existing test file — add new assertions for forced label-on-recorded-day behavior
```

**Structure Decision**: Existing single Android app module (`app/`), consistent with 077 and the rest of the codebase. No new directories, packages, or modules.

## Complexity Tracking

*No Constitution Check violations — section not applicable.*
