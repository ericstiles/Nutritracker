# Feature Specification: Add Food UX Fixes

**Feature Branch**: `020-add-food-ux-fixes`
**Created**: 2026-03-30
**Status**: Draft
**Input**: User description: "Add Food UX Fixes: (1) Auto-focus the search bar and show the keyboard when the Add Food screen opens so users can start typing immediately without tapping first. (2) Pin the Add Food confirm button to the bottom of the screen so it stays in a fixed position regardless of list length, instead of floating after the last list item."

## Clarifications

### Session 2026-03-30

- Q: When navigating back to the Add Food screen after viewing food detail, should the keyboard re-appear automatically? → A: Yes — re-show keyboard every time the screen appears (on resume too).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Instant Search on Screen Open (Priority: P1)

A user taps a meal chip or the Add Food button and the Add Food screen opens. The search bar is already focused and the keyboard is visible — they can immediately start typing a food name without tapping the search field first. This behaviour applies on every appearance of the screen, including when navigating back from food detail.

**Why this priority**: This is the most frequent friction point. Every single food-add flow requires a keyboard interaction, so eliminating the extra tap saves time on every log entry. Without it, the screen is ready but not usable until the user taps.

**Independent Test**: Open the Add Food screen and verify the keyboard is visible and the search field has focus before the user taps anything.

**Acceptance Scenarios**:

1. **Given** the user taps a meal chip to add food, **When** the Add Food screen finishes opening, **Then** the search bar has focus and the soft keyboard is visible without any user tap.
2. **Given** the Add Food screen is open with keyboard visible, **When** the user types a food name, **Then** search results filter immediately with no additional tap required.
3. **Given** the Add Food screen opens from the MealDetail "Add Food" button, **When** the screen is shown, **Then** focus and keyboard are present in the same way as the chip flow.
4. **Given** the user navigated to food detail and pressed back to return to Add Food, **When** the Add Food screen becomes visible again, **Then** the search bar has focus and the keyboard is visible.

---

### User Story 2 - Stable Cancel Button Position (Priority: P2)

A user browses the food list on the Add Food screen. As the list grows or shrinks with search results, the cancel button remains anchored to the bottom of the screen — it never moves or scrolls out of view.

**Why this priority**: A button that shifts position as content changes breaks muscle memory and forces the user to re-locate it. Pinning it eliminates this confusion. It is lower priority than auto-focus because the button is findable even when misplaced, while the missing keyboard actively blocks input.

**Independent Test**: Open the Add Food screen, verify the cancel button is at the bottom; type a query with many results and verify the button stays at the same position.

**Acceptance Scenarios**:

1. **Given** the food list has no results, **When** the Add Food screen is shown, **Then** the cancel button is anchored at the bottom of the screen.
2. **Given** the food list has many results that overflow the screen, **When** the user scrolls the list, **Then** the cancel button does not scroll — it stays fixed at the bottom.
3. **Given** the keyboard is visible (from auto-focus), **When** the list is shown, **Then** the cancel button sits just above the keyboard, not hidden behind it.
4. **Given** the user dismisses the keyboard, **When** the keyboard hides, **Then** the cancel button moves down to the bottom edge of the screen.

---

### Edge Cases

- What happens when the screen opens on a device with a hardware keyboard (no soft keyboard)? Focus is applied but no soft keyboard is shown — this is acceptable default behaviour.
- What happens if the food list is empty? The cancel button is still pinned at the bottom; any empty-state messaging appears in the scrollable area above it.
- What happens on small-screen devices where the keyboard covers most of the screen? The cancel button sits above the keyboard; the search results area is reduced but still scrollable.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The Add Food screen MUST apply focus to the search input field on every appearance of the screen, without any user interaction.
- **FR-002**: The soft keyboard MUST be displayed automatically every time the Add Food screen becomes visible, including on back-navigation return.
- **FR-003**: The cancel button MUST be rendered outside the scrollable food list, anchored to the bottom of the screen.
- **FR-004**: The cancel button position MUST NOT change as the food list grows or shrinks.
- **FR-005**: The cancel button MUST remain visible above the keyboard when the keyboard is displayed.
- **FR-006**: The scrollable food list MUST occupy all available space between the search bar and the pinned cancel button.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can begin typing a food search within 0 taps of the screen appearing (keyboard is already visible), both on first open and on return from food detail.
- **SC-002**: The cancel button occupies the same screen position whether the list has 0 or 100 results.
- **SC-003**: The cancel button is never hidden or off-screen when the Add Food screen is in a normal browsing state.
- **SC-004**: Scrolling the food list does not cause the cancel button to move or disappear.

## Assumptions

- The Add Food screen is `MainActivity` in the current codebase (the food search screen launched from meal chips and the MealDetail Add Food button).
- "Cancel button" refers to the existing button that dismisses the Add Food screen without adding a food item.
- No new UI controls are added; this spec covers layout and focus behaviour changes only.
