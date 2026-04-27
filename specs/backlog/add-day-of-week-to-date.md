# Add Day of Week to Date at Top of Page

> **Status:** Backlog
> **Created:** 2026-04-26
> **Priority:** medium

## Overview

Display the day of the week (e.g., "Monday") alongside the date at the top of the app, so users can immediately see what day they are viewing without mentally mapping the date.

## Problem Statement

The date header currently shows a date string but not the day of the week. Users have to mentally convert the date to know whether they are looking at a Monday, Tuesday, etc. Adding the day name makes the date header more informative at a glance.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

Derive the day of the week from the currently displayed date and show it alongside or below the existing date string at the top of the Dashboard screen. Format: full day name (e.g., "Monday", "Tuesday" … "Sunday").

## Acceptance Criteria

- [ ] The day of the week is displayed at the top of the Dashboard for the currently selected date
- [ ] The day name updates correctly when the user navigates to a different date
- [ ] The day name is correct for all seven days of the week
- [ ] No layout regression on the existing date header

## Notes

- The date format stored in the app may need parsing to derive the day — check how the current date string is formatted vs. what `Calendar`/`SimpleDateFormat` needs
- Feature 027-dashboard-date-header previously added date display — this builds on that work
