# Feature Specification: Dashboard Workout Chip

**Feature Branch**: `051-workout-chip`
**Created**: 2026-06-07
**Status**: Draft
**Input**: User description: "Move 'Add Workout' from a standalone button to a chip in the existing chip group above the date selector on the dashboard"

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Log a Workout From the Chip Group (Priority: P1)

When a user wants to log a workout, they tap an "Add Workout" chip that appears alongside the meal chips (Breakfast, Snack 1, Lunch, etc.) and the Weight chip in the chip group above the date selector. The existing standalone "Add Workout" button below the chips is removed. The chip launches the same workout logging flow as the old button did.

**Why this priority**: This is the entire feature. Consolidating the workout entry point into the chip group reduces visual clutter and gives the dashboard a more consistent layout — all quick-action entry points are in one place.

**Independent Test**: Open the dashboard; confirm "Add Workout" chip is visible in the chip group; tap it; confirm the workout logging screen opens. Confirm no standalone "Add Workout" button exists elsewhere on the dashboard.

**Acceptance Scenarios**:

1. **Given** the user is on the main dashboard, **When** they look at the chip group above the date selector, **Then** an "Add Workout" chip is visible alongside the meal and weight chips.
2. **Given** the user taps the "Add Workout" chip, **When** the chip is tapped, **Then** the workout logging screen opens — the same screen that was previously launched by the standalone button.
3. **Given** the dashboard is displayed, **When** the user scans the screen, **Then** the standalone "Add Workout" button that previously appeared below the chip group is no longer present.
4. **Given** the user is in weekly view, **When** they look at the chip group, **Then** the "Add Workout" chip is still visible (consistent with other chips).

---

### Edge Cases

- What if the chip group overflows horizontally? → The chip group already wraps to multiple rows; "Add Workout" follows the same wrapping behaviour.
- Where exactly in the group does the chip appear? → After the Weight chip (last in the group), preserving order: meals → Weight → Add Workout.
- Does the chip appearance change based on daily vs. weekly view? → No — it is always visible, same as the meal chips.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The dashboard chip group MUST include an "Add Workout" chip displayed after the Weight chip.
- **FR-002**: Tapping the "Add Workout" chip MUST open the workout logging screen with the currently selected date pre-filled, identical to the behaviour of the former standalone button.
- **FR-003**: The standalone "Add Workout" button MUST be removed from the dashboard layout.
- **FR-004**: The "Add Workout" chip MUST use the same visual style as the other action chips on the dashboard.
- **FR-005**: The chip MUST be visible in both daily and weekly view states.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can tap "Add Workout" from the chip group and reach the workout logging screen in one tap — no more taps than the previous button required.
- **SC-002**: The dashboard contains exactly one "Add Workout" entry point after the change (the chip); zero standalone buttons.
- **SC-003**: The chip group displays all existing chips plus "Add Workout" without any chips being cut off on a standard phone screen.

## Assumptions

- The "Add Workout" chip opens the identical workout logging screen the existing button launched; no change to that flow.
- The chip is placed at the end of the chip group (after Weight), not interleaved with meal chips.
- Chip styling follows the existing chip style used on the dashboard — no custom colour or size.
- The currently selected date is passed to the workout logging screen, consistent with the previous button behaviour.
