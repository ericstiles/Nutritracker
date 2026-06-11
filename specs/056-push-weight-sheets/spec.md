# Feature Specification: Push Daily Weight to Google Sheets

**Feature Branch**: `056-push-weight-sheets`
**Created**: 2026-06-11
**Status**: Draft
**Input**: User description: "Push daily weight to Google Sheets wt tab when weight is saved"

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Auto-Sync Weight to Sheets on Save (Priority: P1)

When a user saves their daily weight in the app, the weight is automatically written to the "wt" tab in their connected Google Sheets spreadsheet. The row for today's date is found (or created) and the weight value is recorded. If a weight entry for today already exists in the sheet, it is overwritten and the user sees a brief confirmation message noting the update.

**Why this priority**: This is the entire scope of the feature. Manual tracking across two systems is the pain point; automatic sync on save eliminates it.

**Independent Test**: Log a weight in the app. Open Google Sheets "wt" tab — verify today's date row contains the correct weight. Log a different weight for the same day — verify the row is overwritten and a confirmation message appeared in the app.

**Acceptance Scenarios**:

1. **Given** the user has not yet logged a weight today in Sheets, **When** they save a weight in the app, **Then** a new row is written to the "wt" tab with today's date and the weight value, and a brief confirmation appears.
2. **Given** the user already has a weight entry for today in the "wt" tab, **When** they save a new weight in the app, **Then** the existing row is overwritten with the new value, and the confirmation message indicates the previous entry was updated.
3. **Given** the Sheets sync fails (network error, not signed in), **When** the user saves a weight, **Then** the weight is still saved locally and a failure message is shown — the local save is never blocked by the sync.

---

### Edge Cases

- What happens if the user is not signed in to Google when they save a weight? → Save locally, show a non-blocking informational toast.
- What if the "wt" tab does not exist in the spreadsheet? → Show an error message; do not auto-create the tab.
- What if the weight value is empty or zero? → Do not push to Sheets; only push valid weight entries.
- What if multiple rows for today already exist in the "wt" tab? → Update the first matching row.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: When a weight entry is saved in the app, the system MUST automatically attempt to write that weight to the "wt" tab in the connected Google Sheets spreadsheet.
- **FR-002**: The system MUST locate the row in the "wt" tab whose date column matches today's date and write the weight value to the weight column of that row.
- **FR-003**: If no row exists for today's date, the system MUST append a new row with today's date in column E and the weight value in column H.
- **FR-004**: If a row for today's date already exists, the system MUST overwrite the weight value in that row.
- **FR-005**: When a weight is overwritten, the app MUST display a brief message indicating the previous entry was updated (distinct from the standard new-entry confirmation).
- **FR-006**: The Sheets sync MUST NOT block or delay the local weight save — if sync fails, the local save must still complete successfully.
- **FR-007**: On sync failure, the app MUST display a non-blocking error message describing the failure.
- **FR-008**: If the user is not signed in to Google at the time of save, the sync MUST be skipped with a brief informational message.

### Key Entities

- **Weight Entry**: A single daily weight measurement with a date and a numeric value in lbs.
- **"wt" Sheet Tab**: A pre-existing tab in the user's Google Sheets spreadsheet with a date column and a weight column.
- **Date Column**: Column E in the "wt" tab — contains the date string used to identify today's row.
- **Weight Column**: Column F in the "wt" tab — contains the numeric weight value in lbs.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: After saving a weight in the app, the correct value appears in the "wt" tab of Google Sheets within 5 seconds under normal network conditions.
- **SC-002**: When overwriting an existing weight entry, the app displays a distinct confirmation message 100% of the time.
- **SC-003**: A failed Sheets sync never prevents a local weight save — local save success rate remains 100% regardless of network or auth state.
- **SC-004**: The weight value written to Sheets matches the value saved locally exactly.

## Assumptions

- The "wt" tab already exists in the user's spreadsheet and will not be auto-created.
- Dates in the "wt" tab are stored as plain text strings in `yyyy-MM-dd` format.
- Only the weight for the current date (today) is written — no back-filling of past dates.
- The user is already authenticated with Google and has a spreadsheet ID saved in Settings.
- Only one weight entry per day is supported — if multiple rows match today, the first is updated.

## Out of Scope

- Pulling weight data from Sheets back into the app.
- Syncing historical/past weight entries in bulk.
- Auto-creating the "wt" tab if it doesn't exist.
- Displaying weight history from Sheets within the app.
