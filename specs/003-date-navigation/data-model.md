# Data Model: Date Navigation

**Feature**: 003-date-navigation | **Date**: 2026-03-18

## Entities

No new data entities required. This feature is purely UI — it modifies the existing `selectedDate` (Calendar) state in `DashboardActivity`.

## State Changes

### DashboardActivity Date State

| State | Type | Description |
|-------|------|-------------|
| selectedDate | Calendar | Existing in-memory date state — modified by arrows and Today button |

**Operations**:
- Back arrow: `selectedDate.add(Calendar.DAY_OF_MONTH, -1)`
- Forward arrow: `selectedDate.add(Calendar.DAY_OF_MONTH, 1)`
- Today: `selectedDate = Calendar.getInstance()`
- Calendar picker: existing behavior (unchanged)

All operations trigger the same `updateDateDisplay()` + `loadDailyTotals()` cycle.
