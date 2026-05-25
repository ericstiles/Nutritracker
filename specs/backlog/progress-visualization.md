# Progress Visualization

> **Status:** Backlog
> **Created:** 2026-05-24
> **Priority:** medium

## Overview

Add a chart or trend view showing weight and calorie intake over time, so the user can visually track progress and spot when trends drift from the target.

## Problem Statement

Raw daily numbers (weight, calories) are hard to interpret without a trend line. MacroFactor provides this automatically; NutriTrack needs at minimum a simple time-series view of weight and calorie data to make the logged data actionable.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

## Acceptance Criteria

- [ ] Chart shows morning weight over the last 30–90 days
- [ ] Chart shows daily calorie intake over the same period
- [ ] Data sourced from local SQLite (weight_entries + food_entries)
- [ ] View is navigable (zoom, scroll, or date range picker)

## Notes

- Simplest implementation: a scrollable list with sparklines or a basic line chart (MPAndroidChart or Canvas-drawn)
- Could start with a table view of date/weight/calories before adding charting
- Depends on daily weigh-in feature being shipped first (see: add-support-for-daily-weigh-in.md)
