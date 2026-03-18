# NutriTrack

Android nutrition tracking app that integrates with Google Sheets. Users search for foods, adjust servings, categorize meals, and log entries to a personal spreadsheet.

## Next Steps

### 002 - Daily & Weekly Nutrition Totals
Expand the dashboard to show daily and weekly nutrition summaries. Daily totals already exist (row 3 of the daily tab); this feature would add a weekly view that aggregates the last 7 daily tabs into a combined summary.

### 003 - Date Navigation
Add date navigation controls to the main page alongside the existing calendar button. A back arrow (previous day) and forward arrow (next day) will wrap the displayed date, allowing quick day-by-day browsing. A "Today" button next to the calendar provides a one-tap reset to the current date.

### 004 - Protein & Fiber Percentage on Daily Total
Display protein and fiber as percentages of total daily calories in the daily totals view. Helps users quickly gauge macronutrient balance at a glance.

### 005 - Sheet Cleanup
Automated housekeeping to delete daily tabs older than a configurable retention period (default 90 days). Helps keep the spreadsheet manageable as tabs accumulate over time. Includes a confirmation step before deletion.
