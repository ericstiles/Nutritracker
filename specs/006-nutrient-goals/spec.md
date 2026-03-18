# Feature Specification: Nutrient Goals & Display Polish

**Feature Branch**: `006-nutrient-goals`
**Created**: 2026-03-18
**Status**: Draft
**Input**: User description: "Update daily totals display: add configurable daily protein goal (default 100g) and fiber goal (default 30g) to settings; protein and fiber percentages are calculated against these goal values, not total calories. Update weekly totals display: show integer percentages for all values; move nutrition card to top so extra space falls below it, keeping action buttons pinned to bottom."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Configure Daily Protein and Fiber Goals (Priority: P1)

A user wants to set personal daily targets for protein and fiber intake. Once set, the dashboard shows how close they are to hitting those goals today, expressed as a percentage of the configured target.

**Why this priority**: Percentages based on personal goals are immediately more meaningful than percentages of calories. Without this, the % values shown for protein and fiber are misleading.

**Independent Test**: Can be fully tested by setting a protein goal of 150g in Settings, then viewing the dashboard on a day with 75g protein logged — the display should show "75g (50%)".

**Acceptance Scenarios**:

1. **Given** the Settings screen is open, **When** the user enters 150 for protein goal and saves, **Then** the dashboard shows protein percentage as actual grams divided by 150, rounded to the nearest integer.
2. **Given** no goal has been configured, **When** the dashboard loads, **Then** protein defaults to a 100g goal and fiber defaults to a 30g goal.
3. **Given** a protein goal of 100g is set, **When** the user logs 120g protein, **Then** the dashboard shows "120g (120%)" — exceeding the goal is allowed and shown as-is.
4. **Given** a protein goal of 100g is set, **When** the user logs 0g protein, **Then** the dashboard shows "0g (0%)".
5. **Given** a fiber goal of 30g is set, **When** the user logs 10g fiber, **Then** the dashboard shows "10g (33%)" (10/30 × 100, rounded).

---

### User Story 2 - Dashboard Layout: Nutrition Card at Top (Priority: P2)

A user wants the nutrition summary to appear at the top of the dashboard immediately below the title, with the action buttons anchored at the bottom and free space in between — rather than the current layout where space is distributed evenly.

**Why this priority**: Visual polish that makes the most important information (today's nutrition) immediately visible without scanning the screen.

**Independent Test**: Can be verified visually — on a standard phone screen, the nutrition card is immediately below the title, the three action buttons are at the bottom, and blank space appears in the middle.

**Acceptance Scenarios**:

1. **Given** the dashboard is open, **When** the user views it, **Then** the nutrition card appears immediately below the title with no spacer above it.
2. **Given** the dashboard is open, **When** the user views it, **Then** the Add Food, Edit Entries, and Add to List buttons remain at the bottom of the screen.
3. **Given** a small screen device, **When** the dashboard is open, **Then** all buttons remain visible and accessible without scrolling.

---

### User Story 3 - Integer Averages on Weekly Totals (Priority: P3)

When viewing the weekly summary, all average values display as whole numbers rather than decimals, making the weekly view easier to scan.

**Why this priority**: Display consistency — weekly averages like "2857.14 cal/day" are harder to read than "2857 cal/day". Aligns with the daily view's integer-first display style.

**Independent Test**: Switch to Weekly view with a week of data — all average values in parentheses are whole numbers (no decimal points).

**Acceptance Scenarios**:

1. **Given** the weekly view is active with 7 days totalling 14,150 calories, **When** the display renders, **Then** the average shows "2021/day" (not "2021.43/day").
2. **Given** the weekly view is active with 0 days of data, **When** the display renders, **Then** averages show "0/day" without errors.
3. **Given** a weekly average that is exactly a whole number (e.g., 2000.0), **When** displayed, **Then** it shows "2000/day" (no trailing ".0").

---

### Edge Cases

- What happens when a goal is set to 0 or a negative number? The app must reject it with an error message; minimum valid goal is 1g.
- What happens if the goal input is non-numeric? Input is rejected and the previous saved value is preserved.
- What happens when weekly averages are already whole numbers? They display without a decimal point.
- What happens when actual intake greatly exceeds the goal (e.g., 500% protein)? The percentage is shown as-is with no cap.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Settings MUST include a numeric input for daily protein goal in grams, with a default value of 100.
- **FR-002**: Settings MUST include a numeric input for daily fiber goal in grams, with a default value of 30.
- **FR-003**: Goal inputs MUST reject values less than 1 and display a validation error message.
- **FR-004**: Configured goal values MUST persist across app sessions.
- **FR-005**: The daily dashboard MUST calculate protein percentage as `round(actual_grams / protein_goal × 100)`, displayed as an integer.
- **FR-006**: The daily dashboard MUST calculate fiber percentage as `round(actual_grams / fiber_goal × 100)`, displayed as an integer.
- **FR-007**: When no goal has been configured, protein percentage MUST use a default goal of 100g and fiber MUST use a default goal of 30g.
- **FR-008**: The dashboard layout MUST place the nutrition summary card immediately below the title, with no spacer above it.
- **FR-009**: The dashboard layout MUST keep the action buttons (Add Food, Edit Entries, Add to List) anchored to the bottom of the screen, with any free space appearing between the card and the buttons.
- **FR-010**: Weekly totals average values MUST display as integers (standard rounding — no decimal places in the average portion of the display).

### Key Entities

- **Protein Goal**: User-configured daily protein target in grams (integer, minimum 1, default 100).
- **Fiber Goal**: User-configured daily fiber target in grams (integer, minimum 1, default 30).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Protein percentage on the daily view correctly reflects the configured protein goal — verifiable by setting 150g goal with 75g actual intake and confirming "50%" is shown.
- **SC-002**: Fiber percentage on the daily view correctly reflects the configured fiber goal — verifiable by setting 30g goal with 10g actual intake and confirming "33%" is shown.
- **SC-003**: Goal values set in Settings persist after the app is fully closed and reopened.
- **SC-004**: All average values in the weekly view are whole numbers with no decimal points.
- **SC-005**: On a standard phone screen in portrait orientation, the nutrition card is visible at the top and all three action buttons are visible at the bottom simultaneously, with no scrolling required.

## Assumptions

- Protein and fiber goals are personal daily targets; no medically-enforced upper bound is needed beyond "must be ≥ 1g".
- The weekly view does not show goal-based percentages — only the daily view uses goals. The weekly improvement is limited to integer rounding of averages.
- Standard rounding means round half up (e.g., 0.5 → 1).
- Goal settings are stored alongside the existing app preferences (spreadsheet ID, retention period) — no new storage mechanism is needed.
- The protein and fiber label text on the dashboard ("Protein (g)", "Fiber (g)") does not need to change — the goal context is conveyed by the percentage value itself.
