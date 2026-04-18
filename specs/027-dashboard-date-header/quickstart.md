# Quickstart: Dashboard Date Header (027)

## What Changes

**One method modified**: `DashboardActivity.updateDateDisplay()`

**Before**:
```java
private void updateDateDisplay() {
    textSelectedDate.setText(selectedMonth + "/" + selectedDay);
}
```

**After**:
```java
private void updateDateDisplay() {
    textSelectedDate.setText(selectedMonth + "/" + selectedDay);
    Calendar cal = Calendar.getInstance();
    cal.set(selectedYear, selectedMonth - 1, selectedDay);
    String title = new SimpleDateFormat("MMM d", Locale.getDefault()).format(cal.getTime());
    if (getSupportActionBar() != null) {
        getSupportActionBar().setTitle(title);
    }
}
```

## Coverage

`updateDateDisplay()` is already called in all date-change paths:
- App launch (default to today)
- Back arrow navigation
- Forward arrow navigation
- Calendar picker selection
- "Today" button press

No other call sites need modification.

## Test Approach (TDD)

1. Write unit test: `DashboardActivity` sets ActionBar title to "Apr 18" when date is 2026-04-18
2. Run → RED (no title set)
3. Implement the `updateDateDisplay()` change
4. Run → GREEN
5. Write test for date change: navigate to a different date, verify title updates

## Files Touched

| File | Change |
|------|--------|
| `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` | Update `updateDateDisplay()` |
| `app/src/test/java/com/nutritrack/app/ui/DashboardActivityTest.java` | New test file |
