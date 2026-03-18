# Feature Specification: Date Navigation

**Feature Branch**: `003-date-navigation`
**Created**: 2026-03-18
**Status**: Draft
**Input**: User description: "Add date navigation controls to the main page alongside the existing calendar button. A back arrow (previous day) and forward arrow (next day) will wrap the displayed date. Next to the calendar add a today button to easily reset the date to today."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Navigate One Day Back or Forward (Priority: P1)

As a user, I want to tap a back arrow to go to the previous day and a forward arrow to go to the next day, so I can quickly browse my nutrition data day by day without opening the calendar picker.

The back and forward arrows are placed on either side of the displayed date. Tapping the back arrow changes the selected date to the previous day; tapping the forward arrow changes it to the next day. The dashboard updates to show data for the newly selected date.

**Why this priority**: This is the core navigation interaction — the arrows wrapping the date are the primary feature being added.

**Independent Test**: Can be fully tested by tapping the back arrow and verifying the date decrements by one day, then tapping the forward arrow and verifying it increments by one day, with the dashboard refreshing each time.

**Acceptance Scenarios**:

1. **Given** the dashboard shows March 18, **When** I tap the back arrow, **Then** the date changes to March 17 and the dashboard refreshes with March 17 data.
2. **Given** the dashboard shows March 18, **When** I tap the forward arrow, **Then** the date changes to March 19 and the dashboard refreshes with March 19 data.
3. **Given** I tap the back arrow multiple times quickly, **When** the taps register, **Then** the date decrements correctly for each tap without skipping or doubling.

---

### User Story 2 - Reset to Today (Priority: P2)

As a user who has navigated to a past or future date, I want a "Today" button next to the calendar so I can instantly return to the current date with one tap.

A "Today" button is displayed next to the existing calendar button. Tapping it sets the selected date to today's date and refreshes the dashboard.

**Why this priority**: The Today button is essential for usability — once users navigate away from today, they need a fast way back. It depends on the arrow navigation being in place to create the scenario where the user has navigated away.

**Independent Test**: Can be tested by navigating to a past date using any method, then tapping the Today button and verifying the date resets to the current date.

**Acceptance Scenarios**:

1. **Given** the dashboard shows March 10 (not today), **When** I tap the Today button, **Then** the date changes to today's date and the dashboard refreshes.
2. **Given** the dashboard already shows today's date, **When** I tap the Today button, **Then** the date remains today and no unnecessary refresh occurs.
3. **Given** I navigated several days back using the arrows, **When** I tap Today, **Then** the date jumps directly to today (not one day at a time).

---

### User Story 3 - Visual Layout of Navigation Controls (Priority: P3)

As a user, I want the date navigation controls to be visually clear and well-organized, with the arrows flanking the date and the Today button near the calendar, so I can find and use them without confusion.

The layout from left to right is: back arrow, date display, forward arrow, then the calendar button and Today button grouped together.

**Why this priority**: Layout and visual clarity enhance usability but are secondary to the controls actually working.

**Independent Test**: Can be tested by visually inspecting the dashboard to confirm arrows are on either side of the date, and the Today button is adjacent to the calendar button.

**Acceptance Scenarios**:

1. **Given** I open the dashboard, **When** I look at the date area, **Then** I see a back arrow to the left of the date and a forward arrow to the right.
2. **Given** I look at the controls near the calendar, **When** I scan the area, **Then** I see a Today button next to the calendar button.
3. **Given** I use the app on different screen sizes, **When** the layout renders, **Then** all navigation controls remain visible and accessible without overlapping.

---

### Edge Cases

- What happens when the user navigates to a date with no daily tab? The dashboard shows zero values for all metrics (existing behavior for missing tabs).
- What happens if the user navigates far into the future? Navigation is unrestricted — the user can go to any date, but the data will show zeros for dates without entries.
- What happens if the user taps the arrows rapidly? Each tap registers as a single day change; the system debounces or queues taps to prevent skipping or errors.
- What happens when the date changes at midnight while the app is open? The Today button always refers to the actual current date, so tapping it after midnight correctly navigates to the new day.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST display a back arrow control to the left of the date display that navigates to the previous day.
- **FR-002**: System MUST display a forward arrow control to the right of the date display that navigates to the next day.
- **FR-003**: Tapping either arrow MUST update the selected date and refresh the dashboard data.
- **FR-004**: System MUST display a "Today" button adjacent to the existing calendar button.
- **FR-005**: Tapping the Today button MUST set the selected date to the current date and refresh the dashboard.
- **FR-006**: The Today button MUST not trigger a data refresh if the selected date is already today.
- **FR-007**: All date navigation controls (arrows, calendar, Today) MUST keep the selected date in sync — changing the date via any control updates the display and data consistently.
- **FR-008**: Rapid taps on arrows MUST be handled gracefully, with each tap resulting in exactly one day of navigation.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can navigate to any adjacent day with a single tap (under 1 second response).
- **SC-002**: Users can return to today's date from any date with a single tap.
- **SC-003**: 100% of date navigation actions (arrow, Today, calendar) result in a consistent date displayed and matching data shown.
- **SC-004**: All navigation controls are visible and tappable without scrolling on the main dashboard.

## Assumptions

- The existing calendar button and date display remain in place; the new controls are additions, not replacements.
- There is no upper or lower date boundary for arrow navigation — users can navigate to any date.
- The Today button uses the device's current date (local time zone).
- The date display format remains unchanged from the current implementation.
