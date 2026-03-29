# Feature Specification: Food Form Text Select-All on Focus

**Feature Branch**: `016-food-form-text-select`
**Created**: 2026-03-25
**Status**: Backlog
**Input**: User description: "When on the Add to food list page the user enters a text box highlight the text currently in the textbox so that if a user starts typing the highlighted text is replaced."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Text is selected on focus in all numeric fields (Priority: P1)

When the user taps any numeric text field on the Add to Food List page (e.g. Serving Size, Calories, Protein), the existing value is immediately selected in full. If the user starts typing, the selected text is replaced by their new input without requiring a manual delete step.

**Why this priority**: This is the core UX improvement. Without it, users must manually clear or backspace over the default value before entering a new one, which creates friction on every edit.

**Independent Test**: Tap a pre-filled text field and verify the text is highlighted. Begin typing and verify the new characters replace the selection.

**Acceptance Scenarios**:

1. **Given** the Add to Food List page is open with a field pre-populated (e.g. Serving Size = "1"), **When** the user taps that field, **Then** the entire existing value is selected.
2. **Given** a field is focused and its text is selected, **When** the user starts typing a new value, **Then** the selected text is replaced by the new input.
3. **Given** a field is focused and its text is selected, **When** the user taps again inside the field, **Then** the cursor is placed at the tap location (standard Android behavior — selection is only applied on initial focus).

---

## Implementation Notes

- Apply `setSelectAllOnFocus(true)` to each `EditText` in the Add to Food List layout, or use a shared `OnFocusChangeListener` that calls `selectAll()` on focus gain.
- Applies to all numeric input fields; the food name field may be excluded if the product owner prefers.
