# Research: Protein & Fiber Percentage on Daily Total

**Feature**: 004-macro-percentages | **Date**: 2026-03-18

## Research Task 1: Percentage Calculation Placement

### Problem

Where should the percentage calculation live? Options: in the model, in a service, or inline in the UI.

### Decision: Add to existing `NutritionCalculator` service

**Rationale**: `NutritionCalculator` already exists in the codebase for nutrition-related calculations. Adding `calculatePercentageOfCalories(int grams, int totalCalories)` keeps calculation logic centralized and testable.

**Alternatives considered**:
- Add methods to `DailyTotals` model: Violates Single Responsibility — model shouldn't calculate derived values. Rejected.
- Inline in DashboardActivity: Not testable in isolation. Rejected.

## Research Task 2: Display Format

### Decision: Show as "Xg (Y%)" inline with existing values

**Rationale**: The dashboard currently shows values like "145" for protein grams. The new format would be "145g (29%)". This is compact, readable, and doesn't require layout restructuring.

**Alternatives considered**:
- Separate line for percentage: Takes more vertical space, clutters the dashboard. Rejected.
- Progress bar / visual indicator: Over-engineered for this feature. Rejected (YAGNI).

## Research Task 3: Rounding and Edge Cases

### Decision: Round to nearest whole number, show 0% for zero calories

**Rationale**: Whole numbers are cleaner on a mobile dashboard. For zero-calorie days (no food logged), showing "0g (0%)" is clear and avoids division-by-zero errors.

**Implementation**: `Math.round((grams * 4.0 / totalCalories) * 100)` with a guard for `totalCalories == 0`.

## Summary of Decisions

| Topic | Decision | Risk |
|-------|----------|------|
| Calculation placement | `NutritionCalculator` service | None — existing pattern |
| Display format | "Xg (Y%)" inline | None |
| Rounding | Nearest whole number | None |
| Zero calories | Show 0% | None |
