# Data Model: Protein & Fiber Percentage on Daily Total

**Feature**: 004-macro-percentages | **Date**: 2026-03-18

## Entities

No new data entities required. This feature adds a derived calculation on the existing `DailyTotals` model.

## Calculation

### Percentage of Calories from Macronutrient

| Input | Type | Description |
|-------|------|-------------|
| grams | int | Macronutrient amount in grams (protein or fiber) |
| totalCalories | int | Total daily calories |

**Formula**: `Math.round((grams * 4.0 / totalCalories) * 100)`

**Guard**: If `totalCalories == 0`, return `0`.

**Output**: `int` — percentage rounded to nearest whole number.

## Display Format

| Current | New |
|---------|-----|
| Protein: 145 | Protein: 145g (29%) |
| Fiber: 28 | Fiber: 28g (6%) |

Calories and Fat Calories remain unchanged (no percentage applied).
