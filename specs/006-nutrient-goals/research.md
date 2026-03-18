# Research: Nutrient Goals & Display Polish

**Feature**: 006-nutrient-goals | **Date**: 2026-03-18

## Research Task 1: Percentage Calculation — Goal-Based vs Calorie-Based

### Problem

The current `calculatePercentageOfCalories(int grams, int totalCalories)` uses the formula `grams × 4 / totalCalories × 100`. For this feature, the denominator changes from total calories to the user's configured goal in grams.

### Decision: Add a new `calculatePercentageOfGoal(int actual, int goal)` method

**Formula**: `Math.round((actual * 100.0) / goal)` — no calorie conversion needed since both values are in grams.

**Guard**: Return 0 if goal ≤ 0 (should not occur due to validation, but defensively handled).

**Rationale**: A separate method name makes the intent clear and avoids confusing the two semantics (`/calories` vs `/goal`). The existing `calculatePercentageOfCalories` is kept unchanged for any future calorie-based use.

**Alternatives considered**:
- Overload the existing method with a different name: rejected — calorie-based and goal-based have different semantics
- Inline the calculation in DashboardActivity: rejected — not unit-testable in isolation (constitution TDD requirement)

## Research Task 2: Settings Storage for Goal Values

### Problem

Where and how to store the new protein and fiber goal preferences alongside existing settings.

### Decision: Add to existing `"nutritrack_settings"` SharedPreferences store

Keys: `"protein_goal_grams"` (default 100) and `"fiber_goal_grams"` (default 30).

**Rationale**: Consistent with the existing pattern — `spreadsheet_id` and `retention_days` are already stored in `"nutritrack_settings"`. No new storage mechanism is needed.

**Pattern follows**: `SettingsActivity.getRetentionDays(context)` / `saveRetentionDays(context, days)` — static helpers that are easily called from DashboardActivity.

## Research Task 3: Dashboard Layout Fix (Card at Top, Buttons at Bottom)

### Problem

The current layout has a `<View weight=1>` spacer between the nutrition card and the date selector, causing the card to float in the middle of the screen. The fix is to move the spacer to between the date selector and the action buttons so that free space falls between the navigation controls and the Add Food button.

### Decision: Move the spacer `<View>` below the date selector row

Current layout order:
1. Title
2. Loading text
3. Nutrition card
4. **Spacer (weight=1)** ← currently here, pushes card up and buttons down evenly
5. Date selector
6. Add Food button
7. Edit Entries button
8. Add to List button

Target layout order:
1. Title
2. Toggle (Daily/Weekly)
3. Weekly info text
4. Loading text
5. Nutrition card
6. Date selector
7. **Spacer (weight=1)** ← move here, free space between nav and buttons
8. Add Food button
9. Edit Entries button
10. Add to List button

**Rationale**: Moving one XML element requires no Java changes and achieves the desired visual result.

## Research Task 4: Integer Display for Weekly Averages

### Problem

`formatValue(double)` returns a decimal string when the value is not a whole number (e.g., `2857.14`). Weekly averages are computed via `getAvgCalories()` which returns a `double`.

### Decision: Use `Math.round()` before calling `formatValue()` for weekly averages

Cast averages to `long` via `Math.round()` at the display site in `loadWeeklyTotals()`. This avoids touching `WeeklyTotalsService` or `WeeklySummary` — rounding is a display concern, not a data concern.

**Rationale**: Minimal change. The data model stays as `double` for accuracy; rounding happens only at display time, consistent with YAGNI.

## Summary of Decisions

| Topic | Decision | Risk |
|-------|----------|------|
| Calculation | New `calculatePercentageOfGoal(actual, goal)` method | None |
| Storage | SharedPreferences keys in existing `"nutritrack_settings"` store | None |
| Layout | Move spacer below date selector | None |
| Weekly integers | `Math.round()` at display site in `loadWeeklyTotals()` | None |
