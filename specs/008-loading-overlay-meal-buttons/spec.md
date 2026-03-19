# Feature Specification: Loading Overlay and Meal Quick-Link Chips

**Feature Branch**: `008-loading-overlay-meal-buttons`
**Created**: 2026-03-19
**Status**: Draft
**Input**: User description: "For the loading daily values notes I want an overlay of a the words instead of bumping the text down. Add a link button similar to the other buttons for Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3 in a 2x3 button pattern."

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Loading Indicator as Overlay (Priority: P1)

A user opens the dashboard or navigates to a different date. While the app fetches nutrition data, a loading message appears on top of the existing content rather than pushing the nutrition card and other elements downward on the screen. The layout stays stable; only the overlay appears and then disappears when data arrives.

**Why this priority**: The current behavior shifts the entire layout when loading text appears, causing visual jank. The overlay approach eliminates this shift and is a prerequisite to a polished feel before adding more interactive elements.

**Independent Test**: Navigate to a new date that requires a network fetch. The nutrition card and date selector remain in their fixed positions throughout; only a loading indicator appears on top. When data loads, the overlay disappears without any layout reflow.

**Acceptance Scenarios**:

1. **Given** the dashboard is displaying data, **When** the user navigates to a different date, **Then** the nutrition card and all other elements remain in their positions and a loading overlay appears on top of the content area.
2. **Given** a loading overlay is visible, **When** data finishes loading, **Then** the overlay disappears and the updated values are shown in place — no layout jump occurs.
3. **Given** a loading overlay is visible, **When** the data fetch fails, **Then** the overlay is dismissed and an error state is shown without any layout shift.

---

### User Story 2 — Meal Quick-Link Chips (Priority: P2)

A user wants to quickly navigate to add food for a specific meal — Breakfast, Snack 1, Lunch, Snack 2, Dinner, or Snack 3 — without having to select the meal in a subsequent step. Six chips arranged in a 2-column, 3-row grid are displayed on the dashboard directly below the nutrition summary card (daily totals). Tapping a chip opens the Add Food screen with that meal pre-selected.

**Why this priority**: Reduces the number of taps to log a meal-specific entry, which is the most frequent user action.

**Independent Test**: Tap "Lunch" chip — the Add Food screen opens with "Lunch" already selected as the meal. Tap "Snack 1" chip — the Add Food screen opens with "Snack 1" pre-selected. All six chips are visible in a 2×3 grid directly below the nutrition card.

**Acceptance Scenarios**:

1. **Given** the dashboard is open, **When** the user views the screen, **Then** six meal chips are displayed in a 2-column, 3-row grid directly below the nutrition summary card: Row 1 — Breakfast, Snack 1; Row 2 — Lunch, Snack 2; Row 3 — Dinner, Snack 3.
2. **Given** the meal chips are visible, **When** the user taps any meal chip, **Then** the Add Food screen opens with that meal pre-selected.
3. **Given** the meal chips are visible, **When** the user views them, **Then** their visual style uses the Choice Chip style (same as meal chips in the food entry screen).
4. **Given** the Add Food screen was opened via a meal chip, **When** the user completes or cancels adding food, **Then** they are returned to the dashboard.

---

### Edge Cases

- What happens if the Add Food screen does not support a pre-selected meal? The meal name is passed as a launch parameter; if the screen does not use it, the field defaults to its normal initial value.
- What happens if data is still loading when the user taps a meal chip? The tap is accepted and the Add Food screen opens normally.
- What happens on a small screen where the 2×3 grid is tight? Each chip column takes equal width; chip text is not truncated.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The loading indicator MUST be displayed as an overlay on top of the content area rather than as an inline element that shifts other content.
- **FR-002**: While loading, the nutrition summary card, date selector, and all action buttons MUST remain at their fixed positions — no layout movement.
- **FR-003**: The loading overlay MUST be dismissed when data has finished loading or when an error occurs.
- **FR-004**: The dashboard MUST display six meal quick-link chips: Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3.
- **FR-005**: The six meal chips MUST be arranged in a 2-column, 3-row grid (Row 1: Breakfast | Snack 1, Row 2: Lunch | Snack 2, Row 3: Dinner | Snack 3).
- **FR-006**: The meal chip grid MUST be positioned directly below the nutrition summary card (daily totals), above the date selector row.
- **FR-007**: Each meal chip MUST navigate to the Add Food screen with the corresponding meal pre-selected.
- **FR-008**: The meal chips MUST use the Choice Chip visual style (same as meal selection chips used elsewhere in the app).
- **FR-009**: The existing Add Food, Edit Entries, and Add to List buttons MUST remain on the dashboard — the meal chips are additive, not a replacement.

### Key Entities

- **Meal**: One of six named eating occasions — Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3 — used to categorize food entries.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: The dashboard layout does not shift or reflow when the loading state changes — verifiable by observing the position of the nutrition card before, during, and after a data fetch.
- **SC-002**: All six meal chips are visible without scrolling on a standard phone screen — verifiable by inspecting the dashboard on a reference device.
- **SC-003**: Tapping any of the six meal chips opens the Add Food screen with the correct meal pre-selected — verifiable by tapping each chip and confirming the meal field value.
- **SC-004**: The meal chips appear directly below the nutrition summary card — verifiable by visual inspection of the dashboard layout.

## Clarifications

### Session 2026-03-19

- Q: Should the meal grid use chips or full-width buttons, and where should it appear? → A: Use Choice Chip style (same as meal selection chips elsewhere in the app); position directly below the nutrition summary card (daily totals).
- Q: Should the full-width Add Food button be removed since meal chips replace it? → A: No — keep existing bottom buttons; meal chips are additive.

## Assumptions

- The Add Food screen already has a meal field; the chip passes the selected meal name to that screen as a launch parameter.
- The loading overlay is semi-transparent so the user can see the content beneath it.
- The meal chip grid is positioned immediately below the nutrition summary card and above the date selector row.
