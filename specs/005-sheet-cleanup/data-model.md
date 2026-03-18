# Data Model: Sheet Cleanup

**Feature**: 005-sheet-cleanup | **Date**: 2026-03-18

## Entities

### CleanupCandidate

Represents a daily tab identified for potential deletion.

| Field | Type | Description |
|-------|------|-------------|
| tabName | String | The tab title (e.g., "3/18") |
| sheetId | int | Google Sheets internal ID for the tab |
| position | int | The tab's index position in the spreadsheet (higher = older) |

**Validation**: Tab name must match `^\d{1,2}/\d{1,2}$` and represent a valid month/day.
**Ordering**: Tabs are assumed to be in reverse chronological order (newest first). Candidates are selected from the end of the daily tab list.

### CleanupResult

Represents the outcome of executing a cleanup operation.

| Field | Type | Description |
|-------|------|-------------|
| deletedTabs | List\<String\> | Tab names that were successfully deleted |
| failedTabs | List\<String\> | Tab names that failed to delete |
| totalAttempted | int | Total number of tabs attempted |

**State transitions**: N/A — this is a result object, not stateful.

### RetentionSettings (extension of existing settings)

| Field | Type | Description |
|-------|------|-------------|
| retentionDays | int | Number of days to retain daily tabs. Default: 90. Minimum: 1 |

**Storage**: SharedPreferences key `"retention_days"` in existing `"nutritrack_settings"` store.

## Relationships

- `SheetCleanupService` produces a list of `CleanupCandidate` by scanning all tabs, filtering to daily tabs, and taking the oldest N from the end of the list.
- `SheetCleanupService` produces a `CleanupResult` after executing deletion.
- `RetentionSettings` is read by `SheetCleanupService` to determine how many tabs to keep.
- `CleanupCandidate.sheetId` is used by the repository layer to issue `DeleteSheetRequest` calls.

## Entity Diagram

```
RetentionSettings (SharedPreferences)
        │
        ▼
SheetCleanupService ──reads──▶ Google Sheets (list all tabs)
        │                              │
        ▼                              ▼
List<CleanupCandidate>          Tab names + sheetIds
        │
        ▼ (after user confirms)
CleanupResult
```
