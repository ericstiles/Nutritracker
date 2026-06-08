# Feature Specification: Workout Save Time

**Feature Branch**: `053-workout-save-time`
**Created**: 2026-06-07
**Status**: Draft
**Input**: User description: "update saving workouts to include the time of the save"

## User Scenarios & Testing *(mandatory)*

### User Story 1 — See the Time Each Workout Was Logged (Priority: P1)

When a user views the workout history list on the Add Workout screen, each entry shows not only the workout type and value but also the time it was saved. This lets the user distinguish two entries of the same type logged at different times within the same day (e.g., two walks logged in the morning and evening).

**Why this priority**: This is the entire feature. Without displaying the saved time, the new data is invisible to the user and adding it has no value.

**Independent Test**: Log two workouts of the same type for today; open the Add Workout screen and verify both entries show distinct times alongside their type and value.

**Acceptance Scenarios**:

1. **Given** the user saves a workout at 9:14 AM, **When** they view the history list on the Add Workout screen, **Then** the entry shows the time "9:14 AM" (or equivalent 12-hour format) alongside the workout type and value.
2. **Given** two workouts of the same type are logged at different times on the same day, **When** the user views the history list, **Then** both entries are visible with their individual times, making them distinguishable.
3. **Given** a workout was logged before this feature was released and has no stored time, **When** the user views that entry, **Then** it displays gracefully — showing the type and value without a time, or showing a placeholder like "—".

---

### Edge Cases

- What if the device clock is wrong when the workout is saved? → The time stored is whatever the device reports at save time; no server-side correction is applied.
- What if two workouts are saved within the same minute? → Both show the same time; this is acceptable.
- What if existing workout entries have no time data? → Display them without a time value rather than crashing or hiding the entry.
- What format should the time be displayed in? → 12-hour format with AM/PM, matching common Android conventions (e.g., "9:14 AM", "2:03 PM").

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: When a workout is saved, the current time MUST be recorded alongside the existing fields (date, type, value).
- **FR-002**: The workout history list on the Add Workout screen MUST display the saved time for each entry.
- **FR-003**: Time MUST be displayed in 12-hour format with AM/PM indicator (e.g., "9:14 AM").
- **FR-004**: Existing workout entries that have no stored time MUST still display in the list without error; the time field is shown as empty or omitted for those entries.
- **FR-005**: The time recorded MUST reflect the moment the user tapped the save button, not a later or earlier point.

### Key Entities

- **WorkoutEntry**: A single logged workout; gains a new optional `time` field (stored as `HH:mm`, displayed in 12-hour format). Existing entries without this field display without a time.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Every newly saved workout entry displays a time value in the history list immediately after saving — no additional action required from the user.
- **SC-002**: The displayed time matches the clock time at which the user tapped Save, within a one-minute tolerance.
- **SC-003**: Existing entries (with no time data) continue to appear in the list without errors or missing entries.

## Assumptions

- Time is stored as a plain string in `HH:mm` (24-hour) format and displayed in 12-hour format; no timezone conversion is required since all data is local to the device.
- The time is captured at the moment the user taps Save, not when the screen opened.
- The history row format changes to include the time; exact layout (inline vs. second line) is a planning detail.
- No editing of the saved time is required; editing the workout value via the edit dialog leaves the original save time unchanged.
