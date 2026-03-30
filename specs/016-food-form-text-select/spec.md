# Feature Specification: Food Form Text Select-All on Focus

**Feature Branch**: `016-food-form-text-select`
**Created**: 2026-03-29
**Status**: Draft
**Input**: User description: "When on the Add to food list page the user enters a text box highlight the text currently in the textbox so that if a user starts typing the highlighted text is replaced."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Text is selected on focus in all numeric fields (Priority: P1)

When the user taps any numeric input field on the Add to Food List page (e.g. Serving Size, Calories, Protein), the existing value is immediately selected in full. If the user starts typing, the selected text is replaced by their new input — no manual delete step required.

**Why this priority**: This is the core UX improvement. Without it, users must manually clear or backspace over the default value before entering a new one, creating friction on every edit.

**Independent Test**: Tap a pre-filled numeric field and verify the text is highlighted. Begin typing and verify the new characters replace the selection entirely.

**Acceptance Scenarios**:

1. **Given** the Add to Food List page is open with a field pre-populated (e.g. Serving Size = "1"), **When** the user taps that field, **Then** the entire existing value is selected (highlighted).
2. **Given** a field is focused and its text is selected, **When** the user starts typing a new value, **Then** the selected text is replaced by the new input.
3. **Given** a field is focused and its text is selected, **When** the user taps again inside the same field, **Then** the cursor is placed at the tap location (standard behavior — selection only applies on initial focus gain).
4. **Given** the user navigates between fields using the keyboard "Next" action, **When** focus moves to the next field, **Then** that field's existing text is also selected.

---

### Edge Cases

- What happens when a field is empty when tapped? Selection of an empty field is a no-op — typing works normally.
- What happens if the user long-presses inside a field? Standard Android text selection handles long-press; the auto-select behavior only applies on focus gain, not long-press.
- Should the food name field also auto-select? Assumption: yes, for consistency. See Assumptions section.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: All editable input fields on the Add to Food List page MUST select their full content when the field gains focus.
- **FR-002**: When a field's text is selected and the user begins typing, the selected text MUST be replaced by the new input.
- **FR-003**: The auto-select behavior MUST apply on every focus gain, not just the first time the field is tapped.
- **FR-004**: The auto-select behavior MUST NOT interfere with standard long-press text selection behavior.
- **FR-005**: Fields that receive focus via keyboard navigation (e.g. "Next" on the keyboard) MUST also trigger auto-select.

### Assumptions

- Auto-select applies to all input fields on the page, including the food name field, for a consistent experience.
- The behavior applies to the Add to Food List page only (not other forms in the app), per the original request scope.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can replace any pre-filled field value by tapping the field and immediately typing — zero additional taps or delete keystrokes required.
- **SC-002**: The auto-select behavior works consistently across all input fields on the Add to Food List page (100% of fields).
- **SC-003**: No regression in standard text editing behavior (long-press selection, cursor placement, copy/paste) on any field.
