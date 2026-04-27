# Show Workout Data for the Current Date

> **Status:** Backlog
> **Created:** 2026-04-26
> **Priority:** medium

## Overview

Display the workout entries logged for the selected date directly on the Dashboard, positioned below the meal chip data and above the date navigation controls (date, arrows, Today button).

## Problem Statement

Workout entries are recorded to the Workouts sheet but are not visible anywhere on the Dashboard. Users have no way to see what workouts they logged for a given day without leaving the app and checking the spreadsheet. Adding a workout summary section to the Dashboard gives users a complete picture of their day — nutrition and activity — in one place.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

Fetch the workout entries for the currently selected date from the Workouts sheet and display them in a dedicated section on the Dashboard, placed between the meal chips and the date navigation row. Each entry should show the workout type and value (e.g., "Burpees: 50", "Walking: 2.5 mi"). If no workouts are logged for that date, show nothing or a subtle empty state.

## Acceptance Criteria

- [ ] Workout entries for the selected date are displayed on the Dashboard
- [ ] The workout section appears below the meal chip data and above the date/arrow/Today controls
- [ ] Entries update when the user navigates to a different date
- [ ] Each entry shows the workout type label and its value
- [ ] If no workouts exist for the date, the section is hidden or shows an appropriate empty state
- [ ] Nutrition data and date navigation are not affected by the addition

## Notes

- Data source: Workouts tab in Google Sheets (same tab used by AddWorkoutActivity)
- Consider caching: the per-date cache pattern used for nutrition data should apply here too
- Workout data format in sheet: date, workout type, value (three columns)
- This feature depends on the Workouts tab existing (introduced in 031-capture-workouts)
