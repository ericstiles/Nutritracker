# Quickstart: Sheet Cleanup

**Feature**: 005-sheet-cleanup | **Date**: 2026-03-18

## Prerequisites

- Android Studio with Java 11 build tooling
- Google Sheets API v4 credentials configured
- Existing NutriTrack app running with a connected spreadsheet
- Spreadsheet with daily tabs spanning more than the retention period (for testing)

## Key Files to Create

1. **CleanupCandidate** (`app/src/main/java/com/nutritrack/app/model/CleanupCandidate.java`)
   - Simple data class: tabName, sheetId, position

2. **CleanupResult** (`app/src/main/java/com/nutritrack/app/model/CleanupResult.java`)
   - Simple data class: deletedTabs, failedTabs, totalAttempted

3. **SheetCleanupRepository** (`app/src/main/java/com/nutritrack/app/repository/SheetCleanupRepository.java`)
   - Interface: `List<CleanupCandidate> findCleanupCandidates(int retentionDays)`
   - Interface: `CleanupResult deleteSheets(List<CleanupCandidate> candidates)`

4. **SheetsEntryRepository** — extend with cleanup implementation
   - Implement `SheetCleanupRepository` interface
   - List all tabs, filter to daily tabs (regex `^\d{1,2}/\d{1,2}$`), take oldest from end
   - Add `DeleteSheetRequest` via `batchUpdate` for tab deletion

5. **SheetCleanupService** (`app/src/main/java/com/nutritrack/app/service/SheetCleanupService.java`)
   - Orchestrates: get candidates → present to UI → execute deletion
   - Depends on `SheetCleanupRepository` (injected)

6. **CleanupConfirmActivity** (`app/src/main/java/com/nutritrack/app/ui/CleanupConfirmActivity.java`)
   - Shows list of tabs to delete, confirm/cancel buttons, result summary

7. **SettingsActivity** — extend with retention period field and cleanup button

## Build & Test

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Run specific test class
./gradlew testDebugUnitTest --tests "com.nutritrack.app.service.SheetCleanupServiceTest"

# Build and deploy
./gradlew installDebug
```

## Suggested Implementation Order

1. `CleanupCandidate` + `CleanupResult` models
2. `SheetCleanupRepository` interface
3. Repository implementation (tab listing by position + deletion via batchUpdate)
4. `SheetCleanupService` + tests
5. Settings UI (retention period)
6. `CleanupConfirmActivity` (confirmation + results)
7. Integration: wire settings → service → confirmation flow
