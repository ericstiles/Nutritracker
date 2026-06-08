# Feature Specification: Daily Workout List

**Feature Branch**: `052-daily-workout-list`
**Created**: 2026-06-07
**Status**: Draft
**Input**: User description: "Show daily workouts"

## Clarifications

### Session 2026-06-07

- Q: Where should the daily workout list be displayed — on the dashboard or on the workout logging screen? → A: On the workout logging screen (Add Workout screen), shown when the user taps the Add Workout chip. The list shows what has already been logged for that day on the same screen as the add-new-workout form.
- Q: Should delete (P2) be implemented now or deferred to a follow-up feature? → A: Implement P2 now alongside the list view.
- Q: After saving a new workout, should the screen close or stay open? → A: Stay open — clear the form and refresh the history list in place; do not return to the dashboard.
- Q: Should users be able to edit the value of a saved workout entry? → A: Yes — each history row needs an edit button that lets the user change the recorded value.

## User Scenarios & Testing *(mandatory)*

### User Story 1 — See Today's Workouts on the Add Workout Screen (Priority: P1)

When a user taps the "Add Workout" chip on the dashboard, the workout logging screen opens. At the top of that screen, above the form to log a new workout, is a list showing all workouts already logged for the selected date. Each entry shows the workout type and its value (e.g., "Burpees: 20", "Walking: 2.5"). If no workouts have been logged yet for that day, a short "No workouts logged yet" placeholder appears in that area. The add-new-workout form is always visible below the list regardless of how many entries exist.

**Why this priority**: This is the entire feature. The user wants to see what they've already done before deciding what to add next. Without this, there is no visibility into the day's workout history from the logging screen, making it easy to log duplicates or lose track of progress.

**Independent Test**: Log one workout for a date; then tap "Add Workout" again for the same date; confirm the previously logged workout appears at the top of the screen above the add form.

**Acceptance Scenarios**:

1. **Given** the user has logged two workouts for today and taps "Add Workout", **When** the workout logging screen opens, **Then** both previously logged workouts are displayed above the add-workout form, each showing its type and value.
2. **Given** the user has logged no workouts for today and taps "Add Workout", **When** the workout logging screen opens, **Then** a "No workouts logged yet" placeholder appears above the add-workout form.
3. **Given** the user is on the workout logging screen, **When** they successfully save a new workout and the screen closes, **Then** tapping "Add Workout" again shows the newly added workout in the list alongside any previous entries.
4. **Given** the user taps "Add Workout" for a past date (via date navigation on the dashboard), **When** the workout logging screen opens, **Then** the list shows the workouts logged for that past date, not today's.

---

### User Story 2 — Delete a Workout Entry From the Logging Screen (Priority: P2)

When a user spots a duplicate or incorrect entry in the list on the workout logging screen, they can delete it directly from that screen by tapping a delete icon on that row. The entry is removed immediately and the list updates in place.

**Why this priority**: P2 because the view (P1) must exist before deletion is meaningful. Deletion on this screen is the most natural recovery action — the user already sees the mistake right before they add a new entry.

**Independent Test**: Log at least two workouts for a date; open the workout logging screen; tap the delete icon on one entry and confirm; verify that entry is gone and the other remains.

**Acceptance Scenarios**:

1. **Given** two workout entries are shown on the logging screen, **When** the user taps the delete icon on one entry and confirms, **Then** the deleted entry disappears and the other entry remains visible.
2. **Given** only one workout entry is shown, **When** the user deletes it and confirms, **Then** the list area transitions to the "No workouts logged yet" placeholder.
3. **Given** the user taps the delete icon, **When** a confirmation prompt appears and the user cancels, **Then** no entry is removed.

---

### Edge Cases

- What if a workout entry has an unrecognised type stored in the database? → Display the raw stored value as-is so no data is silently hidden.
- What if the list is very long (many workouts in a day)? → The list area scrolls so the add-workout form below it remains reachable.
- What if the user submits the add-workout form with invalid input and the save fails? → The list is unchanged; no phantom entry appears.
- Is the list live-updated if another session logs a workout while the screen is open? → No — the list refreshes after each save or edit on this screen; no background polling.
- What happens after the user saves a new workout? → The screen stays open; the add form is cleared and reset to its default state; the history list refreshes to show the new entry.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The workout logging screen MUST display a list of workouts already logged for the selected date at the top of the screen, above the add-new-workout form.
- **FR-002**: Each entry in the list MUST show the workout type name and its recorded value on a single row (e.g., "Burpees: 20").
- **FR-003**: When no workouts are logged for the selected date, the list area MUST show a "No workouts logged yet" placeholder message.
- **FR-004**: The list MUST reflect the date passed to the workout logging screen from the dashboard (which may be today or a past date selected by the user).
- **FR-005**: The add-new-workout form MUST remain fully visible and usable regardless of the number of entries in the list above it.
- **FR-006**: After a new workout is saved, the screen MUST stay open; the add form MUST be cleared and reset to its default state; the history list MUST refresh to include the newly saved entry.
- **FR-007**: (P2) The user MUST be able to delete an individual workout entry from the list on the logging screen.
- **FR-008**: (P2) A confirmation step MUST precede deletion to prevent accidental removal.
- **FR-009**: (P2) Each history row MUST have an edit button that allows the user to change the recorded value of that entry.
- **FR-010**: (P2) After editing a value and confirming, the history list MUST refresh to show the updated value.

### Key Entities

- **WorkoutEntry**: A single logged workout for a date; has a type (e.g., Burpees, Walking) and a value (e.g., "20", "2.5").

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can see all workouts logged for the selected date in one tap — tapping the "Add Workout" chip immediately shows the day's entries on the same screen as the add form.
- **SC-002**: The workout list is accurate: it shows exactly the entries stored for the selected date, no more and no fewer.
- **SC-003**: The list is fully loaded and visible by the time the workout logging screen is interactive — no separate refresh action required.
- **SC-004**: (P2) A user can remove a mislabeled or duplicate workout entry in two taps or fewer (tap delete icon → confirm).
- **SC-005**: After saving a new workout, the user remains on the logging screen and can immediately log another without navigating back and returning.
- **SC-006**: (P2) A user can correct a saved workout value in three taps or fewer (tap edit icon → change value → confirm).

## Assumptions

- The workout list appears as a section at the top of the existing workout logging screen (AddWorkout screen), above the form controls — no new screen is introduced.
- The display format for each entry is: `[Workout Type]: [Value]` (e.g., "Burpees: 20", "Walking: 2.5").
- Editing changes only the value field; the workout type is not editable after saving (the user must delete and re-add to change the type).
- The list is not paginated — if a user logs many workouts in a day, the list area scrolls while the form below remains anchored.
- The date shown in the list is always the date passed in from the dashboard; the user cannot change the date from within the workout logging screen.
