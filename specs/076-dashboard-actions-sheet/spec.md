# Feature Specification: Dashboard Actions Bottom Sheet

**Feature Branch**: `076-dashboard-actions-sheet`
**Created**: 2026-07-17
**Status**: Draft
**Input**: User description: "I want to move the bottom six buttons to a different type of view, but unsure of the best possible option. can you help me decide what should be done. Answer: move them into a bottom sheet, and also move the Import Food List from Google Sheets button (currently in Settings) into this new bottom sheet."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Open dashboard actions from a single entry point (Priority: P1)

A user viewing the Dashboard wants to perform a secondary action (edit entries, add to list, sync workouts, sync sheets, or import the food list) without the dashboard being cluttered by six always-visible buttons competing with the primary nutrition summary and meal chips for space.

**Why this priority**: This is the core value of the feature — reclaiming dashboard vertical space while keeping every action reachable. Without this, the rest of the feature has no purpose.

**Independent Test**: Can be fully tested by opening the Dashboard, tapping the new actions entry point, and confirming a bottom sheet appears listing all six actions. Delivers value by itself even before any individual action is wired up.

**Acceptance Scenarios**:

1. **Given** the user is on the Dashboard, **When** the dashboard first loads, **Then** the six action buttons (Edit Entries, Add to List, Push Workouts, Pull Workouts, Push to Sheets, Pull from Sheets) are no longer permanently visible on the dashboard.
2. **Given** the user is on the Dashboard, **When** the user taps the actions entry point, **Then** a bottom sheet opens listing all six actions plus "Import Food List from Google Sheets," each as a distinct tappable row/button.
3. **Given** the actions bottom sheet is open, **When** the user taps outside the sheet or swipes it down, **Then** the sheet dismisses and the user returns to the Dashboard unchanged.

---

### User Story 2 - Trigger an existing action from the bottom sheet (Priority: P1)

A user opens the actions bottom sheet and taps one of the listed actions (e.g., "Push to Sheets"), expecting the exact same behavior that tapping the button on the old dashboard used to trigger.

**Why this priority**: Moving the buttons must not change or break any existing behavior (navigation, sync calls, confirmations). This is required for the feature to be a pure relocation rather than a functional change.

**Independent Test**: Can be tested independently by tapping each of the six relocated actions from the sheet and the newly-added import action, and confirming each performs its existing behavior (screen navigation for Edit Entries/Add to List, sync operations with existing progress/error handling for the four sync buttons, and the existing import flow for Import Food List).

**Acceptance Scenarios**:

1. **Given** the actions bottom sheet is open, **When** the user taps "Edit Entries" or "Add to List", **Then** the sheet closes and the same screen/dialog that previously opened from the dashboard buttons opens.
2. **Given** the actions bottom sheet is open, **When** the user taps "Push Workouts," "Pull Workouts," "Push to Sheets," or "Pull from Sheets", **Then** the sheet closes and the corresponding sync operation runs with its existing progress indicator and error/success handling unchanged.
3. **Given** the actions bottom sheet is open, **When** the user taps "Import Food List from Google Sheets", **Then** the sheet closes and the same import flow that previously ran from the Settings screen begins.

---

### User Story 3 - Import Food List no longer duplicated in Settings (Priority: P2)

A user who previously imported their food list from the Settings screen now finds that action available from the Dashboard's actions sheet instead, with Settings no longer showing a duplicate control.

**Why this priority**: Consolidating the import action into one place avoids confusion about which entry point is current, but the app remains fully functional even if this cleanup lags slightly behind the primary relocation (P1 stories).

**Independent Test**: Can be tested independently by opening Settings and confirming the "Import Food List from Google Sheets" button is no longer present there, then confirming the same action is reachable from the Dashboard actions sheet.

**Acceptance Scenarios**:

1. **Given** the user opens Settings, **When** the Settings screen renders, **Then** the "Import Food List from Google Sheets" button is no longer shown there.
2. **Given** the Import Food List button has been removed from Settings, **When** the user needs to import their food list, **Then** the same functionality is available and fully working from the Dashboard actions bottom sheet.

### Edge Cases

- What happens if the user taps an action in the sheet, then quickly taps another before the first sheet-close animation finishes? Only one action should execute — the sheet must fully dismiss before accepting the next open/tap.
- What happens if a sync action (e.g., Push to Sheets) is already in progress when the user reopens the actions sheet? The existing in-progress/disabled-state behavior for that action must be reflected in the sheet (e.g., row shown disabled or with a progress indicator), consistent with how the standalone buttons behaved.
- How does the system handle the actions sheet being open when the user rotates the device or the dashboard data reloads (e.g., date change)? The sheet should not cause a crash or data loss; reasonable default is the sheet dismisses and the dashboard reflects the new state underneath.
- What happens if there is no network connectivity when a sync or import action is tapped from the sheet? Existing error handling/messaging for that action is preserved unchanged.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The Dashboard MUST no longer display the six action buttons (Edit Entries, Add to List, Push Workouts, Pull Workouts, Push to Sheets, Pull from Sheets) as permanently visible controls.
- **FR-002**: The Dashboard MUST provide a single, clearly labeled entry point (e.g., an icon or button) that opens a bottom sheet.
- **FR-003**: The bottom sheet MUST list all six relocated actions plus "Import Food List from Google Sheets" as individually tappable rows.
- **FR-004**: Tapping any action row in the bottom sheet MUST trigger the exact same underlying behavior the corresponding button previously triggered, with no change to navigation targets, sync logic, confirmations, or error handling.
- **FR-005**: The bottom sheet MUST close after an action is selected, returning focus to the Dashboard (or to whatever screen/dialog the action opens).
- **FR-006**: The bottom sheet MUST be dismissible without selecting an action (tap-outside and swipe-down), leaving Dashboard state unchanged.
- **FR-007**: The Settings screen MUST no longer display the "Import Food List from Google Sheets" button once it is available from the Dashboard actions sheet.
- **FR-008**: The reclaimed dashboard space MUST be usable by the rest of the Dashboard layout (e.g., allow other content to occupy the freed vertical space) rather than left as blank padding.
- **FR-009**: Any in-progress or disabled state for a sync action (e.g., a push/pull already running) MUST be visibly reflected in its bottom sheet row.

### Key Entities

- **Dashboard Action**: A user-triggerable operation surfaced in the bottom sheet (Edit Entries, Add to List, Push Workouts, Pull Workouts, Push to Sheets, Pull from Sheets, Import Food List from Google Sheets). Each has a label and an existing behavior it delegates to unchanged.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: The Dashboard's visible vertical space dedicated to secondary action buttons is reduced to a single entry point, freeing space previously occupied by six buttons.
- **SC-002**: Users can open the actions sheet and reach any of the seven listed actions (six relocated plus import) in two taps or fewer from the Dashboard.
- **SC-003**: 100% of relocated actions behave identically (same outcome, same error handling) to their pre-relocation button equivalents, verified by exercising each one.
- **SC-004**: The "Import Food List from Google Sheets" action is reachable from exactly one place in the app (the Dashboard actions sheet) with zero duplication in Settings.
