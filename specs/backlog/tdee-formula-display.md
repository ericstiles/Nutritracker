# TDEE Formula Display

> **Status:** Backlog
> **Created:** 2026-05-26
> **Priority:** medium

## Overview

Calculate the user's Total Daily Energy Expenditure (TDEE) from body stats (age, sex, weight, height, activity level) using the Mifflin-St Jeor formula and display the result as a daily calorie target on the dashboard. A new Settings section captures the required inputs.

## Problem Statement

The dashboard shows calories consumed but has no calorie target to compare against. The user cannot tell whether they are in a deficit, at maintenance, or over. Capturing basic body stats enables an immediate, formula-based TDEE estimate that does not require weeks of logged data.

## Proposed Solution

Add a "Body Stats" section to the Settings screen with fields for:
- Biological sex (Male / Female)
- Age (years)
- Weight (lbs, converted to kg internally)
- Height (ft/in or cm)
- Activity level (Sedentary / Lightly Active / Moderately Active / Very Active / Extra Active)

Use the Mifflin-St Jeor BMR formula with a Harris-Benedict activity multiplier to compute TDEE. Store the result in SharedPreferences. Display the TDEE as a "Daily Target" value on the dashboard alongside the consumed total (e.g., "1,420 / 2,200 kcal").

## Acceptance Criteria

- [ ] Settings screen has a "Body Stats" section with the five required fields
- [ ] Body stats persist across app restarts
- [ ] TDEE is recalculated whenever any body stat is saved
- [ ] Dashboard displays a daily calorie target derived from the stored TDEE
- [ ] If no body stats are entered, the calorie target is hidden (no empty/zero state shown)
- [ ] Mifflin-St Jeor formula is used (not Harris-Benedict original)

## Notes

- Mifflin-St Jeor BMR:
  - Male:   (10 × weight_kg) + (6.25 × height_cm) − (5 × age) + 5
  - Female: (10 × weight_kg) + (6.25 × height_cm) − (5 × age) − 161
- Activity multipliers: Sedentary 1.2 / Lightly Active 1.375 / Moderately Active 1.55 / Very Active 1.725 / Extra Active 1.9
- Store stats in `nutritrack_settings` (backed up by Android Auto Backup per feature 036)
- Related: calorie-target.md (uses TDEE for deficit tracking), tdee-calculation.md (empirical bi-weekly recalc)
- This item delivers the formula-based baseline; tdee-calculation.md refines it over time with real data
