# Quickstart: Weekly Nutrition Totals

**Feature**: 002-weekly-nutrition-totals | **Date**: 2026-03-18

## Prerequisites

- Android Studio with Java 11 build tooling
- Google Sheets API v4 credentials configured
- Existing NutriTrack app running with a connected spreadsheet
- Spreadsheet with daily tabs for at least 7 days (for testing)

## Key Files to Create/Modify

1. **WeeklySummary** (`app/src/main/java/com/nutritrack/app/model/WeeklySummary.java`)
   - Data class with totals, averages, daysWithData
   - `zero()` factory method

2. **EntryRepository** — add `getWeeklyTotals(String endDate)` to interface

3. **SheetsEntryRepository** — implement weekly totals
   - List tabs, find which of the 7 target dates exist
   - `batchGet` row 3 from all existing tabs in one API call
   - Parse into list of `DailyTotals`

4. **WeeklyTotalsService** (`app/src/main/java/com/nutritrack/app/service/WeeklyTotalsService.java`)
   - Takes list of `DailyTotals`, produces `WeeklySummary`
   - Handles zero-data edge cases

5. **DashboardActivity** — add toggle and weekly display
   - `MaterialButtonToggleGroup` with Daily/Weekly buttons
   - Switch display between `DailyTotals` and `WeeklySummary`

6. **activity_dashboard.xml** — add toggle group above totals section

## Build & Test

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Run specific test class
./gradlew testDebugUnitTest --tests "com.nutritrack.app.service.WeeklyTotalsServiceTest"

# Build and deploy
./gradlew installDebug
```

## Suggested Implementation Order

1. `WeeklySummary` model + `zero()` factory
2. `WeeklyTotalsService` + tests (pure aggregation logic)
3. `EntryRepository` interface update + `SheetsEntryRepository` batchGet implementation
4. Dashboard UI toggle (`MaterialButtonToggleGroup`)
5. Wire toggle to load daily vs. weekly data
6. Integration testing with real spreadsheet data
