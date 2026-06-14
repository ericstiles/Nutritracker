# Feature Specification: Green Toolbar with Back Navigation on Manage Food List Screen

**Feature Branch**: `066-manage-food-toolbar`
**Created**: 2026-06-13
**Status**: Draft
**Input**: User description: "Add a green toolbar with a back arrow to the Manage Food List screen so users can navigate back. The toolbar should match the green style used on the screens that open when tapping a meal chip."

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Back Navigation from Manage Food List (Priority: P1)

The user opens the Manage Food List screen from the dashboard and sees a green title bar at the top that matches the visual style of other detail screens in the app. The bar displays the screen title and a back arrow on the left. Tapping the back arrow returns the user to the previous screen.

**Why this priority**: Without a visible back navigation control, users must rely on the device's hardware or gesture back button, which is inconsistent with the rest of the app's navigation pattern and may confuse users who expect an in-screen back control.

**Independent Test**: Open the app, navigate to Manage Food List from the dashboard. Verify a green bar with a back arrow and the title "Manage Food List" appears at the top. Tap the back arrow and confirm the dashboard is restored.

**Acceptance Scenarios**:

1. **Given** the user is on the Manage Food List screen, **When** the screen loads, **Then** a green title bar with a back arrow and the screen title "Manage Food List" is displayed at the top.
2. **Given** the green title bar is visible, **When** the user taps the back arrow, **Then** the user is returned to the previous screen (dashboard).
3. **Given** the Manage Food List screen is open, **When** the user presses the device back button, **Then** the user is returned to the previous screen (same behavior as tapping the back arrow).

---

### Edge Cases

- What if the Manage Food List screen is opened from a future entry point other than the dashboard? → Back navigation returns to whatever screen launched it (standard back-stack behavior).
- What if the green bar conflicts with the system action bar? → Only one bar should appear; the title bar style matches other screens that already resolve this correctly.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The Manage Food List screen MUST display a top navigation bar that is visually consistent with the green top bars on other detail screens in the app.
- **FR-002**: The navigation bar MUST display a left-pointing back arrow on the left side.
- **FR-003**: The navigation bar MUST display the screen title "Manage Food List".
- **FR-004**: Tapping the back arrow MUST navigate the user back to the previous screen.
- **FR-005**: The navigation bar background color MUST match the green used on other detail screens in the app.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% of users can visually identify the back navigation control on the Manage Food List screen without instruction.
- **SC-002**: Tapping the back arrow returns the user to the previous screen in a single tap with no perceptible delay.
- **SC-003**: The toolbar color and layout are visually indistinguishable from the toolbar on other app detail screens.

## Assumptions

- The green color used is the app's existing primary brand color already applied to all other detail screens — no new color is introduced.
- The screen title "Manage Food List" is static; no dynamic title changes are required.
- The existing shared title bar component used by other screens is the reference style for this feature.
- No additional toolbar actions (overflow menus, additional icons) are required beyond the back arrow and title.
