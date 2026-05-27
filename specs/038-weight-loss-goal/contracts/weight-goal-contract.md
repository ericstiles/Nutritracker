# Contract: Weight Goal Settings & Deficit Lookup

**Feature**: 038-weight-loss-goal | **Date**: 2026-05-26

## Overview

Defines the interface for persisting and retrieving the user's weekly weight loss goal, and for computing the daily calorie deficit from the saved goal. Implemented in `SettingsActivity` following the existing body-stat getter/setter pattern.

---

## Static Methods

### saveBodyWeightGoal(Context, String)

Persist the selected weight goal.

| Parameter | Type | Valid values |
|-----------|------|-------------|
| context | Context | Activity or application context |
| value | String | `MAINTAIN`, `LOSE_HALF`, `LOSE_ONE`, `LOSE_ONE_HALF`, `LOSE_TWO` |

**Postcondition**: `getBodyWeightGoal(context)` returns `value`.

---

### getBodyWeightGoal(Context) → String

Retrieve the saved weight goal.

**Returns**: saved string, or `""` if never set.

---

### getWeightGoalDeficit(Context) → int

Convert the saved goal to a daily kcal deficit.

| Saved value | Return value |
|-------------|-------------|
| `""` (absent) | 0 |
| `MAINTAIN` | 0 |
| `LOSE_HALF` | 250 |
| `LOSE_ONE` | 500 |
| `LOSE_ONE_HALF` | 750 |
| `LOSE_TWO` | 1000 |
| Any unrecognized value | 0 (safe default) |

---

## Dashboard Integration Contract

The Dashboard calls the following to compute the displayed target:

```
int tdee = TdeeCalculator.calculateTdee(sex, age, weight, heightFt, heightIn, activity);
int deficit = SettingsActivity.getWeightGoalDeficit(context);
int displayedTarget = tdee - deficit;

if (tdee > 0) {
    // show displayedTarget
} else {
    // hide target row
}
```

**Invariant**: If `tdee == 0` (body stats incomplete), the target row is always hidden regardless of `deficit`.

---

## Spinner ↔ Value Mapping

Resources define parallel arrays (display labels and stored values at matching indices):

| Index | Display label (entries array) | Stored value (values array) |
|-------|------------------------------|-----------------------------|
| 0 | Maintain Weight | MAINTAIN |
| 1 | Lose 0.5 lb/wk | LOSE_HALF |
| 2 | Lose 1 lb/wk | LOSE_ONE |
| 3 | Lose 1.5 lb/wk | LOSE_ONE_HALF |
| 4 | Lose 2 lb/wk | LOSE_TWO |

Default spinner position: 0 (Maintain Weight) when no value is saved.
