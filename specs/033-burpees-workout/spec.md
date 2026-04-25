# Feature Specification: Add Burpees to Workout Choices

**Feature Branch**: `033-burpees-workout`
**Created**: 2026-04-24
**Status**: Draft
**Input**: User description: "Add Burpees as an option to the workout choices with an integer as an entry"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Log a Burpees Workout (Priority: P1)

A user opens the Add Workout screen, selects "Burpees" from the workout type list, enters the number of burpees they completed as a whole number (e.g., 50), and taps Save. The workout is recorded to the Workouts sheet.

**Why this priority**: This is the entire scope of the feature — adding one new workout type with the appropriate integer input. There is no lower-priority follow-on story.

**Independent Test**: Can be fully tested by opening Add Workout, selecting Burpees, entering a count, saving, and verifying the row appears in the Workouts Google Sheet.

**Acceptance Scenarios**:

1. **Given** the user opens the Add Workout screen, **When** they view the workout type list, **Then** "Burpees" appears as a selectable option alongside existing workout types.
2. **Given** the user selects Burpees, **When** the input field appears, **Then** it accepts only whole numbers (no decimals, no text).
3. **Given** the user has selected Burpees and entered a valid count, **When** they tap Save, **Then** the workout is saved to the Workouts sheet with the date, "Burpees" as the type, and the entered count as the value.
4. **Given** the user selects Burpees but leaves the count field empty, **When** they tap Save, **Then** an error message is shown and nothing is saved.
5. **Given** the user selects a different workout type after selecting Burpees, **When** the input field updates, **Then** the input kind matches the newly selected type (existing behavior preserved).

---

### Edge Cases

- What if the user enters 0 burpees? The app should treat 0 as an invalid count and show an error — a workout of zero reps has no meaning.
- What if the user enters a very large number (e.g., 99999)? The app should accept it without restriction; no upper bound is specified.
- What happens to the existing workout types when Burpees is added? They must continue to work exactly as before — no regressions.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The workout type selection MUST include "Burpees" as an option in addition to all existing workout types.
- **FR-002**: When "Burpees" is selected, the input field MUST accept only whole numbers (integers); decimal values and non-numeric text MUST be rejected by the input type.
- **FR-003**: The user MUST be able to save a Burpees workout entry with a positive integer count.
- **FR-004**: Saving a Burpees workout MUST record the date, workout type ("Burpees"), and the count to the Workouts data store.
- **FR-005**: The input field MUST reject an empty or zero value when saving, displaying a user-friendly error message.
- **FR-006**: All existing workout types (Walking, Elliptical, Workout, Pilates) MUST continue to function exactly as before.

### Key Entities

- **WorkoutType** (existing, extended): Enumeration of available workout types; Burpees added as a new entry with an integer/count input kind.
- **WorkoutEntry** (existing): Immutable value object representing one logged workout — date, type label, and value string.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can select Burpees, enter a count, and save a workout entry in under 30 seconds.
- **SC-002**: The saved Burpees entry appears correctly in the Workouts sheet with date, "Burpees", and the entered count.
- **SC-003**: All existing workout types continue to save correctly after Burpees is added — zero regressions.
- **SC-004**: The input field for Burpees does not accept decimal values or non-numeric text.

## Assumptions

- A `COUNT` input kind (integer-only) needs to be added to `WorkoutInputKind` (currently only MILES, MINUTES, TEXT exist).
- The Workouts sheet stores the count as a plain integer string, consistent with how other workout values are stored.
- No change to the sheet column structure is required — date, type, value columns remain the same.
