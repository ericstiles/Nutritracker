# Daily Statistics Table

> **Status:** Backlog
> **Created:** 2026-05-24
> **Priority:** medium

## Overview

Show a daily summary table in the app displaying the minimum data needed to track nutrition and weight trends: date, morning weight (lbs), total calories logged, and total protein (g).

## Problem Statement

NutriTrack captures calories and protein per food entry but does not surface a consolidated daily summary. To support TDEE calculation and weight trend analysis, the user needs to see all key daily metrics at a glance.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

## Acceptance Criteria

- [ ] Dashboard or dedicated screen shows a daily row with: Date, Morning weight (lbs), Total calories, Total protein (g)
- [ ] Data is pulled from local SQLite (food_entries + weight_entries)
- [ ] View is navigable by date

## Notes

- Morning weight requires the daily weigh-in feature (see: add-support-for-daily-weigh-in.md)
- Calories and protein already stored in food_entries via food_list join
