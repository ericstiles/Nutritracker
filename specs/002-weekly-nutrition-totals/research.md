# Research: Weekly Nutrition Totals

**Feature**: 002-weekly-nutrition-totals | **Date**: 2026-03-18

## Research Task 1: Fetching Multiple Daily Tabs Efficiently

### Problem

The weekly view needs totals from up to 7 daily tabs. Currently `getDailyTotals()` fetches one tab at a time. Fetching 7 tabs sequentially could be slow.

### Decision: Use batch read via `spreadsheets.values.batchGet`

**Rationale**: The Google Sheets API v4 supports `batchGet` which fetches multiple ranges in a single API call. We can request `E3:N3` from up to 7 daily tabs at once, reducing 7 API calls to 1.

**Pattern**: `sheetsService.spreadsheets().values().batchGet(spreadsheetId).setRanges(rangeList)` where each range is `"{tabName}"!E3:N3`.

**Alternatives considered**:
- Sequential fetches (7 individual API calls): Slow, wastes rate limit quota. Rejected.
- Cache daily totals locally: Adds complexity, stale data risk. Rejected (YAGNI for now).

## Research Task 2: Tab Existence Check for 7-Day Window

### Problem

Not all 7 days in the window will have daily tabs. Need to handle missing days gracefully.

### Decision: List all tabs first, then batch-read only existing ones

**Rationale**: The existing `spreadsheets().get()` call already returns all sheet titles. Filter to find which of the 7 target dates have tabs, then `batchGet` only those. Missing days contribute zero to totals and don't count toward the average divisor.

**Alternatives considered**:
- Try to read all 7 and handle 404s: API errors are expensive and noisy. Rejected.
- Pre-create tabs for missing days: Unrelated side effect. Rejected.

## Research Task 3: Daily Average Calculation

### Problem

Spec requires daily averages calculated as total / days_with_data (not total / 7).

### Decision: Track count of days with data alongside totals

**Rationale**: Simple integer counter. When a tab exists and has non-zero row 3 values, increment the count. Divide totals by this count for averages. If count is 0, averages are 0.

**Edge case**: A tab exists but row 3 has all zeros (no food logged). This counts as a day without data for average purposes (to avoid diluting the average with zero days).

## Research Task 4: Daily/Weekly Toggle UI Pattern

### Decision: Use a Material `TabLayout` or `ToggleButton` above the totals section

**Rationale**: A two-option toggle (Daily / Weekly) is the simplest pattern for switching views. Material `TabLayout` with two tabs provides a familiar Android pattern with built-in selection state. Alternatively, a `ToggleButton` or `MaterialButtonToggleGroup` works well for a binary choice.

**Decision**: Use `MaterialButtonToggleGroup` with two `MaterialButton` children ("Daily" / "Weekly"). This is simpler than `TabLayout` for a two-option choice and doesn't imply swiping between pages.

## Summary of Decisions

| Topic | Decision | Risk |
|-------|----------|------|
| Multi-tab fetch | `batchGet` for all existing tabs in one API call | Low — standard API |
| Missing days | List tabs first, only read existing ones | None |
| Average calculation | Count days with data, divide totals by count | None |
| Toggle UI | `MaterialButtonToggleGroup` (Daily / Weekly) | Low — standard component |
