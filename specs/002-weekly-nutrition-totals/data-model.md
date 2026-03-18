# Data Model: Weekly Nutrition Totals

**Feature**: 002-weekly-nutrition-totals | **Date**: 2026-03-18

## Entities

### WeeklySummary

Aggregation of up to 7 daily totals for a given date window.

| Field | Type | Description |
|-------|------|-------------|
| totalCalories | int | Sum of calories across all days with data |
| totalFatCalories | int | Sum of fat calories across all days with data |
| totalProtein | int | Sum of protein (g) across all days with data |
| totalFiber | int | Sum of fiber (g) across all days with data |
| daysWithData | int | Count of days that had non-zero totals (1-7) |
| startDate | String | First date in the 7-day window (oldest) |
| endDate | String | Last date in the 7-day window (selected date) |

**Derived values** (not stored, computed on access):
- `avgCalories` = totalCalories / daysWithData
- `avgFatCalories` = totalFatCalories / daysWithData
- `avgProtein` = totalProtein / daysWithData
- `avgFiber` = totalFiber / daysWithData

**Validation**: If `daysWithData` is 0, all averages return 0.

**Factory method**: `WeeklySummary.zero()` returns an empty summary (all zeros) for when no data exists.

### DailyTotals (existing)

| Field | Type | Description |
|-------|------|-------------|
| calories | int | Total calories from row 3, column E |
| fatCalories | int | Total fat calories from row 3, column F |
| protein | int | Total protein (g) from row 3, column G |
| fiber | int | Total fiber (g) from row 3, column N |

Already exists in the codebase. Used as input to build `WeeklySummary`.

## Relationships

```
Selected Date
    │
    ▼
7-day window (selectedDate - 6 days through selectedDate)
    │
    ▼
List<DailyTotals> (0 to 7 entries, fetched via batchGet)
    │
    ▼
WeeklySummary (aggregated totals + averages)
```

- `WeeklyTotalsService` takes a date and produces a `WeeklySummary`
- It uses `EntryRepository` to fetch `DailyTotals` for each existing tab in the window
- `DashboardActivity` displays either `DailyTotals` or `WeeklySummary` based on toggle state
