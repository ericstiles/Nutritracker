# Research: Always Show Date Label for Recorded Weight Points

**Feature**: 078-weight-graph-label
**Date**: 2026-07-30

No `NEEDS CLARIFICATION` markers remain in the spec or Technical Context (the one scope ambiguity — whether a lone recorded point with no line should still force its label — was resolved during `/speckit.clarify`). This document records the technical decision needed to move from spec to design.

## Decision 1: Where and how to force the label for recorded-but-thinned days

**Decision**: Modify the existing label-building condition in `WeightProgressActivity.loadWeightData` (`WeightProgressActivity.java:131`) from:

```java
dateLabels.add(distanceFromToday % labelInterval == 0 ? formatDateLabel(weightEntry.date) : "");
```

to force the label whenever the day has a recorded weight, in addition to the existing thinning-interval check:

```java
boolean onInterval = distanceFromToday % labelInterval == 0;
boolean hasRecordedWeight = weightEntry.weightLbs != null;
dateLabels.add((onInterval || hasRecordedWeight) ? formatDateLabel(weightEntry.date) : "");
```

**Rationale**: `weightEntry.weightLbs != null` is exactly the same condition already used one line earlier (`WeightProgressActivity.java:126`) to decide whether a day gets a plotted `Entry` — i.e., it's the existing, already-correct signal for "this day has a recorded weight" (equivalently: this is a day a line/point touches, or would be the sole point per the Q1 clarification). Reusing it keeps the fix a single boolean condition, touching no other method, no new fields, and no change to `labelIntervalForDays`, entry construction, or axis bounds (all unaffected, per FR-002/FR-004 which require the existing thinning and full-range-axis behavior to stay unchanged for non-recorded days).

**Alternatives considered**:
- Build a separate `Set<Integer>` of "recorded day indices" and union it against the thinning interval in a second pass. Rejected: unnecessary — the per-day `weightEntry.weightLbs != null` check is already available inline in the same loop iteration where the label string is built; a second pass would duplicate iteration for no benefit.
- Compute label visibility in a new helper method (`shouldShowLabel(...)`). Rejected: the logic is a single boolean expression; extracting a one-line helper adds indirection without improving readability or testability (YAGNI per constitution Governance section).

## Decision 2: Test strategy

**Decision**: Extend `WeightProgressActivityTest` (Robolectric) with new cases seeding a recorded weight on a day index that is *not* on the regular thinning interval for the 30-day and 90-day chips, then asserting `IndexAxisValueFormatter.getValues()[thatIndex]` is non-empty. Reuse the existing pattern from `weightProgress_thirtyDayChart_thinsAxisLabelsButKeepsFullDayCount` / `weightProgress_ninetyDayChart_thinsAxisLabelsButKeepsFullDayCount` (same file), which already asserts thinning occurs and inspects the formatter's label array directly.

**Rationale**: These existing tests already exercise the exact chart/formatter surface this feature touches; extending them (rather than writing a new test class) keeps assertions co-located with the behavior they cover and avoids duplicating `seedWeight`/`daysAgo` test helpers already defined in the file.
