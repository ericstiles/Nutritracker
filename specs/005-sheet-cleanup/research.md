# Research: Sheet Cleanup

**Feature**: 005-sheet-cleanup | **Date**: 2026-03-18

## Research Task 1: Identifying Old Tabs (Position-Based)

### Problem

Daily tab names use `month/day` format without a year. Parsing dates and inferring years adds complexity.

### Decision: Use tab position instead of date parsing

**Rationale**: The app already maintains tabs in reverse chronological order (newest first, right after the "Base" tab). The oldest daily tabs are always at the **end** of the tab list. Instead of parsing tab names into dates, we simply:

1. Get all tabs from the spreadsheet
2. Filter to daily tabs only (regex `^\d{1,2}/\d{1,2}$` to exclude "Base", "List", etc.)
3. The daily tabs are already ordered newest → oldest by position
4. Take the last N tabs from the end — these are the oldest and the cleanup candidates

This eliminates all date parsing and year inference logic entirely.

**Alternatives considered**:
- Parse tab names, infer year from month/day: Complex, error-prone around year boundaries. Rejected.
- Store year metadata: Adds complexity, requires migration. Rejected (YAGNI).

## Research Task 2: Google Sheets API Tab Deletion

### Problem

No tab deletion method exists in the current codebase. Need to determine the correct API approach.

### Decision: Use `DeleteSheetRequest` via `batchUpdate`

**Rationale**: The Google Sheets API v4 provides `DeleteSheetRequest` which takes a `sheetId` (integer) to delete a specific tab. This is the only supported method for programmatic tab deletion.

**Implementation pattern**:
1. Get all sheets via `spreadsheets().get()` (already exists in codebase)
2. For each tab to delete, create a `DeleteSheetRequest` with the tab's `sheetId`
3. Execute as a `batchUpdate` request — this allows deleting multiple tabs in a single API call

**Rate limiting**: A single `batchUpdate` with multiple `DeleteSheetRequest` items counts as one API request. This is efficient for bulk deletion.

**Alternatives considered**:
- Delete tabs one at a time: More API calls, slower, hits rate limits faster. Rejected.
- Use Sheets API v3: Deprecated. Rejected.

## Research Task 3: Google Sheets API Batch Size Limits

### Decision: Batch all deletions in a single request (up to API limits)

**Rationale**: Google Sheets API `batchUpdate` supports multiple requests in a single call. There's no documented hard limit on the number of sub-requests, but practical testing suggests keeping batches reasonable (~100 per call).

**Approach**: For typical cleanup (30-90 tabs), send all deletions in one batch. If the number exceeds 100, split into batches of 100.

## Research Task 4: Retention Period Storage

### Decision: Add to existing SharedPreferences store `"nutritrack_settings"`

**Rationale**: The `SettingsActivity` already uses `"nutritrack_settings"` for the spreadsheet ID. Adding a `"retention_days"` key to the same store keeps settings co-located and follows the existing pattern.

**Default value**: 90 (returned when key is absent, providing backward compatibility).

**Alternatives considered**:
- Separate SharedPreferences store: Unnecessary fragmentation. Rejected.
- Store in the Google Sheet itself: Adds API dependency for a local preference. Rejected.

## Research Task 5: Tab Name Pattern Matching

### Decision: Use regex pattern `^\d{1,2}/\d{1,2}$` to identify daily tabs

**Rationale**: Daily tabs follow the `month/day` format (e.g., "3/18", "12/1"). This regex matches 1-2 digits, a slash, and 1-2 digits. It correctly excludes:
- "Base" (template tab)
- "List" (food list tab)
- Any other non-date named tabs

**Additional validation**: After regex match, validate that month is 1-12 and day is 1-31 to avoid false positives.

## Summary of Decisions

| Topic | Decision | Risk |
|-------|----------|------|
| Old tab identification | Position-based — oldest tabs are at end of list | Assumes tab order is maintained (it is by existing code) |
| Tab deletion API | `DeleteSheetRequest` via `batchUpdate` | None — standard API |
| Batch size | All in one batch (split at 100 if needed) | Low risk |
| Retention storage | SharedPreferences `"nutritrack_settings"` | None — existing pattern |
| Tab identification | Regex `^\d{1,2}/\d{1,2}$` + validation | Low — covers known formats |
