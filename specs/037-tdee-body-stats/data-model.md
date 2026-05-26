# Data Model: TDEE Body Stats Display

**Branch**: `037-tdee-body-stats` | **Date**: 2026-05-26

---

## Overview

This feature introduces no new database tables or SharedPreferences files. It extends the existing `nutritrack_settings` SharedPreferences with six new scalar keys representing the user's body stats. TDEE is a derived value — calculated on demand from stored stats, never stored independently.

---

## SharedPreferences Schema — `nutritrack_settings` Additions

Existing keys (unchanged): `protein_goal_grams`, `fiber_goal_grams`, `install_uuid`

| Key | Type | Sentinel (not set) | Valid Range | Description |
|-----|------|--------------------|-------------|-------------|
| `body_sex` | String | absent / "" | "MALE" or "FEMALE" | Biological sex for Mifflin-St Jeor |
| `body_age` | int | 0 | 10–120 | Age in whole years |
| `body_weight_lbs` | int | 0 | 50–700 | Body weight in pounds |
| `body_height_feet` | int | -1 | 0–8 | Height feet component |
| `body_height_inches` | int | -1 | 0–11 | Height inches component |
| `body_activity_level` | String | absent / "" | See below | Activity level enum name |

### Activity Level Enum Values

| Stored value | Display label | TDEE multiplier |
|-------------|--------------|----------------|
| `SEDENTARY` | Sedentary | 1.2 |
| `LIGHTLY_ACTIVE` | Lightly Active | 1.375 |
| `MODERATELY_ACTIVE` | Moderately Active | 1.55 |
| `VERY_ACTIVE` | Very Active | 1.725 |
| `EXTRA_ACTIVE` | Extra Active | 1.9 |

### Combined Height Validation

Combined height in inches = (feet × 12) + inches_component. Valid range: 36–107 inches (3ft 0in – 8ft 11in).

---

## Derived Value: TDEE

TDEE is not stored. It is calculated whenever the dashboard loads or body stats are saved.

**Calculation pipeline**:
1. Read all six body stat keys from SharedPreferences.
2. If any key is at its sentinel value, TDEE = 0 (absent).
3. Otherwise:
   a. Convert weight: weight_kg = weight_lbs × 0.453592
   b. Convert height: height_cm = ((feet × 12) + inches) × 2.54
   c. Calculate BMR:
      - Male:   (10 × weight_kg) + (6.25 × height_cm) − (5 × age) + 5
      - Female: (10 × weight_kg) + (6.25 × height_cm) − (5 × age) − 161
   d. Multiply BMR × activity multiplier
   e. Round to nearest integer
4. Return TDEE (or 0 if invalid).

---

## Validation Rules

| Field | Rule | Error message |
|-------|------|--------------|
| Sex | Must be MALE or FEMALE | Not applicable (spinner/toggle — no free text) |
| Age | 10 ≤ age ≤ 120 | "Age must be between 10 and 120" |
| Weight | 50 ≤ weight ≤ 700 | "Weight must be between 50 and 700 lbs" |
| Height | 36 ≤ combined_inches ≤ 107 | "Height must be between 3ft 0in and 8ft 11in" |
| Activity | Must be one of the five enum values | Not applicable (spinner — no free text) |

All five fields must pass validation before TDEE is calculated or stored. A single invalid or missing field suppresses the dashboard target entirely.

---

## State: Dashboard Target Visibility

```
TDEE = 0 (sentinel) → Daily Target row: GONE
TDEE > 0            → Daily Target row: VISIBLE, shows "X kcal target"
```

Weekly view: Daily Target row is always GONE regardless of TDEE value.

---

## Migration

No migration needed. The new keys are absent on existing installs. The absence sentinel means TDEE = 0 = no target displayed. Users on existing installs see no change until they enter body stats.
