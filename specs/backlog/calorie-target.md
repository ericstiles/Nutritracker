# Calorie Target

> **Status:** Backlog
> **Created:** 2026-05-24
> **Priority:** medium

## Overview

Allow the user to set a daily calorie target (starting from TDEE − 500 cal/day for ~1 lb/week loss) and recalculate it every two weeks based on actual weight and intake trends.

## Problem Statement

NutriTrack shows calories consumed but has no concept of a daily target or deficit. Without a target, the user cannot tell whether they are in a deficit or by how much.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

## Acceptance Criteria

- [ ] User can set a daily calorie target (manual input or calculated from TDEE estimate)
- [ ] Dashboard shows calories consumed vs. target (remaining/over)
- [ ] Target is stored locally and persists across sessions
- [ ] Bi-weekly prompt or calculation suggests adjusting the target based on actual trend

## Notes

- Initial default: TDEE estimate − 500 cal/day
- Recalculate every 2 weeks using TDEE calculation feature (see: tdee-calculation.md)
- Adjustment logic: if losing faster than 1 lb/week → add 100–200 cal; slower → subtract
