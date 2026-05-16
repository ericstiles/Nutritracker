# Feature Specification: Add Quick Workout Choices

**Feature Branch**: `034-quick-workout-choices`
**Created**: 2026-05-14
**Status**: Draft
**Input**: User description: "add new workout choices: Quick 10 rep pushup, Quick 10 rep light squat"

## Clarifications

### Session 2026-05-14

- Q: Should the count (10) be shown as a read-only visible field, or hidden entirely since it's in the type name? → A: Count field kept as a user-entered integer; "10" removed from the type name/label.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Log a Quick Rep Pushup Workout (Priority: P1)

A user opens the Add Workout screen, selects "Quick Rep Pushup" from the workout type list, enters the number of reps completed as a whole number, and taps Save. The workout is recorded to the Workouts sheet.

**Why this priority**: Adds one of the two new workout types. The "quick" framing signals a lightweight, fast-to-log workout distinct from timed exercises.

**Independent Test**: Can be fully tested by opening Add Workout, selecting "Quick Rep Pushup", entering a rep count, saving, and verifying the correct entry appears in the Workouts sheet.

**Acceptance Scenarios**:

1. **Given** the user opens the Add Workout screen, **When** they view the workout type list, **Then** "Quick Rep Pushup" appears as a selectable option alongside existing workout types.
2. **Given** the user selects "Quick Rep Pushup", **When** the input field appears, **Then** it accepts only whole numbers (no decimals, no text).
3. **Given** the user has selected "Quick Rep Pushup" and entered a valid count, **When** they tap Save, **Then** the workout is saved to the Workouts sheet with the date, "Quick Rep Pushup" as the type, and the entered count as the value.
4. **Given** the user selects "Quick Rep Pushup" but leaves the count field empty, **When** they tap Save, **Then** an error message is shown and nothing is saved.
5. **Given** the user selects a different workout type after selecting "Quick Rep Pushup", **When** the input area updates, **Then** the input kind matches the newly selected type (existing behavior preserved).

---

### User Story 2 - Log a Quick Rep Light Squat Workout (Priority: P1)

A user opens the Add Workout screen, selects "Quick Rep Light Squat" from the workout type list, enters the number of reps completed as a whole number, and taps Save. The workout is recorded to the Workouts sheet.

**Why this priority**: Mirrors User Story 1. Both new workout types are equally important and follow the same pattern.

**Independent Test**: Can be fully tested by opening Add Workout, selecting "Quick Rep Light Squat", entering a rep count, saving, and verifying the correct entry appears in the Workouts sheet.

**Acceptance Scenarios**:

1. **Given** the user opens the Add Workout screen, **When** they view the workout type list, **Then** "Quick Rep Light Squat" appears as a selectable option alongside existing workout types.
2. **Given** the user selects "Quick Rep Light Squat", **When** the input field appears, **Then** it accepts only whole numbers (no decimals, no text).
3. **Given** the user has selected "Quick Rep Light Squat" and entered a valid count, **When** they tap Save, **Then** the workout is saved to the Workouts sheet with the date, "Quick Rep Light Squat" as the type, and the entered count as the value.
4. **Given** the user selects "Quick Rep Light Squat" but leaves the count field empty, **When** they tap Save, **Then** an error message is shown and nothing is saved.

---

### Edge Cases

- What happens to existing workout types when the two new types are added? They must continue to work exactly as before — no regressions.
- What if the user taps Save without selecting any workout type? Existing validation behavior applies; no change introduced by this feature.
- What if the Workouts sheet is unavailable when saving? Existing error handling applies; no special behavior is needed for these new types.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The workout type selection MUST include "Quick Rep Pushup" as a new option in addition to all existing workout types.
- **FR-002**: The workout type selection MUST include "Quick Rep Light Squat" as a new option in addition to all existing workout types.
- **FR-003**: When either new workout type is selected, the input field MUST accept only whole numbers (integers); decimal values and non-numeric text MUST be rejected.
- **FR-004**: The user MUST be able to save either new workout type with a positive integer rep count.
- **FR-005**: Saving a "Quick Rep Pushup" entry MUST record the date, workout type label, and the entered count to the Workouts data store.
- **FR-006**: Saving a "Quick Rep Light Squat" entry MUST record the date, workout type label, and the entered count to the Workouts data store.
- **FR-007**: The input field MUST reject an empty or zero value when saving, displaying a user-friendly error message.
- **FR-008**: All existing workout types (Walking, Elliptical, Workout, Pilates, Burpees) MUST continue to function exactly as before.

### Key Entities

- **WorkoutType** (existing, extended): Enumeration of available workout types; "Quick Rep Pushup" and "Quick Rep Light Squat" added as new entries with an integer/count input kind (same as Burpees).
- **WorkoutEntry** (existing): Immutable value object representing one logged workout — date, type label, and value string.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can select either new workout type, enter a rep count, and save an entry in under 30 seconds.
- **SC-002**: Saved entries appear correctly in the Workouts sheet with the date, the exact type label ("Quick Rep Pushup" or "Quick Rep Light Squat"), and the entered count.
- **SC-003**: All existing workout types continue to save correctly after the two new types are added — zero regressions.
- **SC-004**: The input field for both new types does not accept decimal values or non-numeric text.

## Assumptions

- The workout type labels saved to the sheet are exactly: "Quick Rep Pushup" and "Quick Rep Light Squat".
- These new types follow the same integer/count input pattern established by Burpees (feature 033) — user enters a rep count as a positive whole number.
