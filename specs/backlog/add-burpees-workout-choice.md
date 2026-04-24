# Add Burpees to Workout Choices

> **Status:** Backlog
> **Created:** 2026-04-24
> **Priority:** high

## Overview

Add Burpees as a selectable workout type in the Add Workout screen, with an integer input field for recording the number of burpees completed.

## Problem Statement

The current workout types do not include Burpees. Users who do burpees as part of their exercise routine cannot log them. The input type should be an integer (whole number count of reps), distinct from the existing miles/minutes/text input kinds.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

## Acceptance Criteria

- [ ] Burpees appears as a selectable option in the workout type spinner
- [ ] Selecting Burpees shows an integer input field (whole numbers only)
- [ ] The entered count is saved to the Workouts sheet alongside the date and workout type

## Notes

- Requires adding a new `WorkoutInputKind` (e.g., `COUNT`) or reusing an existing integer-compatible kind
- The `WorkoutType` enum needs a new `BURPEES` entry with the appropriate `inputKind`
