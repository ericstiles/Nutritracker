# Feature Specification: Meal-Context Add Food Flow and UI Density

**Feature Branch**: `024-meal-context-add-food`
**Created**: 2026-03-31
**Status**: Draft
**Input**: User description: "Meal-context Add Food flow and UI density improvements"

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Add Food Directly from a Meal (Priority: P1)

A user taps a meal chip on the Dashboard (e.g., Breakfast), views the Meal Detail screen, and taps "Add Food" there. The search screen opens with Breakfast pre-selected — the user finds their food and confirms, and they are returned to the Meal Detail screen automatically without any extra steps.

**Why this priority**: The existing global "Add Food" button requires the user to re-select the meal category inside the food detail screen, which is redundant when they arrived from a specific meal. Removing that step makes adding food faster and less error-prone.

**Independent Test**: From the Meal Detail screen for Breakfast, tap "Add Food", select a food, confirm the add — verify the user lands back on the Meal Detail screen with the new entry visible, and that no meal selection step was shown during the flow.

**Acceptance Scenarios**:

1. **Given** the user is on the Meal Detail screen for a specific meal, **When** they tap "Add Food", **Then** the food search screen opens with that meal already selected
2. **Given** the meal is pre-selected, **When** the food detail screen appears, **Then** the meal category selector is not visible — the user cannot change the meal mid-flow
3. **Given** the user selects a food and confirms the add, **When** the insert succeeds, **Then** the user is automatically returned to the Meal Detail screen without pressing back
4. **Given** the user presses back during the search or detail screens, **When** they reach the top of the back stack for this flow, **Then** they return to the Meal Detail screen

---

### User Story 2 — No "Add Food" on the Dashboard (Priority: P2)

The Dashboard no longer has a global "Add Food" button. Users who want to add food must navigate through a meal chip first, which ensures meal context is always set.

**Why this priority**: Removing the global button enforces the meal-context flow and reduces UI clutter on the Dashboard. The button is no longer needed once meal-context entry is available.

**Independent Test**: Open the Dashboard and confirm there is no "Add Food" button visible at any scroll position.

**Acceptance Scenarios**:

1. **Given** the user is on the Dashboard, **When** they view the screen, **Then** there is no "Add Food" button present
2. **Given** the user wants to add food, **When** they look at the Dashboard, **Then** the meal chips are the clear entry point for adding food

---

### User Story 3 — Denser UI Layout (Priority: P3)

All screens use tighter spacing — smaller padding, narrower margins, and compact text sizes — so more content fits on screen without scrolling.

**Why this priority**: The existing layouts have generous padding that wastes screen space, especially on smaller devices. A denser layout shows more nutrition information at a glance.

**Independent Test**: On a standard phone screen, the Dashboard should display all daily nutrition rows, the weekly toggle, and the meal chips without scrolling.

**Acceptance Scenarios**:

1. **Given** the user opens the Dashboard, **When** they view it, **Then** all primary content is visible without scrolling on a standard phone screen
2. **Given** the user opens any nutrition detail screen, **When** they view it, **Then** the spacing between rows is visibly more compact than the previous version

---

### Edge Cases

- What happens when the user presses back during the meal-context flow — they return to the Meal Detail screen, not the Dashboard
- What happens if the food add fails (network error) — the user remains on the food detail screen with an error message; the back stack is preserved
- What happens to the existing flow if a user somehow reaches food detail without a meal context — the meal selector must still be shown in that case
- What happens on very small screens with the density reductions — content must remain legible; minimum text size is 15sp

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The Dashboard MUST NOT display a global "Add Food" button
- **FR-002**: The Meal Detail screen MUST display an "Add Food" button
- **FR-003**: Tapping "Add Food" from Meal Detail MUST open the food search screen with the meal category pre-set
- **FR-004**: When a meal category is pre-set, the meal selector on the food detail screen MUST NOT be visible
- **FR-005**: After a successful food insert in the meal-context flow, the user MUST be returned to the Meal Detail screen automatically
- **FR-006**: Pressing back at any point in the meal-context flow MUST unwind correctly back to the Meal Detail screen
- **FR-007**: All screen layouts MUST use a root padding of 8dp
- **FR-008**: Nutrition row spacing MUST use 4dp margins between rows
- **FR-009**: Card inner padding MUST be 8dp
- **FR-010**: Nutrition label text size MUST be 15sp across all screens
- **FR-011**: If the user navigates to food detail without meal context (e.g., from a future global entry point), the meal selector MUST still be shown

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can add food to a specific meal in 2 fewer taps than before (eliminating the meal re-selection step)
- **SC-002**: 100% of food additions made from Meal Detail automatically return the user to Meal Detail on success — zero cases where the user is stranded on the food detail or search screen
- **SC-003**: The Dashboard displays no "Add Food" button — confirmed on every supported screen size
- **SC-004**: All layout spacing values match the specified density targets (8dp root padding, 4dp row margins, 8dp card padding, 15sp labels) on every screen

## Assumptions

- The meal chip navigation path (Dashboard → Meal Detail) is the primary way to access meal-specific food adding; a global entry point from Dashboard is intentionally removed
- The compact sizing targets (8dp, 4dp, 15sp) have already been applied to most screens; this spec closes remaining gaps in MainActivity and FoodDetailActivity
- Button heights are standardized at a compact size; exact pixel values are an implementation detail
- The food search screen (MainActivity) does not need layout density changes beyond root padding
