# Feature Specification: Capture Daily Weight

**Feature Branch**: `041-capture-daily-weight`
**Created**: 2026-05-31
**Status**: Draft
**Input**: User description: "Implement functionality to capture daily weight."

## Clarifications

### Session 2026-05-31

- Q: Does "current date" mean today's calendar date only, or whichever date is currently selected on the dashboard? → A: Whichever date is currently selected on the dashboard — weight can be entered or edited for any date the user navigates to.

### Session 2026-06-01

- Q: What should happen to the weight field when the user switches to weekly view? → A: Show the average weight for the week — calculated from all daily weights recorded within the 7-day period currently displayed.
- Q: How should the weekly average weight be labeled? → A: "Weekly avg: X lbs" — plain read-only label.
- Q: Should zero/negative inputs show a distinct error or share the range message? → A: Single message for all invalid inputs: "Weight must be between 150 and 250 lbs". Valid range narrowed from 50–999 to 150–250 lbs.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Record Weight for Selected Date (Priority: P1)

The user opens the dashboard and enters their body weight in pounds for the currently selected date. The value is saved locally and persists across app restarts.

**Why this priority**: Core deliverable — without the ability to record a weight, there is no feature. All other stories depend on this.

**Independent Test**: Can be fully tested by entering a weight value on the dashboard, closing the app, reopening it, and verifying the same value is still displayed for that date.

**Acceptance Scenarios**:

1. **Given** no weight recorded for the selected date, **When** the user enters a numeric weight value and confirms, **Then** the value is saved and displayed for that date.
2. **Given** a weight has already been recorded for the selected date, **When** the user enters a new value, **Then** the existing value is updated and the new value is displayed.
3. **Given** a weight recorded for the selected date, **When** the user navigates away and returns to the dashboard on the same date, **Then** the previously entered weight is still displayed.
4. **Given** the user has recorded weight on date A, **When** the user navigates to date B (which has no recorded weight), **Then** date B's weight field is blank (date A's value is not copied forward).
5. **Given** weights recorded on multiple dates, **When** the user navigates between those dates, **Then** each date shows its own independently stored weight value.

---

### User Story 2 - Clear/Remove Weight for Selected Date (Priority: P2)

The user can remove the recorded weight for the currently selected date — returning the field to an empty/unset state.

**Why this priority**: Correcting a mistaken entry is a basic data quality need; users must be able to undo a recording.

**Independent Test**: Can be tested by recording a weight, then clearing it, and verifying the field returns to empty and the empty state persists after navigating away and back to the same date.

**Acceptance Scenarios**:

1. **Given** a weight recorded for the selected date, **When** the user clears the value, **Then** the field returns to an unset/empty state and the cleared state persists after navigating away and back.
2. **Given** no weight recorded for the selected date, **When** the user attempts to clear, **Then** no error occurs and the field remains empty.

---

### User Story 3 - View Weekly Average Weight (Priority: P2)

When the user switches to weekly view, the weight section displays the average of all recorded daily weights within the 7-day period shown. This gives the user a quick summary of their weight trend for the week without requiring manual calculation.

**Why this priority**: Directly tied to the weekly view toggle that already exists on the dashboard; it makes weekly view meaningful for weight tracking without adding extra navigation.

**Independent Test**: Can be tested by recording weights on several days of a week, switching to weekly view, and verifying the displayed average equals the arithmetic mean of the recorded values.

**Acceptance Scenarios**:

1. **Given** weights recorded on 3 of the 7 days in the current week, **When** the user switches to weekly view, **Then** the weight section displays the average of those 3 recorded values (days with no weight are excluded from the average).
2. **Given** no weights recorded for any day in the current week, **When** the user switches to weekly view, **Then** the weight section is blank (no average to display).
3. **Given** a weight recorded on every day of the week, **When** the user switches to weekly view, **Then** the average of all 7 values is displayed.
4. **Given** the user is in weekly view showing an average weight, **When** the user switches back to daily view, **Then** the editable weight field for the selected date is shown again.

