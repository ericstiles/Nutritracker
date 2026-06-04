# Feature Specification: Fix Saving Servings

**Feature Branch**: `043-fix-saving-servings`
**Created**: 2026-06-03
**Status**: Draft
**Input**: User description: "When the amount for a food item is changed only the original amount is saved. The updated amount should be saved."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Save Updated Serving Amount (Priority: P1)

A user opens a food item, changes the serving amount from the default to a different value, and taps Save. The entry should be stored with the amount the user typed, not the amount that was pre-filled when the screen opened.

**Why this priority**: This is the sole bug being fixed. Users cannot reliably log accurate food entries until this works correctly.

**Independent Test**: Open any food item, change the serving amount (e.g., from 1.0 to 2.5), tap Save, then view the entry in Edit Entries — it must show 2.5, not 1.0.

**Acceptance Scenarios**:

1. **Given** a food item detail screen with a default serving of 1.0, **When** the user changes the serving field to 2.5 and taps Save, **Then** the saved entry has a serving amount of 2.5.
2. **Given** a food item detail screen with a default serving of 1.0, **When** the user does not change the serving field and taps Save, **Then** the saved entry has a serving amount of 1.0 (no regression).
3. **Given** a food item detail screen, **When** the user changes the serving amount multiple times before saving, **Then** the last value entered is the one saved.

---

### Edge Cases

- What happens when the serving field is empty at save time? (Existing validation: minimum 0.25 — should remain unchanged.)
- What happens when the serving field contains a non-numeric value? (Existing validation should remain unchanged.)

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST save the serving amount that is currently in the input field at the moment the user taps Save, not the amount that was loaded when the screen opened.
- **FR-002**: System MUST NOT regress existing behavior — saves where the user does not change the default serving amount must continue to persist the default value correctly.
- **FR-003**: System MUST continue to validate that the serving amount is at least 0.25 before saving.
- **FR-004**: During planning, investigate whether the Edit Entries flow (editing an existing entry's serving amount) contains the same defect; if so, apply the same fix there.

### Key Entities

- **Food Entry**: A logged instance of a food item for a given date, meal, and serving amount. The `servings` field must reflect the value the user confirmed at save time.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% of saves where the user edits the serving amount persist the edited value (zero cases where the original default is saved instead).
- **SC-002**: Zero regression — saves where the user does not edit the serving amount continue to persist the default value correctly.

## Clarifications

### Session 2026-06-03

- Q: Which screen(s) exhibit the bug? → A: The food item detail / insert screen where users set servings before inserting an entry.
- Q: Does the serving-amount bug affect the Edit Entries screen (modifying an existing logged entry) in addition to the new-entry insert flow? → A: Unsure — investigate during planning and fix in both flows if the same defect is present.
