# Data Model: Dashboard Date Header (027)

## Overview

This feature is display-only. No new entities, database changes, or persistent data are introduced. The date state already exists in `DashboardActivity` as three `int` fields:

- `selectedYear` — four-digit year
- `selectedMonth` — 1-based month (1 = January)
- `selectedDay` — day of month

## Display Transformation

The existing date state is transformed for display in `updateDateDisplay()`:

| Input | Current Output (`textSelectedDate`) | New Output (ActionBar title) |
|-------|--------------------------------------|------------------------------|
| year=2026, month=4, day=18 | "4/18" | "Apr 18" |
| year=2026, month=12, day=1 | "12/1" | "Dec 1" |
| year=2025, month=1, day=31 | "1/31" | "Jan 31" |

## No Schema Changes

- No new fields on any model class
- No SharedPreferences keys
- No Google Sheets columns
- No new dependencies
