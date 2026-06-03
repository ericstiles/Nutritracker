# Feature Specification: Weight Entry Screen

**Feature Branch**: `042-weight-entry-screen`
**Created**: 2026-06-02
**Status**: Draft
**Input**: User description: "Redesign the daily weight entry UI. Replace the inline weight input row with a read-only label on the dashboard and a chip that opens a dedicated weight entry screen showing today's input, 7-day average, 7-day history table, and a Save button."

## Clarifications

### Session 2026-06-02

- Q: Should the Weight chip be visible in weekly view? → A: No — hide it in weekly view (same behavior as the old inline weight row).
- Q: Where in the chip grid does the Weight chip go? → A: New full-width row below the 3×2 meal chip grid; Weight chip spans the full row width.

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Record Today's Weight (Priority: P1)

The user taps the Weight chip on the dashboard and is taken to a dedicated weight entry screen. They enter their weight for the selected date, tap Save, and are returned to the dashboard where the updated weight is displayed in the nutrition card.

**Why this priority**: This is the primary action — logging weight. All other stories depend on data being entered.

**Independent Test**: Navigate to any date, tap the Weight chip, enter a weight, tap Save, verify the dashboard label shows the entered value.

**Acceptance Scenarios**:

1. **Given** the dashboard shows a selected date with no weight recorded, **When** the user taps the Weight chip, **Then** the weight entry screen opens with an empty input field and the selected date displayed.
2. **Given** the weight entry screen is open, **When** the user enters 185 and taps Save, **Then** the screen closes, the dashboard is shown, and "Weight: 185.0 lbs" appears in the nutrition card.
3. **Given** a weight of 200 was previously saved for today, **When** the user taps the Weight chip, **Then** the input field is pre-filled with 200.
4. **Given** the weight entry screen is open, **When** the user taps Save with the field empty, **Then** the screen closes and the dashboard weight label shows blank (weight cleared).
5. **Given** the weight entry screen is open, **When** the user enters a value outside 150–250 lbs, **Then** an error message is shown and the value is not saved.

---

### User Story 2 — View Weight History Table (Priority: P2)

Below the weight input on the weight entry screen, the user sees a table showing the last 7 days: each row has the date on the left and the recorded weight on the right. Dates with no entry show a blank in the weight column.

**Why this priority**: Contextual history helps the user track trends and verify past entries without switching screens.

**Independent Test**: Record weights on 3 of the last 7 days, open the weight entry screen, verify the table shows all 7 days with weights filled in for the 3 recorded days and blanks for the other 4.

**Acceptance Scenarios**:

1. **Given** weights recorded on some days within the last 7, **When** the weight entry screen opens, **Then** the table shows exactly 7 rows, one per day, with the most recent date at the top.
2. **Given** a day with no weight recorded, **When** that day appears in the table, **Then** the date is shown in the left column and the right column is blank.
3. **Given** a day with a recorded weight, **When** that day appears in the table, **Then** the weight in lbs is shown in the right column.

---

### User Story 3 — View 7-Day Average on Entry Screen (Priority: P2)

The weight entry screen shows the rolling 7-day average weight above the history table. If no weights are recorded for the period, the average is hidden or shows a placeholder.

**Why this priority**: The average provides immediate feedback on the trend without the user having to calculate it.

**Independent Test**: Record weights on 3 days within the last 7, open the weight entry screen, verify the displayed average equals the arithmetic mean of the 3 values.

**Acceptance Scenarios**:

1. **Given** weights of 180, 182, 184 recorded on 3 of the last 7 days, **When** the weight entry screen opens, **Then** the 7-day average shown is 182.0 lbs.
2. **Given** no weights recorded for the last 7 days, **When** the weight entry screen opens, **Then** the average is not displayed or shows "No data".

---

### User Story 4 — Dashboard Weight Label (Priority: P1)

On the dashboard, the weight row in the nutrition card shows today's recorded weight as a read-only label styled consistently with the calories, fat calories, protein, and fiber rows. If no weight is recorded for the selected date, the label value is blank. The inline editable weight field and Save button are removed.

**Why this priority**: This is the always-visible summary that motivates opening the detail screen; it must work alongside P1.

