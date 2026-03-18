# Contract: SheetCleanupRepository

**Feature**: 005-sheet-cleanup | **Date**: 2026-03-18

## Interface

### `findCleanupCandidates(int retentionDays) → List<CleanupCandidate>`

Scans all tabs in the connected spreadsheet and returns those eligible for deletion.

**Preconditions**:
- `retentionDays >= 1`
- Spreadsheet is accessible (user is authenticated)

**Postconditions**:
- Returns only tabs matching the daily tab pattern (`month/day`)
- Excludes "Base", "List", and any non-date tabs
- Each candidate has a valid `inferredDate` older than `retentionDays` from today
- List is sorted oldest to newest

**Error behavior**:
- Network error → throws exception (caller handles)
- No matching tabs → returns empty list

---

### `deleteSheets(List<CleanupCandidate> candidates) → CleanupResult`

Deletes the specified tabs from the spreadsheet via batch API call.

**Preconditions**:
- `candidates` is non-empty
- Each candidate has a valid `sheetId`

**Postconditions**:
- `result.deletedTabs` + `result.failedTabs` = all input candidates
- `result.totalAttempted` = candidates.size()
- Successfully deleted tabs are no longer in the spreadsheet

**Error behavior**:
- Partial failure → returns result with both deleted and failed lists populated
- Complete network failure → throws exception (caller handles)
- Batch size > 100 → automatically split into multiple batch requests

---

## UI Contract: Cleanup Flow

### Settings → Cleanup Initiation

**Input**: User taps "Clean Up Old Tabs" button in Settings
**Output**: Navigate to CleanupConfirmActivity with retention period as intent extra

### CleanupConfirmActivity

**States**:
1. **Loading**: Fetching cleanup candidates (show progress indicator)
2. **Preview**: Show list of candidates with count, confirm/cancel buttons
3. **Empty**: No candidates found — show message, back button only
4. **Deleting**: Deletion in progress (show progress indicator, disable buttons)
5. **Result**: Show summary (X deleted, Y failed), done button
6. **Error**: Network/API error — show error message, retry/back buttons
