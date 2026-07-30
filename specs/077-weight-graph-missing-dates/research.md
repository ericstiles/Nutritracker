# Research: Weight Graph Shows Full Date Range

**Feature**: 077-weight-graph-missing-dates
**Date**: 2026-07-24

No `NEEDS CLARIFICATION` markers remain in the spec or Technical Context (resolved during `/speckit.clarify` and by reading existing code). This document records the technical decisions needed to move from spec to design.

## Decision 1: Where to build the full date range with gaps

**Decision**: Extend the data layer (`DailySnapshotDao`/`DailySnapshotRepository`), not the Activity, to return a full ordered list covering every day in the selected period, with `null`/absent weight for days that have no recorded entry.

**Rationale**: `DailySnapshotRepository.getWeightHistory(String endDate)` (`DailySnapshotRepository.java:33-40`) already implements exactly this pattern for a fixed 7-day window: loop over `i = 0..6`, compute each date, look up the weight (`null` if missing), and produce one entry per day. Reusing/extending this pattern for a parameterized day count (7/30/90) keeps date-range assembly in the data layer, consistent with existing precedent and the constitution's layering requirement (UI ↔ business/data logic separated).

**Alternatives considered**:
- Build the full date range inside `WeightProgressActivity.loadWeightData` by iterating over the sparse map returned by the current `getWeightsForDateRange` query. Rejected: duplicates date-iteration logic that already exists in the repository layer, and puts data-shaping responsibility in the UI layer, weakening Single Responsibility.
- Change `DailySnapshotDao.getWeightsForDateRange` to drop its `weight_lbs IS NOT NULL` filter so gap dates come back as SQLite rows with `NULL` weight. Considered as a lower-level alternative to the repository-side loop; either approach can satisfy FR-001–FR-003, exact SQL shape is an implementation detail decided at task time, not required by the spec.

## Decision 2: How MPAndroidChart should represent gap days (no point) vs. connected days (line across gap)

**Decision (revised during implementation — see below)**: Build the chart's `Entry` list containing only days that have a recorded weight, using each entry's true day-offset within the period as its x-value (`new Entry(dayIndex, weightValue)`, `dayIndex` NOT re-sequenced/compacted). Separately, force the chart's x-axis to always span the full period regardless of how many entries exist, via `xAxis.setAxisMinimum(0f)` and `xAxis.setAxisMaximum(days - 1f)`. `LineDataSet.Mode.LINEAR` connects consecutive entries in the list directly with a straight line, which — because gap days simply have no entry — automatically draws a straight line across any gap between two recorded points (FR-006) with no extra configuration.

**Rationale**: This keeps index-to-date mapping 1:1 and stable (`dayIndex == day offset within period`), so `IndexAxisValueFormatter` can address every day position directly — required for FR-003 (correct chronological position) and FR-007 (label thinning without breaking position mapping) — while `setAxisMinimum`/`setAxisMaximum` (confirmed present on `AxisBase` in the pinned MPAndroidChart v3.1.0 dependency, `com.github.PhilJay:MPAndroidChart:v3.1.0`) guarantees the axis never auto-shrinks to only the entries that exist, which is the root cause of today's bug.

**Revision note**: An earlier version of this decision proposed using `Float.NaN` y-values for gap days so every day still got an `Entry`, relying on MPAndroidChart to skip NaN entries when drawing points/lines. Before implementing, the actual `MPAndroidChart-v3.1.0.aar` bytecode was inspected (`LineChartRenderer`, `Entry` — decompiled via `javap`) and contains **no NaN-handling logic at all** in the renderer's drawing methods. That assumption was unverified and incorrect for this exact pinned version, so it was replaced with the sparse-entries-plus-explicit-axis-bounds approach above, which relies only on confirmed, decompiled-and-verified public API (`setAxisMinimum`/`setAxisMaximum`, `AxisBase` in the same `.aar`).

**Alternatives considered**:
- Keep today's sparse `Entry(index, value)` construction (index = position among only recorded points) and separately annotate the axis with the full date range. Rejected: this is effectively the current buggy design — point spacing wouldn't reflect true elapsed time (violates FR-003, SC-002).
- `Float.NaN`-based full-density entries (original decision). Rejected after bytecode verification — unsupported by the pinned library version's renderer.

## Decision 3: Axis label thinning for 30/90-day periods

**Decision**: Use MPAndroidChart's `XAxis` label count/interval controls (e.g. `setLabelCount` with `force=false`, or a custom `IndexAxisValueFormatter` that returns an empty string for indices not on the thinning interval) so only a subset of day positions print a date label, while every day index still exists on the axis and can hold a point per FR-007.

**Rationale**: MPAndroidChart is the existing charting library already in use (`WeightProgressActivity.java:12-17`); it has built-in support for label count reduction on dense axes, avoiding a hand-rolled thinning algorithm.

**Alternatives considered**:
- Fixed labels every Nth day is one exact rule that could be chosen; the precise thinning interval (e.g. every 5th vs. every 7th day) is a task-level UI detail, not a spec-level requirement — FR-007 only requires that thinning happens and every day keeps its position.

## Decision 4: Handling the "graph hidden when <2 points" behavior removal

**Decision**: Remove the existing guard that hides the chart when the recorded-weight count is below 2 (`WeightProgressActivity.java:119-124`); always call the chart-rendering path once a period is selected. When zero weights are recorded, the axis renders with no points; when exactly one is recorded, `LineDataSet` naturally draws no line for a single point (no adjacent non-NaN value to connect to), satisfying FR-004a without special-casing.

**Rationale**: Directly resolves the Q1 clarification answer (spec Clarifications section) and matches FR-004/FR-004a. Confirmed via MPAndroidChart's default behavior — a `LineDataSet` with one visible value plus NaN values elsewhere draws only the point, no line, without extra configuration.
