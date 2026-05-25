# Feature Specification: Android Auto Backup

**Feature Branch**: `036-android-auto-backup`
**Created**: 2026-05-24
**Status**: Draft
**Input**: Enable Android Auto Backup for the local SQLite database so that app data (food entries, workout entries, food list) is automatically backed up to Google Drive and restored on reinstall.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Data Survives Reinstall (Priority: P1)

A user uninstalls and reinstalls the app (e.g., to free space, upgrade phone, or recover from a crash) and finds all their food entries, workout entries, and food list exactly as they left them — without any manual export or import step.

**Why this priority**: This is the core value of the feature. Without it, a reinstall means starting from scratch, which destroys months of logged data.

**Independent Test**: Uninstall the app, reinstall it on the same device with a Google account signed in, and verify that previously logged food and workout entries appear correctly in the Dashboard.

**Acceptance Scenarios**:

1. **Given** the app has food entries and workout entries logged across multiple dates, **When** the user uninstalls and reinstalls the app on the same device (with a Google account signed in), **Then** all entries are restored and appear correctly in the Dashboard and meal detail views.
2. **Given** the app has a food list populated (either manually or via Sheets import), **When** the user reinstalls, **Then** the food list is restored and available in food search.
3. **Given** the user installs the app for the first time with no prior backup, **When** the app starts, **Then** it starts with an empty database and no errors.

---

### User Story 2 - Sensitive Data Excluded from Backup (Priority: P2)

The backup does not include any sensitive credentials — specifically the Google Sheets spreadsheet ID stored in the app's settings and any authentication tokens. The user re-enters these after reinstall.

**Why this priority**: Credentials backed up to Google Drive could be restored to a different device or account, creating unintended data access. Excluding them is a security requirement.

**Independent Test**: After reinstall and restore, navigate to Settings and verify the spreadsheet ID field is blank.

**Acceptance Scenarios**:

1. **Given** the user had a spreadsheet ID configured in Settings, **When** they reinstall and the backup is restored, **Then** the spreadsheet ID field in Settings is blank and must be re-entered.
2. **Given** the backup is restored, **When** the user navigates the app, **Then** no import or sync actions attempt to use stale credentials.

---

### Edge Cases

- What happens if the Google account has no Drive storage remaining? — Backup silently fails; app continues working with local data only, no error is shown.
- What if the backup is from a different database schema version? — The app's existing schema migration path handles version differences on first open.
- What if the user has no Google account on the device? — Auto Backup is skipped; local data works normally, no error shown.
- What if restore occurs on a different device than the original? — Restore proceeds normally; this is a supported Android Auto Backup scenario.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST automatically back up the local database to the user's Google account without any manual action from the user.
- **FR-002**: The backup MUST include all user data: food entries, workout entries, and the food list.
- **FR-003**: The backup MUST exclude the Google Sheets spreadsheet ID and any authentication credentials stored in the app's settings.
- **FR-004**: When the app is reinstalled on a device with a Google account that has a prior backup, the database MUST be automatically restored before the app first runs.
- **FR-005**: The backup and restore process MUST be transparent — the user takes no explicit action and sees no backup-related UI.
- **FR-006**: The feature MUST NOT require changes to the database schema or data access layer.
- **FR-007**: The app MUST function normally on devices with no Google account (backup simply does not occur).

### Key Entities

- **Database backup**: All user-generated data including food entries by date, workout entries by date, and the food list.
- **Excluded data**: App settings including the spreadsheet ID and any stored authentication tokens.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: After uninstalling and reinstalling on the same device with a Google account, 100% of previously logged food entries and workout entries are present and correctly displayed.
- **SC-002**: After reinstall, the food list contains the same items as before uninstall.
- **SC-003**: After reinstall, the Settings screen contains no pre-filled spreadsheet ID.
- **SC-004**: The app starts and functions normally on devices with no Google account configured, with no error dialogs or crashes related to backup.
- **SC-005**: No manual user action is required to initiate or complete a backup or restore.

## Assumptions

- The device has a Google account signed in — the primary use case for Auto Backup.
- Backup frequency follows the platform's default schedule (typically once per day when the device is charging and on Wi-Fi); no custom schedule is needed.
- The existing schema migration implementation is sufficient to handle version differences between backup and current app.
- The spreadsheet ID is the only settings value that needs to be excluded; all other settings (e.g., display preferences) can be restored.
