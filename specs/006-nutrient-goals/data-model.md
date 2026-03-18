# Data Model: Nutrient Goals & Display Polish

**Feature**: 006-nutrient-goals | **Date**: 2026-03-18

## New Entities

### ProteinGoal (Preference)

A user-configured daily protein target stored as a persistent application preference.

| Field | Type | Constraints | Default |
|-------|------|-------------|---------|
| proteinGoalGrams | int | ≥ 1 | 100 |

**Storage key**: `"protein_goal_grams"` in `"nutritrack_settings"` SharedPreferences
**Validation**: Must be ≥ 1; values < 1 are rejected with an error message before saving.

---

### FiberGoal (Preference)

A user-configured daily fiber target stored as a persistent application preference.

| Field | Type | Constraints | Default |
|-------|------|-------------|---------|
| fiberGoalGrams | int | ≥ 1 | 30 |

**Storage key**: `"fiber_goal_grams"` in `"nutritrack_settings"` SharedPreferences
**Validation**: Must be ≥ 1; values < 1 are rejected with an error message before saving.

---

## Modified Calculation

### Goal-Based Percentage

`calculatePercentageOfGoal(int actual, int goal)` → `int`

**Formula**: `Math.round((actual * 100.0) / goal)`
**Guard**: Returns 0 if `goal ≤ 0` (defensive; should not occur after validation).

**Distinct from** `calculatePercentageOfCalories(int grams, int totalCalories)`:
- Calorie-based: converts grams to calories (`× 4`) before dividing by total calories
- Goal-based: no unit conversion — both values are in grams

---

## No New Classes Required

All new state fits into:
- Two SharedPreferences keys (preferences, not objects)
- One new pure method on the existing `NutritionCalculator` class

No new model classes, repositories, or services are introduced.