---

### Edge Cases

- What happens when the user enters 0 as their weight? Zero is not a valid body weight — rejected as invalid input with an error message; no value is saved.
- What happens when the user enters a non-numeric value? Input is rejected with a clear error message; no value is saved.
- What happens when the user enters a negative value? Rejected with an error message.
- What happens when the user enters an unreasonably large value (e.g. 300 lbs)? Rejected as out of valid range — valid range is 150–250 lbs.
- What happens when the user navigates to a different date while the weight field has unsaved text? The unsaved text is discarded; the weight field reloads with the saved value (or blank) for the new date.
- What happens when only 1 day in the week has a recorded weight? The average is that single value (displayed as-is, not labeled as an average of 1).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The app MUST provide a UI element on the main dashboard where the user can enter their body weight for the currently selected date (daily view only).
- **FR-002**: The entered weight value MUST be saved locally and associated with the selected date.
- **FR-003**: When the selected date changes (on load or navigation), the weight field MUST be refreshed to show the previously saved value for that date, or be blank if no value has been recorded.
- **FR-004**: The user MUST be able to update (overwrite) a previously recorded weight for the selected date.
- **FR-005**: The user MUST be able to remove (clear) a recorded weight, returning the day's record to an unset state (distinct from zero).
- **FR-006**: Weight values MUST support decimal precision (e.g. 185.5 lbs).
- **FR-007**: The system MUST reject input that is non-numeric, zero, negative, or outside the valid range of 150–250 lbs, and MUST display a single error message "Weight must be between 150 and 250 lbs" without saving. No distinct message is shown for zero or negative values — the range message covers all invalid cases.
- **FR-008**: A weight recorded for one date MUST NOT be displayed or applied to any other date's individual weight field.
- **FR-009**: In weekly view, the weight section MUST display a read-only label in the format **"Weekly avg: X lbs"** showing the arithmetic mean of all `weight_lbs` values recorded within the 7-day period, rounded to one decimal place. Days with no recorded weight are excluded from the calculation.
- **FR-010**: In weekly view, the weight section MUST be blank if no weights are recorded for any day in the displayed week.
- **FR-011**: Switching between daily and weekly view MUST update the weight display to match the active view mode without requiring manual refresh.

### Key Entities

- **DailySnapshot**: A per-date record associating a calendar date with an optional body weight value. The `daily_snapshots` table (created in feature 040) already exists in the data layer with a `weight_lbs` column; this feature adds the UI to read and write that field.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can record their weight in 3 taps or fewer from the main dashboard.
- **SC-002**: A recorded weight value persists correctly across app close/reopen 100% of the time.
- **SC-003**: Entering an invalid value (text, negative number, zero, out-of-range number) produces a visible error message and does not save any value.
- **SC-004**: The weight field for a given date shows blank when no weight has been recorded, and shows the correct saved value when one has — with no cross-date data leakage.
- **SC-005**: In weekly view, the displayed average weight correctly reflects only the days that have recorded values, excluding days with no entry.

## Assumptions

- Body weight is recorded in **pounds (lbs)** — no unit conversion or unit selection in this feature scope.
- The `daily_snapshots` table from feature 040 is the storage layer; this feature adds only the UI interaction on top of it.
- Weight entry is available for whichever date is currently selected on the dashboard (not restricted to today's date).
- Valid weight range: **150–250 lbs**. A single error message covers all invalid inputs (non-numeric, zero, negative, out-of-range): "Weight must be between 150 and 250 lbs".
- Unsaved weight field text is discarded when the user navigates to a different date.
- The weekly average is read-only — the user cannot edit weight directly from the weekly view summary.
- The weekly period matches how the existing weekly view is defined (7-day window ending on the selected date, consistent with `WeeklyTotalsService`).
