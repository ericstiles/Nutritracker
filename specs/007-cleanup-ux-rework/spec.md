# Feature Specification: Cleanup UX Rework

**Feature Branch**: `007-cleanup-ux-rework`
**Created**: 2026-03-18
**Status**: Draft
**Input**: User description: "Rework the sheet cleanup UX on the Settings page: (1) Replace the retention-days input with a tab-count input — the user enters how many tabs (from the end of the sheet list) they want to delete, and pressing 'Clean Up Old Tabs' shows the same preview list of those tabs before confirming deletion. (2) Move the Save button to the bottom of the Settings screen, below the 'Clean Up Old Tabs' button, so it saves all settings fields including any future ones."

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Delete a Specific Number of Oldest Tabs (Priority: P1)

A user wants to remove the oldest N tabs from their spreadsheet. Instead of reasoning about how many days of data they want to keep, they simply specify the count of tabs they want deleted. The app shows them exactly which tabs will be removed before they confirm.

**Why this priority**: This is the core UX problem. The previous mental model (days of retention) was confusing — users think in terms of "I want to delete 10 old tabs", not "I want to keep 90 days". Fixing this directly removes the friction.

**Independent Test**: Enter "4" in the tab-count field, press "Clean Up Old Tabs", confirm the preview shows exactly the 4 oldest tabs, confirm deletion removes exactly those 4 tabs.

**Acceptance Scenarios**:

1. **Given** Settings is open, **When** the user enters 4 in the delete-count field and taps "Clean Up Old Tabs", **Then** the confirmation screen shows a list of the 4 oldest tabs (the last 4 in the sheet list).
2. **Given** the confirmation screen is showing 4 tabs to delete, **When** the user taps "Delete", **Then** exactly those 4 tabs are deleted from the spreadsheet.
3. **Given** the user enters a count larger than the total number of available tabs, **When** they tap "Clean Up Old Tabs", **Then** an error message is shown and no preview screen is presented.
4. **Given** the user enters 0 or a negative number, **When** they tap "Clean Up Old Tabs", **Then** an error message is shown and no preview screen is presented.
5. **Given** the confirmation screen is showing tabs to delete, **When** the user taps "Cancel", **Then** no tabs are deleted and the user is returned to Settings.

---

### User Story 2 — Save Button at the Bottom of Settings (Priority: P2)

A user wants a consistent, predictable location for the Save button. Moving it to the bottom of the screen makes it a clear "commit all changes" action that covers all settings fields together.

**Why this priority**: Important for usability — the Save button currently appears mid-screen above the cleanup section, which is confusing when new settings fields are added below it.

**Independent Test**: Open Settings — the Save button is the last interactive element, below the "Clean Up Old Tabs" button. Change the spreadsheet ID and protein goal, tap Save, reopen the app — both values persisted.

**Acceptance Scenarios**:

1. **Given** the Settings screen is open, **When** the user views the screen, **Then** the Save button is positioned below the "Clean Up Old Tabs" button as the last interactive element.
2. **Given** the user has changed multiple settings fields, **When** they tap Save at the bottom, **Then** all changed fields are saved in a single action.
3. **Given** any settings field contains an invalid value, **When** the user taps Save, **Then** an error is shown for the invalid field and nothing is saved.

---

### Edge Cases

- What happens when the spreadsheet has no date tabs? "Clean Up Old Tabs" shows a message that there are no tabs to delete.
- What happens if the user enters a non-numeric value in the tab-count field? The app rejects it with an error message before showing any preview.
- What happens when the tab-count equals the total number of available tabs? The preview shows all of them; the user can confirm or cancel.
- What happens if the tab-count field is left empty when tapping "Clean Up Old Tabs"? The app rejects with a validation error.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The Settings screen MUST remove the retention-days input field entirely and add a new, distinctly labeled "Number of tabs to delete" input field in its place.
- **FR-002**: The tab-count input MUST accept only positive integers (minimum 1).
- **FR-003**: When the user taps "Clean Up Old Tabs", the app MUST display a preview list of the oldest N tabs (last N in the sheet list), where N is the entered count — before any deletion occurs.
- **FR-004**: The preview and deletion behavior MUST remain identical to the existing confirmation flow — same list display, same confirm/cancel actions, same deletion mechanism.
- **FR-005**: If the entered count exceeds the number of available date tabs, the app MUST show an error message and NOT proceed to the preview screen.
- **FR-006**: If the entered count is less than 1, is zero, is negative, or is non-numeric, the app MUST show a validation error and NOT proceed to the preview screen.
- **FR-007**: The Save button MUST be positioned at the bottom of the Settings screen, below the "Clean Up Old Tabs" button.
- **FR-008**: The Save button MUST save all settings fields (spreadsheet ID, protein goal, fiber goal) in a single action.
- **FR-009**: If any settings field contains an invalid value when Save is tapped, the app MUST show an error for that field and block saving until all fields are valid.

### Key Entities

- **Tab Delete Count**: A one-time input specifying how many of the oldest tabs to remove in a single cleanup operation (positive integer, minimum 1, maximum = number of available tabs).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can select exactly N tabs for deletion without calculating dates — verifiable by entering a count, viewing the preview, and confirming the list length and tab identities match.
- **SC-002**: The Save button saves all settings fields from a single tap at the bottom of the screen — verifiable by changing multiple fields, tapping Save, closing and reopening the app, and confirming all values persisted.
- **SC-003**: All invalid tab-count inputs (0, negative, non-numeric, exceeding available tabs) produce a clear error and show no preview screen — all four cases testable individually.

## Clarifications

### Session 2026-03-18

- Q: Should the retention-days field be completely removed, or just relabeled? → A: Remove entirely; add a new "Number of tabs to delete" input field (Option A).

## Assumptions

- "Oldest tabs" are the last entries in the sheet list (same ordering as the existing cleanup implementation — newest tabs appear first, oldest last).
- The tab-count value does not persist between sessions — it is a one-time input each time the user initiates a cleanup.
- The "Clean Up Old Tabs" button does NOT require the Save button to be tapped first — it is a separate action that reads the tab-count field directly.
- The existing preview list display, confirmation, and deletion behavior is unchanged — only the input mechanism and how candidates are selected changes.
- No upper limit is enforced beyond the number of available date tabs in the spreadsheet.
