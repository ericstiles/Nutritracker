# Feature Specification: Always Show Date Label for Recorded Weight Points

**Feature Branch**: `078-weight-graph-label`
**Created**: 2026-07-30
**Status**: Draft
**Input**: User description: "On the weight progress graph, when a data point has a connecting line drawn to or from it (meaning it is a recorded weight, not a gap day), its date label on the x-axis should always be shown, even on the 30-day and 90-day views where labels are otherwise thinned out to avoid crowding."

## Clarifications

### Session 2026-07-30

- Q: Should the date label force-show for a lone recorded weight in a period where it's the only recording (so no line is actually drawn anywhere, since a single point can't form a line)? → A: Yes — always show the label for any recorded weight, even a lone point with no line touching it.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - See the date for every recorded weight point (Priority: P1)

A user viewing their weight progress graph on the 30-day or 90-day view wants to know exactly which date each visible data point corresponds to. Most axis labels are hidden on these views to reduce clutter (per feature 077's label-thinning behavior). Today, a recorded weight that falls on a "thinned" index shows a point on the chart but no date label beneath it, forcing the user to count grid lines or cross-reference their entry history to figure out which day it represents.

**Why this priority**: This is the entire scope of the feature — a single, self-contained refinement to the existing weight graph.

**Independent Test**: Record weights on non-adjacent days within a 30-day or 90-day period such that at least one recorded day falls on a normally-thinned index; select that period's chip and verify the date label under every recorded point is visible, while labels on days between the interval markers that have no recording stay hidden.

**Acceptance Scenarios**:

1. **Given** the 30-day view where labels are normally shown only every 5th index, **When** a weight is recorded on a day that isn't a multiple of 5, **Then** that day's date label is shown on the x-axis in addition to the regular interval labels.
2. **Given** the 90-day view where labels are normally shown only every 9th index, **When** a weight is recorded on a day that isn't a multiple of 9, **Then** that day's date label is shown on the x-axis in addition to the regular interval labels.
3. **Given** the 7-day view, **When** any day has a recorded weight, **Then** behavior is unchanged, since every day's label is already shown on the 7-day view.
4. **Given** a period with no recorded weights at all, **When** the user selects that period, **Then** only the regular thinned interval labels are shown, same as today.

---

### Edge Cases

- A recorded day that already coincides with a regular interval label index shows that label exactly once — no duplicate rendering.
- If nearly every day in a 30-day or 90-day period has a recorded weight, nearly all date labels will show, which may visually crowd the axis. This is an accepted tradeoff — showing the correct date for every recorded point takes priority over label spacing.
- The first and last day of the period follow the same rule as any other day: recorded weight ⇒ label shown, no special-casing.
- A period with exactly one recorded weight (no line drawn anywhere, since a single point can't form a line) still shows that one date label — the rule is keyed on "has a recorded weight," not on whether a line segment happens to touch the point.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The weight graph MUST show the date label for every day that has a recorded weight, regardless of the period's usual label-thinning interval.
- **FR-002**: The weight graph MUST continue to show date labels at the existing thinning interval for days without a recorded weight, unchanged from current behavior across the 7/30/90-day views.
- **FR-003**: When a day is both on the regular thinning interval and has a recorded weight, the graph MUST show its date label exactly once.
- **FR-004**: This behavior applies uniformly to the 7-day, 30-day, and 90-day views (the 7-day view already shows every label today, so it has no visible change).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: On the 30-day or 90-day view, a user can identify the exact date of any visible weight point on the graph without counting grid lines or cross-referencing a separate list, 100% of the time.
- **SC-002**: Selecting the 7-day chip shows no behavior change compared to today (every date is already labeled).
