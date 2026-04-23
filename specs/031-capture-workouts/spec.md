# Feature Specification: Capture Workouts

**Feature Branch**: `031-capture-workouts`
**Created**: 2026-04-21
**Status**: Clarified
**Input**: User description: "Log simple repetitive workouts (walking, elliptical, pilates, general workout) with a per-type input field (miles, time, or free text), date selection matching the food entry pattern, storage in a dedicated Google Sheet tab, and a recommendation prompt at the entry point for choosing food vs workout entry."

## Clarifications

### Session 2026-04-21

- Q: Where in the app does the user access workout entry — new screen, dashboard prompt, or separate button? → A: New "Add Workout" button on the meal detail screen (alongside "Edit Entries" / "Add to list"), navigating to a dedicated workout entry screen. No food/workout choice prompt.
- Q: Does the app auto-create the Workouts sheet tab, or is it assumed to exist? And what is the data layout? → A: The "Workouts" tab is assumed to pre-exist. Each workout entry is a new row (date, workout type, value). Multiple workouts on the same day produce multiple rows with the same date. No column-per-day structure.

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Log a Workout for Today (Priority: P1)

A user opens the meal detail screen, taps the "Add Workout" button, selects the workout type (e.g. Walking), enters the relevant value (e.g. 2.5 miles), and saves. The entry appears in the Workouts tab of their Google Sheet for today's date.

**Why this priority**: This is the core feature — without it nothing else matters. A single workout type logged correctly proves the end-to-end flow.

**Independent Test**: Open the app, choose Workout Entry, select Walking, enter "2.5", save. Verify a row appears in the Workouts sheet with today's date, "Walking", and "2.5".

**Acceptance Scenarios**:

1. **Given** the user is on the meal detail screen, **When** they view the action buttons, **Then** an "Add Workout" button is present alongside "Edit Entries" and "Add to list".
2. **Given** the user taps "Add Workout", **When** the workout entry screen opens, **Then** at least Walking, Elliptical, Workout, and Pilates are shown as choices.
3. **Given** the user selects Walking, **When** the input field appears, **Then** the field accepts miles (numeric decimal).
4. **Given** the user selects Elliptical or Pilates, **When** the input field appears, **Then** the field accepts time in minutes (numeric).
5. **Given** the user selects Workout (general), **When** the input field appears, **Then** the field accepts free text.
6. **Given** the user fills in the value and saves, **When** the save completes, **Then** a row is written to the Workouts Google Sheet tab with: date, workout type, value.
7. **Given** the save succeeds, **When** the user checks the sheet, **Then** the row is present and the date matches the selected date.

---

### User Story 2 — Log a Workout for a Different Date (Priority: P2)

A user wants to record yesterday's workout. They navigate to a past date (the same way they navigate dates in the food entry flow) and log the workout for that date.

**Why this priority**: The food entry flow already supports date navigation — reusing that pattern for workouts is expected and important for correcting missed entries.

**Independent Test**: Navigate to a past date using the date controls, log a workout, save. Verify the row in the sheet uses the selected past date, not today.

**Acceptance Scenarios**:

1. **Given** the workout entry screen is open, **When** the user navigates to a different date, **Then** the date changes using the same navigation controls as food entry.
2. **Given** the user has selected a past date and logs a workout, **When** the save completes, **Then** the sheet row reflects the past date, not today's date.

---

### Edge Cases

- What if the user leaves the value field empty and tries to save — should it be blocked with a validation message?
- What if the network is unavailable when saving — does the app show an error and re-enable the Save button?
- What if the user logs two workouts of the same type on the same day — both are appended as separate rows (no deduplication).
- What if the user enters a non-numeric value in a numeric field (miles/time) — should it be prevented via input type or validated on submit?

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The meal detail screen MUST include an "Add Workout" button alongside the existing "Edit Entries" and "Add to list" buttons; tapping it opens a dedicated workout entry screen.
- **FR-002**: The Workout Entry screen MUST display a list of workout types: Walking, Elliptical, Workout (general), and Pilates.
- **FR-003**: Selecting Walking MUST show a numeric decimal input field labeled for miles.
- **FR-004**: Selecting Elliptical or Pilates MUST show a numeric input field labeled for time (minutes).
- **FR-005**: Selecting Workout (general) MUST show a free-text input field for notes.
- **FR-006**: The user MUST be able to select the date for the workout entry using the same date navigation pattern as food entry.
- **FR-007**: Saving a workout MUST append a new row to the pre-existing "Workouts" tab in the user's Google Sheet containing: date, workout type, and value. Multiple workouts on the same day produce multiple rows.
- **FR-008**: The input field MUST prevent saving if the value is empty — a validation message MUST be shown.
- **FR-009**: If the save fails (e.g. network error), the app MUST show an error message and re-enable the Save button so the user can retry.
- **FR-010**: The existing food entry flow MUST remain unchanged.

### Key Entities

- **Workout Entry**: A single logged workout with a date, workout type, and a value (numeric or text depending on type).
- **Workout Type**: A named category (Walking, Elliptical, Workout, Pilates) with an associated input kind (miles, minutes, or text).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can log a workout from the entry-type prompt to a saved sheet row in under 60 seconds on a first attempt.
- **SC-002**: 100% of saved workout entries appear as appended rows in the Workouts sheet with the correct date, type, and value — no missing, malformed, or overwritten rows.
- **SC-003**: All four workout types (Walking, Elliptical, Workout, Pilates) are available and each shows the correct input field on the first attempt.
- **SC-004**: Date navigation for workouts works identically to date navigation for food entry — verified side by side.
- **SC-005**: Attempting to save with an empty value field is blocked 100% of the time with a visible validation message.

## Assumptions

- The entry point for workout logging is the meal detail screen's action button row; no separate recommendation prompt exists — food and workout entry are accessed via distinct buttons.
- The "Workouts" Google Sheet tab is assumed to already exist; the app does not create it. Each workout entry is appended as a new row (date, workout type, value). Multiple workouts on the same day produce multiple rows.
- Workout history (viewing past logged workouts in the app) is out of scope for this version.
- The workout type list is hardcoded for this version; extensibility via settings is a future concern.
- Miles are entered as a decimal number (e.g. 2.5); minutes are entered as a whole or decimal number (e.g. 45 or 30.5).
