# Feature Specification: Show Actual Date in Dashboard Header

**Feature Branch**: `027-dashboard-date-header`
**Created**: 2026-04-18
**Status**: Draft

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Header Shows the Selected Date (Priority: P1)

When a user opens the dashboard, the title at the top of the screen reflects the actual date being viewed rather than the static word "Today".

**Why this priority**: The current title "Today's Nutrition" is always static — it shows "Today" even when the user navigates to a past or future date, which is misleading. Replacing it with the real date eliminates ambiguity.

**Independent Test**: Open the dashboard on today's date and verify the header shows the current date. Then navigate to a different date and verify the header updates to match.

**Acceptance Scenarios**:

1. **Given** the dashboard is opened, **When** it loads on today's date, **Then** the header displays the current date (e.g., "Apr 18")
2. **Given** the user navigates to a previous date using the back arrow, **When** the date changes, **Then** the header updates to show that date
3. **Given** the user navigates to a future date, **When** the date changes, **Then** the header updates to show that future date
4. **Given** the user taps the "Today" button to return to today, **When** the view resets, **Then** the header shows today's date again

---

### Edge Cases

- What should the header show in weekly view? Assumption: show the week range (e.g., "Apr 14 – Apr 20") or just the start date — default to hiding the dynamic date title in weekly mode and keeping it as a static label.
- What date format should be used? Assumption: short month + day, matching the existing date nav display style (e.g., "Apr 18").

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The dashboard header MUST display the currently selected date dynamically whenever the user is in daily view.
- **FR-002**: The header date MUST update immediately whenever the selected date changes (via navigation arrows, calendar picker, or "Today" button).
- **FR-003**: The date shown in the header MUST match the date shown in the date navigation row.
- **FR-004**: In weekly view, the header MAY display a static label or week range — it MUST NOT display a misleading single date.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: The dashboard header never displays the word "Today" as a static label — it always shows the actual selected date in daily view.
- **SC-002**: Navigating between dates updates the header on every change, with no stale or incorrect date shown.
- **SC-003**: The date format in the header is human-readable and consistent with the rest of the dashboard date display.

## Assumptions

- The target for this change is the app bar title at the top of the dashboard screen (currently statically set to "Today's Nutrition" in the app manifest).
- The date format will follow the existing convention used in the date navigation row (short month name + day number, e.g., "Apr 18").
- Weekly view behavior is out of scope for P1; a static or neutral label is acceptable there.
- No new navigation or interaction is introduced — this is a display-only change to the header text.
