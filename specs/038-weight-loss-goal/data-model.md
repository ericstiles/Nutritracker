# Data Model: Weekly Weight Loss Goal

**Branch**: `038-weight-loss-goal` | **Date**: 2026-05-26

## Entities

### WeightGoal (Enumerated Value)

Represents the user's intended weekly fat-loss rate. Not a database entity — stored as a string preference.

| Attribute | Type | Description |
|-----------|------|-------------|
| storedValue | String | Key persisted in SharedPreferences |
| displayLabel | String | Text shown in the spinner |
| dailyDeficit | int | Kcal to subtract from TDEE per day |

**Valid values**:

| storedValue | displayLabel | dailyDeficit |
|-------------|-------------|-------------|
| `MAINTAIN` | Maintain Weight | 0 |
| `LOSE_HALF` | Lose 0.5 lb/wk | 250 |
| `LOSE_ONE` | Lose 1 lb/wk | 500 |
| `LOSE_ONE_HALF` | Lose 1.5 lb/wk | 750 |
| `LOSE_TWO` | Lose 2 lb/wk | 1,000 |

**Sentinel**: absent or empty string → treat as `MAINTAIN` (0 kcal deficit).

---

### DailyCalorieTarget (Derived, Display Only)

Not stored. Computed on demand when the Dashboard loads.

| Attribute | Type | Description |
|-----------|------|-------------|
| tdee | int | Raw TDEE from Mifflin-St Jeor (0 if body stats incomplete) |
| dailyDeficit | int | From saved WeightGoal (0 if not set) |
| netTarget | int | `tdee - dailyDeficit`; only shown when tdee > 0 |

**Visibility rules**:
- `netTarget` shown only when `tdee > 0` (body stats complete)
- `netTarget` hidden in weekly view

---

## SharedPreferences Schema

Store: `nutritrack_settings`

| Key | Type | Default (absent) | Values |
|-----|------|-----------------|--------|
| `body_weight_goal` | String | `""` (→ MAINTAIN) | `MAINTAIN`, `LOSE_HALF`, `LOSE_ONE`, `LOSE_ONE_HALF`, `LOSE_TWO` |

No schema migration required — new key, backward-compatible sentinel.
