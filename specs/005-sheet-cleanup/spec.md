# Feature Specification: Sheet Cleanup

**Feature Branch**: `005-sheet-cleanup`
**Created**: 2026-03-18
**Status**: Draft
**Input**: User description: "Automated housekeeping to delete daily tabs older than a configurable retention period (default 90 days). Helps keep the spreadsheet manageable as tabs accumulate over time. Includes a confirmation step before deletion."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Delete Old Daily Tabs with Confirmation (Priority: P1)

As a user, I want to clean up old daily tabs from my spreadsheet so the sheet stays manageable and doesn't accumulate hundreds of unused tabs over time.

I initiate the cleanup from the app. The system identifies all daily tabs older than my retention period (default 90 days). Before deleting anything, I see a confirmation screen listing the tabs that will be removed and the count. I confirm to proceed, or cancel to abort. After confirmation, the tabs are deleted and I see a summary of what was removed.

**Why this priority**: This is the core feature — identifying and deleting old tabs with a safety confirmation step. Without this, the spreadsheet grows indefinitely.

**Independent Test**: Can be fully tested by creating a spreadsheet with daily tabs spanning more than 90 days, running cleanup, confirming deletion, and verifying the old tabs are removed while recent ones remain.

**Acceptance Scenarios**:

1. **Given** my spreadsheet has daily tabs from the past 120 days, **When** I initiate cleanup with a 90-day retention period, **Then** I see a confirmation listing approximately 30 tabs to be deleted.
2. **Given** I see the confirmation list, **When** I confirm deletion, **Then** all listed tabs are removed from the spreadsheet and I see a success summary with the count of deleted tabs.
3. **Given** I see the confirmation list, **When** I cancel, **Then** no tabs are deleted and I return to the previous screen.
4. **Given** my spreadsheet has no tabs older than the retention period, **When** I initiate cleanup, **Then** I see a message indicating there are no tabs to clean up.

---

### User Story 2 - Configure Retention Period (Priority: P2)

As a user, I want to change the retention period from the default 90 days to a value that suits my needs, so I can keep more or fewer days of history.

In the app settings, I can set the retention period (in days). This value persists across app sessions. The cleanup feature uses this configured value when identifying tabs to delete.

**Why this priority**: Configurability is important for flexibility but the feature works well with the 90-day default alone. This enhances the core cleanup capability.

**Independent Test**: Can be tested by changing the retention period to 30 days, running cleanup, and verifying only tabs older than 30 days are flagged for deletion.

**Acceptance Scenarios**:

1. **Given** I open settings, **When** I change the retention period to 30 days, **Then** the new value is saved and persists after closing and reopening the app.
2. **Given** I set the retention period to 30 days and have tabs from the past 60 days, **When** I initiate cleanup, **Then** the confirmation list shows tabs between 31 and 60 days old.
3. **Given** I set the retention period to 365 days, **When** I initiate cleanup on a spreadsheet with 200 days of tabs, **Then** no tabs are flagged for deletion.

---

### User Story 3 - Preview Before Deletion (Priority: P3)

As a user, I want to see which specific tabs will be deleted before confirming, so I can review the list and feel confident nothing important is being removed.

The confirmation screen shows each tab name (date) that will be deleted, sorted from oldest to newest, along with the total count. This gives me full visibility into what the cleanup will do.

**Why this priority**: The confirmation step is required by the feature description, but the detail of showing individual tab names (vs. just a count) adds extra safety and confidence.

**Independent Test**: Can be tested by verifying the confirmation screen displays the correct tab names matching the daily tabs older than the retention period.

**Acceptance Scenarios**:

1. **Given** tabs exist for January 1 through January 15 (all older than retention period), **When** I initiate cleanup, **Then** the confirmation screen lists each tab name (e.g., "1/1", "1/2", ... "1/15") sorted oldest to newest.
2. **Given** the confirmation screen is displayed, **When** I review the list, **Then** no tabs within the retention period appear in the list.

---

### Edge Cases

- What happens if some tabs fail to delete (e.g., network error mid-deletion)? The system reports which tabs were successfully deleted and which failed, allowing the user to retry.
- What happens if the "Base" template tab or other non-daily tabs exist? The cleanup only targets tabs that match the daily tab naming pattern (e.g., "3/18") and never deletes the Base template or other system tabs.
- What happens if the user sets the retention period to 0 days? The minimum allowed retention period is 1 day to prevent accidental deletion of today's tab.
- What happens if the spreadsheet has no daily tabs at all? The system shows a message that there are no tabs to clean up.
- What happens if cleanup is initiated while another user is editing the spreadsheet? The deletion proceeds tab by tab; any tab currently being viewed by another user may fail to delete and will be reported in the results.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST identify daily tabs older than the configured retention period based on the tab name (date).
- **FR-002**: System MUST display a confirmation screen listing all tabs to be deleted before any deletion occurs.
- **FR-003**: The confirmation screen MUST show the tab names and total count of tabs to be deleted.
- **FR-004**: System MUST only delete tabs after the user explicitly confirms.
- **FR-005**: System MUST allow the user to cancel cleanup without deleting any tabs.
- **FR-006**: System MUST display a summary after deletion showing how many tabs were removed.
- **FR-007**: The default retention period MUST be 90 days.
- **FR-008**: Users MUST be able to configure the retention period in app settings.
- **FR-009**: The configured retention period MUST persist across app sessions.
- **FR-010**: The minimum allowed retention period MUST be 1 day.
- **FR-011**: System MUST NOT delete the Base template tab or any non-daily tabs during cleanup.
- **FR-012**: System MUST report partial failures if some tabs fail to delete, indicating which succeeded and which failed.

### Key Entities

- **Retention Period**: A user-configurable setting (in days) that determines which daily tabs are eligible for deletion. Default: 90 days. Minimum: 1 day.
- **Cleanup Candidate**: A daily tab whose date is older than the retention period relative to today. Identified by the tab's date-based name.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can complete the full cleanup flow (initiate, review, confirm, see results) in under 2 minutes.
- **SC-002**: 100% of tabs older than the retention period are correctly identified for deletion.
- **SC-003**: Zero non-daily tabs (Base template, etc.) are ever deleted by the cleanup process.
- **SC-004**: Users always see a confirmation before any tab is deleted — no accidental deletions.
- **SC-005**: Partial failures are reported to the user with specific tab names that failed.

## Assumptions

- The cleanup is user-initiated (manual), not automatically scheduled. The user triggers it from a menu or settings option.
- Daily tabs follow the existing `{month}/{day}` naming convention and can be reliably identified by this pattern.
- The retention period is calculated relative to today's date (device local time).
- The cleanup only targets the user's currently connected spreadsheet.
- The retention period setting is stored locally on the device.
