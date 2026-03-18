# Research: Date Navigation

**Feature**: 003-date-navigation | **Date**: 2026-03-18

## Research Task 1: Existing Date Handling in DashboardActivity

### Findings

The dashboard already manages a selected date via a `Calendar` instance. The `DatePickerDialog` updates this calendar, and `loadDailyTotals()` is called with the formatted date. The existing pattern:

1. `selectedDate` (Calendar) holds the current date state
2. Date picker updates `selectedDate` and calls `updateDateDisplay()` + `loadDailyTotals()`
3. The formatted date string is passed to other activities via intent extras

### Decision: Reuse existing date state and refresh pattern

**Rationale**: The arrow buttons and Today button simply modify `selectedDate` and trigger the same refresh cycle. No new date management logic needed.

**Arrow handler**: `selectedDate.add(Calendar.DAY_OF_MONTH, -1)` for back, `+1` for forward, then call existing `updateDateDisplay()` and `loadDailyTotals()`.

**Today handler**: `selectedDate = Calendar.getInstance()`, then same refresh.

## Research Task 2: Arrow Icon Options

### Decision: Use Material Design vector icons

**Rationale**: Android's Material icon set includes `ic_chevron_left` and `ic_chevron_right` (or `ic_arrow_back` / `ic_arrow_forward`). These are standard, recognizable, and consistent with the existing calendar icon style.

**Implementation**: Use `ImageButton` with `app:srcCompat` pointing to vector drawables. Match the 48dp touch target size of the existing calendar button.

## Research Task 3: Today Button Design

### Decision: Text button labeled "Today"

**Rationale**: A text button is clearer than an icon for this action. Material `MaterialButton` with `style="@style/Widget.MaterialComponents.Button.TextButton"` provides a compact, tappable button that sits well next to the calendar icon.

**Optimization**: Skip refresh if selected date is already today (compare year + day of year).

## Research Task 4: Rapid Tap Handling

### Decision: No special debouncing needed

**Rationale**: Each arrow tap modifies the in-memory `Calendar` object (instant), updates the date text (instant), and triggers a data fetch. If the user taps again before the fetch completes, the new fetch supersedes the old one. The existing `AsyncTask` or threading pattern will naturally handle this — the UI date updates immediately, and the data catches up.

If rapid taps cause visual flicker, a simple approach is to cancel any in-flight fetch before starting a new one.

## Summary of Decisions

| Topic | Decision | Risk |
|-------|----------|------|
| Date state | Reuse existing `selectedDate` Calendar | None |
| Arrow icons | Material vector icons (chevron left/right) | None |
| Today button | Material text button | None |
| Rapid taps | No debounce — cancel in-flight fetch on new tap | Low |
| Layout | Arrows flank date text; Today button next to calendar | None |