**Independent Test**: Record a weight for today, return to the dashboard, verify the weight row reads "Weight: 185.0 lbs" with no input field visible.

**Acceptance Scenarios**:

1. **Given** a weight of 175.5 is recorded for the selected date, **When** the dashboard is shown, **Then** the nutrition card displays "Weight: 175.5 lbs" as a non-editable label.
2. **Given** no weight is recorded for the selected date, **When** the dashboard is shown, **Then** the weight row label value is blank.
3. **Given** the user is in weekly view, **When** the dashboard is shown, **Then** the weight row shows the 7-day average (existing behavior preserved).

---

### Edge Cases

- What happens when the user navigates to a past date and opens the weight entry screen? The screen reflects that date's weight and history anchored to that date, not today's.
- What happens if the user enters a non-numeric value? An error message "Enter a valid number" is shown and the value is not saved.
- What happens on the first use with no weight history? The table shows 7 blank-weight rows and no average is displayed.
- What happens if the user taps the back button instead of Save? The weight is not saved and the dashboard is shown unchanged.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The dashboard nutrition card MUST display the selected date's recorded weight as a read-only label styled like the calories and fiber rows (label on left, value on right).
- **FR-002**: The dashboard MUST NOT show an inline weight input field or Save button.
- **FR-003**: The dashboard MUST include a "Weight" chip styled like the meal chips. It MUST appear in a dedicated full-width row directly below the 3×2 meal chip grid. The Weight chip MUST be hidden when the dashboard is in weekly view.
- **FR-004**: Tapping the Weight chip MUST open the weight entry screen for the currently selected dashboard date.
- **FR-005**: The weight entry screen MUST display the selected date prominently.
- **FR-006**: The weight entry screen MUST show a numeric input field pre-filled with the existing weight for the date (empty if none recorded).
- **FR-007**: The weight entry screen MUST display the 7-day rolling average above the history table; if no data exists for the period, it MUST show "No data".
- **FR-008**: The weight entry screen MUST display a table of the last 7 days with two columns: date (left) and weight in lbs (right). Dates with no recorded weight show a blank in the right column.
- **FR-009**: The history table rows MUST be ordered with the most recent date first.
- **FR-010**: The weight entry screen MUST include a Save button at the bottom of the screen.
- **FR-011**: Tapping Save MUST validate the entered value: if non-numeric, show "Enter a valid number"; if outside 150–250 lbs and not empty, show "Weight must be between 150 and 250 lbs".
- **FR-012**: Tapping Save with a valid value (or empty field) MUST persist the value and return to the dashboard.
- **FR-013**: After returning from the weight entry screen, the dashboard weight label MUST immediately reflect the newly saved value.
- **FR-014**: Tapping the Android back button on the weight entry screen (without tapping Save) MUST return to the dashboard without saving any changes.

### Key Entities

- **DailyWeight**: A weight value (lbs, decimal) associated with a calendar date; nullable (absent = not recorded). Already persisted via existing DAO and repository from feature 041.
- **WeightHistory**: The set of DailyWeight records for the 7-day window ending on (and including) the selected date.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: User can record today's weight in 2 taps from the dashboard (tap chip → enter value → tap Save).
- **SC-002**: The dashboard weight label updates within 1 second of returning from the weight entry screen.
- **SC-003**: The 7-day history table always shows exactly 7 rows regardless of how many entries exist.
- **SC-004**: The 7-day average is mathematically correct (arithmetic mean of recorded values only, rounded to 1 decimal place).
- **SC-005**: Navigating to a past date and opening the weight entry screen shows that date's data correctly.

## Assumptions

- Valid weight range: 150–250 lbs (inherited from feature 041). Values outside this range are rejected with a single error message.
- The Weight chip is added to the chip grid that already contains Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3.
- The history table shows the 7 days ending on the currently selected dashboard date (inclusive), not always the last 7 calendar days from today.
- The weight entry screen is date-aware: it always reflects the date selected on the dashboard.
- Back-button behavior (no-save) requires no confirmation dialog.
- The weekly average label in the nutrition card (weekly view) is unaffected by this redesign.
- The existing `DailySnapshotDao.getAverageWeight()` and `DailySnapshotRepository.getWeeklyAverageWeight()` methods from feature 041 are reused.
