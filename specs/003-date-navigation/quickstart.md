# Quickstart: Date Navigation

**Feature**: 003-date-navigation | **Date**: 2026-03-18

## Prerequisites

- Android Studio with Java 11 build tooling
- Existing NutriTrack app running

## Files to Modify

1. **activity_dashboard.xml** — Restructure the date selector row:
   - Add `ImageButton` (back arrow) to the left of `textSelectedDate`
   - Add `ImageButton` (forward arrow) to the right of `textSelectedDate`
   - Add `MaterialButton` (Today) next to existing calendar `ImageButton`

2. **DashboardActivity.java** — Add click handlers:
   - Back arrow: decrement date by 1 day, refresh
   - Forward arrow: increment date by 1 day, refresh
   - Today: reset to current date, skip refresh if already today

## Build & Test

```bash
# Build and deploy
./gradlew installDebug

# Run Espresso UI tests (if added)
./gradlew connectedDebugAndroidTest
```

## Suggested Implementation Order

1. Update layout XML (add arrow + Today buttons)
2. Add click handlers in DashboardActivity
3. Test: arrow navigation changes date and refreshes data
4. Test: Today button resets to current date
5. Test: all controls keep date in sync with calendar picker
