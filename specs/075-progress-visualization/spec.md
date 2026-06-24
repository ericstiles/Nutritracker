# Feature Specification: Progress Visualization

**Feature Branch**: `075-progress-visualization`  
**Created**: 2026-06-22  
**Status**: Draft  
**Input**: User description: "Add a chart or trend view showing weight and calorie intake over time, so the user can visually track progress and spot when trends drift from the target."

## Clarifications

### Session 2026-06-22

- Q: How does the user navigate to the progress screen from the dashboard? → A: Weight visualization is accessed by tapping the existing weight chip on the dashboard — navigates to a dedicated weight progress page. Nutritional content visualization is a separate view with a different visualization approach, not combined with weight on the same screen.
- Q: How should the user access the nutrition trends view? → A: Tapping the daily nutrition totals area on the dashboard navigates to the nutrition trends view.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - View Weight Trend (Priority: P1)

As a user tracking my weight, I want to tap the weight chip on the dashboard and see a line chart of my daily morning weight over time so I can visually confirm whether I'm trending toward my goal.

**Why this priority**: Weight trend is the single most valuable visualization — raw daily numbers fluctuate, but a trend line reveals real progress. Without this, the user has to mentally track direction from individual readings.

**Independent Test**: Can be fully tested by tapping the weight chip on the dashboard and verifying a weight line chart renders with data from daily snapshots. Delivers immediate visual feedback on weight trajectory.

**Acceptance Scenarios**:

1. **Given** the user has weight entries for the last 30 days, **When** they tap the weight chip on the dashboard, **Then** a dedicated weight progress page opens showing a line chart of weight values plotted by date with the most recent date on the right.
2. **Given** the user has fewer than 2 weight entries, **When** they tap the weight chip, **Then** a message indicates insufficient data to display a trend (e.g., "Log at least 2 days of weight to see your trend").
3. **Given** the user has weight entries spanning 90+ days, **When** they tap the weight chip, **Then** the chart defaults to showing the most recent 30 days.

---

### User Story 2 - View Nutritional Content Trends (Priority: P2)

As a user tracking nutrition, I want to view my nutritional intake trends (calories, protein, carbs, fat) over time in a separate visualization so I can spot patterns and adjust my diet.

**Why this priority**: Nutritional data is already logged via food entries. A dedicated nutrition trend view — separate from the weight chart — lets the user focus on intake patterns without conflating them with weight data.

**Independent Test**: Can be tested by tapping the daily nutrition totals area on the dashboard and verifying nutritional values are displayed over time sourced from daily food entry totals.

**Acceptance Scenarios**:

1. **Given** the user has food entries for multiple days, **When** they open the nutrition trends view, **Then** daily nutritional values are displayed over time.
2. **Given** the user has days with no food entries, **When** they view the nutrition trends, **Then** those days show as gaps (not as zero).
3. **Given** the user has food entries for only 1 day, **When** they open the nutrition trends view, **Then** a message indicates insufficient data to display a trend.

---

### User Story 3 - Navigate Date Range (Priority: P3)

As a user reviewing my progress, I want to change the time window of a chart so I can zoom out to see long-term trends or zoom in to examine a specific period.

**Why this priority**: The default 30-day view covers the common case, but users who have been tracking for months need to see the bigger picture, and users investigating a plateau may want to focus on a 7-day window.

**Independent Test**: Can be tested by selecting different date range options and verifying the chart updates to show data for the chosen period.

**Acceptance Scenarios**:

1. **Given** the user is viewing a progress chart (weight or nutrition), **When** they select "7 days", **Then** the chart shows only the most recent 7 days of data.
2. **Given** the user is viewing a progress chart, **When** they select "90 days", **Then** the chart shows the most recent 90 days of data.
3. **Given** the user selects a range longer than their available data, **When** the chart renders, **Then** it shows all available data without error, starting from the earliest entry.

---

### Edge Cases

- What happens when the user has weight data but no nutrition data (or vice versa)? Each visualization is independent — one works without the other.
- What happens when there is only one data point? Display the single point but show the "insufficient data" message instead of a trend line.
- How does the chart handle very large calorie values (e.g., 5000+ cal days)? The Y-axis auto-scales to fit the data range.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Tapping the weight chip on the dashboard MUST navigate to a dedicated weight progress page.
- **FR-002**: The weight progress page MUST render a line chart showing daily morning weight values over time, sourced from the local daily snapshots table.
- **FR-003**: Tapping the daily nutrition totals area on the dashboard MUST navigate to a dedicated nutrition trends view showing daily nutritional intake (calories, protein, carbs, fat) over time, sourced from aggregated local food entry data.
- **FR-004**: Weight and nutritional trends MUST be separate views, not combined on a single chart.
- **FR-005**: Each visualization MUST default to showing the most recent 30 days of data when opened.
- **FR-006**: Each visualization MUST allow the user to switch between predefined date ranges: 7 days, 30 days, and 90 days.
- **FR-007**: System MUST display a meaningful empty state when insufficient data exists (fewer than 2 data points for a given metric).
- **FR-008**: System MUST handle gaps in data (days with no entries) without plotting false zero values.
- **FR-009**: System MUST load chart data from the local SQLite database without requiring network connectivity.

### Key Entities

- **Weight Data Point**: A date and the morning weight value recorded in the daily snapshots table.
- **Nutrition Data Point**: A date and the daily totals for calories, protein, carbs, and fat from food entries.
- **Date Range**: A time window (7, 30, or 90 days) that controls which data points are visible on a chart.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can view their weight trend with a single tap on the weight chip from the dashboard.
- **SC-005**: Users can view their nutrition trends with a single tap on the daily totals area from the dashboard.
- **SC-002**: Each progress view renders chart data in under 1 second for up to 90 days of history.
- **SC-003**: Users can switch between 7-day, 30-day, and 90-day views with a single tap.
- **SC-004**: Each chart correctly reflects 100% of locally stored data for the selected date range (no data loss or misrepresentation).

## Assumptions

- Weight data comes from the existing `daily_snapshots` table via `DailySnapshotDao`.
- Nutritional data is derived from aggregating `food_entries` via `FoodEntryDao.getDailyTotals()`.
- No network calls are needed — all data is sourced from the local SQLite database.
- The charting library choice is deferred to the planning phase.
- The weight progress page is a new Activity navigated to from the weight chip.
- The nutrition trends visualization approach (chart type, entry point) is intentionally left open for the planning phase to determine the best fit.
