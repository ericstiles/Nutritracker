# TDEE Calculation

> **Status:** Backlog
> **Created:** 2026-05-24
> **Priority:** medium

## Overview

Every two weeks, calculate the user's estimated Total Daily Energy Expenditure (TDEE) by comparing average daily calorie intake against average weekly weight change, then surface whether the current calorie target needs adjustment (~100–200 cal).

## Problem Statement

Without an estimated TDEE, the user has no data-driven way to set or adjust a calorie target. MacroFactor automates this; the manual equivalent is a bi-weekly calculation using logged calories and weight trend from NutriTrack.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

## Acceptance Criteria

- [ ] App surfaces a TDEE estimate based on the last 2 weeks of calorie and weight data
- [ ] Estimate updates every 2 weeks (or on demand)
- [ ] Includes a recommendation: maintain, increase, or decrease intake by ~100–200 cal/day
- [ ] Requires at least 14 days of weight + calorie data to calculate

## Notes

- Formula: if weight trending down faster than target → increase calories; slower → decrease
- Depends on daily weigh-in and calorie logging being complete for the period
- Could start as a read-only calculation screen before adding automated adjustments
