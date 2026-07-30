# Feature Specification: Weight Graph Shows Full Date Range

**Feature Branch**: `077-weight-graph-missing-dates`
**Created**: 2026-07-24
**Status**: Draft
**Input**: User description: "Graph is only showing dates where a weight exists. It needs to show dates that are missing weights. For example if a 7 day graph only has two weights then 7 days show but only points exists on the dates with weights recorded. Consider the same for a 30 day and 90 day graph."

## Clarifications

### Session 2026-07-24

- Q: When two recorded weights are separated by one or more gap days (no weight recorded), should the connecting line between those two points be drawn straight across the gap, or should the line break at the gap? → A: Straight line across gaps — a continuous line connects any two consecutive recorded points, spanning across gap days.
- Q: With the full date range always shown, a 30/90-day view has too many days to legibly print every date as an axis label — how should labels be handled? → A: Thin out labels while keeping every day's position on the axis — only a subset of date labels are printed to avoid crowding, but every day still occupies its correct position and can hold a point.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - See the full selected period on the weight graph (Priority: P1)

A user viewing their weight progress graph selects a 7-day, 30-day, or 90-day period. Today, the graph only shows dates that actually have a recorded weight, so a sparsely-logged period appears compressed and misleading (e.g. two weigh-ins three weeks apart look adjacent). The user needs the graph to always represent the full selected period, so gaps in logging are visible as gaps rather than being hidden.

**Why this priority**: This is the core problem — without the full date range, the graph misrepresents time and users can't accurately judge their weigh-in consistency or read trends against real elapsed time. This is the entire scope of the requested change.

**Independent Test**: Select the 7-day period on a date range where only 2 of the 7 days have a recorded weight. Verify the graph's date axis spans all 7 days, and a plotted point appears only on the 2 dates that have data.

**Acceptance Scenarios**:

1. **Given** the 7-day period is selected and only 2 of the last 7 days have a recorded weight, **When** the graph renders, **Then** the date axis shows all 7 days and points appear only on the 2 dates with recorded weights.
2. **Given** the 30-day period is selected and weights are recorded on a scattered subset of days, **When** the graph renders, **Then** the date axis shows all 30 days and points appear only on the dates with recorded weights.
3. **Given** the 90-day period is selected and weights are recorded on a scattered subset of days, **When** the graph renders, **Then** the date axis shows all 90 days and points appear only on the dates with recorded weights.
4. **Given** the selected period has a weight recorded on every day, **When** the graph renders, **Then** the graph looks the same as it does today (a point on every date).

---

### Edge Cases

- What happens when the selected period has zero recorded weights? The full date range must still render on the axis, with no points plotted.
- What happens when a recorded weight falls exactly on the first or last day of the selected period? It must be plotted at the correct position within the full range, not shifted.
- What happens when the selected period has fewer than two recorded weights? See FR-004.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The weight graph MUST display every date in the selected period (7, 30, or 90 days) along its date axis, regardless of whether a weight was recorded on that date.
- **FR-002**: The weight graph MUST plot a point only on dates within the selected period that have a recorded weight; dates without a recorded weight MUST NOT show a point.
- **FR-003**: The date axis MUST preserve the true chronological spacing of the full period — a date with no recorded weight still occupies its correct position on the axis relative to dates that do have data.
- **FR-004**: The weight graph MUST always render the full date range for the selected period, even when zero or one weight is recorded in that period — the graph must no longer hide itself below a minimum point count.
- **FR-004a**: When exactly one weight is recorded in the selected period, the graph MUST display that single point without drawing a connecting line (a line requires at least two points).
- **FR-005**: This full-date-range behavior MUST apply consistently across all three selectable periods: 7-day, 30-day, and 90-day.
- **FR-006**: When two recorded weights are separated by one or more gap days with no recorded weight, the graph MUST draw a straight connecting line directly between those two points, spanning across the gap days without a visual break.
- **FR-007**: For periods with more days than can be legibly labeled (30-day and 90-day views), the graph MUST reduce the number of printed date labels on the axis while still reserving a distinct position for every day in the period — every day remains selectable for a data point even when its label is not printed.

### Key Entities

- **Weight Entry**: A user-recorded body weight tied to a specific date. Not every date in a selected period will have one.
- **Selected Period**: The 7-day, 30-day, or 90-day window of consecutive calendar dates the user has chosen to view, always ending on the current date.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: For any selected period (7/30/90 days), the number of distinct day positions on the graph's axis always equals the full period length, independent of how many weights were actually recorded (printed date labels may be thinned per FR-007, but every day still occupies its own position).
- **SC-002**: Users can visually distinguish logging gaps from consistent daily logging by looking at point spacing alone, without needing to cross-reference a separate list of dates.
- **SC-003**: 100% of recorded weights within a selected period appear at their chronologically correct position on the graph.
