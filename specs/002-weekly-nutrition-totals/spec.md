# Feature Specification: Daily & Weekly Nutrition Totals

**Feature Branch**: `002-weekly-nutrition-totals`
**Created**: 2026-03-18
**Status**: Draft
**Input**: User description: "Expand the dashboard to show daily and weekly nutrition summaries. Daily totals already exist (row 3 of the daily tab); this feature would add a weekly view that aggregates the last 7 daily tabs into a combined summary."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - View Weekly Nutrition Summary (Priority: P1)

As a user tracking my nutrition, I want to see my weekly totals (aggregated from the last 7 days) so I can understand my overall nutrition trends beyond a single day.

From the dashboard, I tap a "Weekly" toggle or tab to switch from the daily view to a weekly summary. The weekly view shows the same four metrics (Calories, Fat Calories, Protein, Fiber) summed across the last 7 days relative to the currently selected date. I can quickly compare my weekly intake to my goals.

**Why this priority**: The weekly view is the core new functionality. Daily totals already exist — the weekly aggregation is the primary value this feature delivers.

**Independent Test**: Can be fully tested by selecting a date with at least 7 days of logged data and verifying the weekly totals match the sum of those 7 daily tabs' row 3 values.

**Acceptance Scenarios**:

1. **Given** I am on the dashboard with today's date selected and daily tabs exist for the past 7 days, **When** I switch to the weekly view, **Then** I see Calories, Fat Calories, Protein, and Fiber summed across those 7 days.
2. **Given** I am on the dashboard and switch to the weekly view, **When** only 4 of the past 7 days have daily tabs, **Then** the weekly totals reflect only those 4 days (missing days contribute zero).
3. **Given** I am viewing the weekly summary, **When** I switch back to the daily view, **Then** I see the daily totals for the currently selected date.

---

### User Story 2 - Weekly View Follows Selected Date (Priority: P2)

As a user, I want the weekly summary to be relative to whatever date I have selected, so I can review past weeks — not just the current one.

When I change the selected date using the date picker, the weekly view updates to show the 7-day window ending on that selected date.

**Why this priority**: Without date-relative weekly totals, users can only see the current week. This makes the weekly view useful for historical review.

**Independent Test**: Can be tested by selecting a past date and verifying the weekly totals sum the 7 days ending on that date.

**Acceptance Scenarios**:

1. **Given** I have the weekly view active and select March 10 as my date, **When** the weekly view loads, **Then** it shows totals aggregated from March 4 through March 10.
2. **Given** I change the selected date while in the weekly view, **When** the new date is loaded, **Then** the weekly totals update to reflect the 7-day window ending on the new date.

---

### User Story 3 - Daily Average in Weekly View (Priority: P3)

As a user, I want to see daily averages alongside weekly totals so I can understand my average daily intake over the week.

The weekly view shows both the 7-day total and the daily average (total divided by the number of days with data) for each metric.

**Why this priority**: Averages provide more actionable insight than raw totals, but they depend on the weekly aggregation being in place first.

**Independent Test**: Can be tested by verifying the average equals the weekly total divided by the count of days that have data (not divided by 7 if some days are missing).

**Acceptance Scenarios**:

1. **Given** I am in the weekly view and all 7 days have data, **When** the view loads, **Then** the daily average for each metric equals the weekly total divided by 7.
2. **Given** I am in the weekly view and only 5 of the 7 days have data, **When** the view loads, **Then** the daily average for each metric equals the weekly total divided by 5.

---

### Edge Cases

- What happens when no daily tabs exist for any of the 7 days? The weekly view shows all zeros.
- What happens when the selected date is very early and fewer than 7 prior days of data exist? The system aggregates whatever days are available (even just 1) and calculates averages based on the count of days with data.
- What happens if a daily tab exists but row 3 has no values (empty totals)? That day is treated as having zero values and counts as a day without data for average calculations.
- What happens during a network error while fetching weekly data? The system shows an error message and allows the user to retry, preserving the last successfully loaded view.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST display a toggle or tab on the dashboard to switch between daily and weekly views.
- **FR-002**: System MUST aggregate Calories, Fat Calories, Protein, and Fiber from the daily totals (row 3) of the relevant daily tabs for the weekly view.
- **FR-003**: The weekly view MUST cover a 7-day window ending on the currently selected date (inclusive).
- **FR-004**: System MUST handle missing daily tabs gracefully by treating them as zero-value days.
- **FR-005**: System MUST display daily averages in the weekly view, calculated as total divided by the number of days with data.
- **FR-006**: The weekly view MUST update when the user changes the selected date.
- **FR-007**: System MUST show a loading indicator while fetching weekly data from multiple daily tabs.
- **FR-008**: System MUST allow the user to switch back to the daily view and retain the selected date.

### Key Entities

- **Weekly Summary**: An aggregation of up to 7 daily totals, containing summed values for Calories, Fat Calories, Protein, and Fiber, plus daily averages and the count of days with data.
- **Daily Totals** (existing): The four nutrition metrics read from row 3 of a single daily tab.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can switch between daily and weekly views with a single tap.
- **SC-002**: Weekly totals display within 5 seconds of switching to the weekly view.
- **SC-003**: Weekly totals accurately reflect the sum of available daily tabs for the 7-day window (verified against spreadsheet data).
- **SC-004**: Daily averages correctly account for only days with data (not fixed at 7).

## Assumptions

- The weekly view reuses the same four metrics currently shown in the daily view (Calories, Fat Calories, Protein, Fiber). Carbs remain excluded per existing design decisions.
- The 7-day window is defined as the selected date and the 6 preceding days.
- Daily tabs follow the existing `{month}/{day}` naming convention.
- The toggle between daily and weekly views is on the existing dashboard screen, not a separate screen.
