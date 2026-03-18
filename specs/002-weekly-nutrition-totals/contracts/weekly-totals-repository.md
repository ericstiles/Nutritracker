# Contract: Weekly Totals Repository

**Feature**: 002-weekly-nutrition-totals | **Date**: 2026-03-18

## Interface Addition to EntryRepository

### `getWeeklyTotals(String endDate) → List<DailyTotals>`

Fetches daily totals (row 3) from up to 7 daily tabs for the 7-day window ending on `endDate`.

**Preconditions**:
- `endDate` is a valid date string in the app's format
- Spreadsheet is accessible (user is authenticated)

**Postconditions**:
- Returns a list of 0-7 `DailyTotals` objects (one per existing tab in the window)
- Only includes tabs that exist and have non-zero data
- Missing tabs are silently skipped (no errors)

**Error behavior**:
- Network error → throws exception (caller handles)
- No tabs exist in window → returns empty list

---

## UI Contract: Toggle State

### DashboardActivity Toggle

**States**:
1. **Daily** (default): Shows existing daily totals for selected date
2. **Weekly**: Shows `WeeklySummary` for 7-day window ending on selected date

**Transitions**:
- Toggle to Weekly → fetch weekly data, show totals + averages
- Toggle to Daily → show existing daily totals (already loaded or re-fetch)
- Change date (via calendar) → refresh whichever view is active
- Toggle state persists during date changes within the same session
