# Add Support for Daily Weigh-In

> **Status:** Backlog
> **Created:** 2026-05-24
> **Priority:** high

## Overview

Allow the user to record their weight for the current day. The weight is stored locally in the SQLite database, one entry per day. A future view will surface weight change over time.

## Problem Statement

There is no way to track body weight in the app today. Users who want to correlate nutrition intake with weight changes must track weight separately. Adding a daily weigh-in stores the data alongside food and workout entries so longitudinal trends can be surfaced later.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

## Acceptance Criteria

- [ ] User can enter a weight value for the current date
- [ ] Weight is stored in a local SQLite table (one row per date)
- [ ] Re-entering a weight for the same date overwrites the existing value
- [ ] Weight data persists across app restarts
- [ ] (Future) Weight history view shows change over time

## Notes

- Storage unit (lbs vs kg) and display format TBD
- History/trend view is out of scope for this item — tracked separately
- Should follow the same SQLite pattern as food_entries and workout_entries
