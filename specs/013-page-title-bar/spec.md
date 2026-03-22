# Feature Specification: Custom Page Title Bar with Back Arrow

**Feature Branch**: `013-page-title-bar`
**Created**: 2026-03-22
**Status**: Draft
**Input**: User description: "In place of NutriTrack on the app I want to have the Page name with the previously added arrow. Also reduce the padding or margin for this title section"

## Clarifications

### Session 2026-03-22

- Q: Should the page name + back arrow title bar apply to all secondary screens, or only the original 5 listed? → A: All 8 secondary screens (Meal Detail, Edit Entries, Edit Entry, Food Detail, Settings, Add Food to List, Scan Label, Cleanup Confirm).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Page name replaces app name in title bar (Priority: P1)

When a user navigates to any secondary screen (Meal Detail, Edit Entries, Edit Entry, Food Detail, Settings, Add Food to List, Scan Label, Cleanup Confirm), the title bar shows the name of that specific page instead of the generic app name "NutriTrack". A back arrow appears to the left of the title, allowing the user to return to the previous screen. The title section takes up minimal vertical space.

**Why this priority**: Core visual change requested. All other improvements are irrelevant without this being correct first.

**Independent Test**: Navigate from the Dashboard to any secondary screen and verify the page name (not "NutriTrack") appears in the title bar alongside a back arrow.

**Acceptance Scenarios**:

1. **Given** the user is on the Dashboard, **When** they tap a meal chip (e.g., "Breakfast"), **Then** the Meal Detail screen opens with "Breakfast" as the title and a back arrow to the left of it.
2. **Given** the user is on the Dashboard, **When** they tap "Edit Entries", **Then** the Edit Entries screen opens with "Edit Entries" as the title and a back arrow.
3. **Given** the user is on a secondary screen, **When** they tap the back arrow, **Then** they are returned to the previous screen.
4. **Given** any secondary screen is open, **When** the user views the title bar, **Then** "NutriTrack" is not visible anywhere in the title area.

---

### User Story 2 - Reduced title section padding (Priority: P2)

The vertical space consumed by the title bar on each secondary screen is minimized so that more content is visible without scrolling.

**Why this priority**: Directly requested alongside User Story 1. Reduces wasted screen real estate on smaller devices.

**Independent Test**: Open any secondary screen and measure the height of the title bar — it should be visibly more compact than the previous version that used large padding.

**Acceptance Scenarios**:

1. **Given** a secondary screen is open, **When** the user views the title area, **Then** the padding/margin above and below the title text and back arrow is compact (no excessive whitespace).
2. **Given** the user is on the Food Detail screen, **When** viewing the title bar, **Then** the title bar occupies no more vertical space than a standard compact toolbar height.

---

### Edge Cases

- What happens on the Dashboard (main/root screen)? The Dashboard has no back arrow since it is the root screen; this feature only applies to secondary screens.
- What if a screen is opened with a dynamic title (e.g., a meal name like "Breakfast")? The dynamic title passed to the screen must be displayed correctly.
- What if a user presses the hardware/system back button instead of the on-screen arrow? Both should behave identically — navigate back to the previous screen.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Every secondary screen (Meal Detail, Edit Entries, Edit Entry, Food Detail, Settings, Add Food to List, Scan Label, Cleanup Confirm) MUST display its own page name as the title in the title bar.
- **FR-002**: The generic app name "NutriTrack" MUST NOT appear in the title bar of any secondary screen.
- **FR-003**: Each secondary screen title bar MUST include a left-pointing back arrow to the left of the title text.
- **FR-004**: Tapping the back arrow MUST navigate the user back to the previous screen.
- **FR-005**: The on-screen back arrow and the device system back button MUST produce the same navigation result.
- **FR-006**: The title bar section MUST have minimal vertical padding so content starts near the top of the screen.
- **FR-007**: The Meal Detail screen title MUST reflect the specific meal name (e.g., "Breakfast", "Lunch") rather than a generic label.
- **FR-008**: The Dashboard screen is out of scope — it does not receive a back arrow or title change.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% of secondary screens (all 8) show the correct page name (not "NutriTrack") in the title bar.
- **SC-002**: 100% of secondary screens display a functional back arrow that returns the user to the previous screen in one tap.
- **SC-003**: The title bar vertical height is visibly compact — no larger than a standard toolbar height — across all secondary screens.
- **SC-004**: Zero regressions on existing navigation: all screens continue to open and close correctly after the change.

## Assumptions

- The Dashboard (root screen) is not modified by this feature.
- The back arrow icon used is the existing left-chevron drawable already present in the project.
- Screen titles are static strings defined in the app's string resources, except for Meal Detail which receives the meal name dynamically from the calling screen.
- No animation or transition changes are in scope beyond what the platform provides by default.
