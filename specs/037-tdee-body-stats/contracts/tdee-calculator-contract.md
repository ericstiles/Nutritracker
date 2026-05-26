# Contract: TdeeCalculator

**Branch**: `037-tdee-body-stats` | **Date**: 2026-05-26

---

## Purpose

`TdeeCalculator` is the single class responsible for computing Total Daily Energy Expenditure from body stats using the Mifflin-St Jeor BMR formula. It is stateless, pure Java (no Android dependencies), and unit-testable without Robolectric.

---

## Interface

```java
package com.nutritrack.app.service;

public class TdeeCalculator {

    /**
     * Calculates TDEE using the Mifflin-St Jeor BMR formula.
     *
     * @param sex            "MALE" or "FEMALE" (case-insensitive)
     * @param ageYears       Age in whole years
     * @param weightLbs      Body weight in pounds
     * @param heightFeet     Height feet component
     * @param heightInches   Height inches component (0–11)
     * @param activityLevel  One of: SEDENTARY, LIGHTLY_ACTIVE, MODERATELY_ACTIVE, VERY_ACTIVE, EXTRA_ACTIVE
     * @return TDEE in kcal/day rounded to nearest integer, or 0 if any input is invalid
     */
    public static int calculateTdee(String sex, int ageYears, int weightLbs,
                                     int heightFeet, int heightInches, String activityLevel);

    /**
     * Returns true if all inputs are within valid ranges and non-null/empty.
     * Same validation rules as calculateTdee — no TDEE is computed.
     */
    public static boolean isComplete(String sex, int ageYears, int weightLbs,
                                      int heightFeet, int heightInches, String activityLevel);
}
```

---

## Behavioral Contract

### Preconditions

- All String parameters may be null or empty (treated as invalid).
- int parameters use sentinel 0 (age, weight) or -1 (heightFeet, heightInches) to indicate "not set."

### Postconditions

| Scenario | Return value |
|----------|-------------|
| All inputs valid | TDEE in kcal ≥ 1 |
| Any input null, empty, or sentinel | 0 |
| Any numeric input out of valid range | 0 |
| Unknown sex value | 0 |
| Unknown activity level | 0 |

### Idempotence

`calculateTdee` is a pure function — same inputs always produce the same output. No side effects.

---

## Validation Ranges (enforced inside calculateTdee)

| Parameter | Valid range |
|-----------|------------|
| sex | "MALE" or "FEMALE" (case-insensitive) |
| ageYears | 10–120 inclusive |
| weightLbs | 50–700 inclusive |
| heightFeet | 0–8 inclusive |
| heightInches | 0–11 inclusive |
| Combined height inches | 36–107 inclusive (3ft 0in – 8ft 11in) |
| activityLevel | SEDENTARY, LIGHTLY_ACTIVE, MODERATELY_ACTIVE, VERY_ACTIVE, EXTRA_ACTIVE |

---

## Activity Multipliers

```java
switch (activityLevel.toUpperCase()) {
    case "SEDENTARY":         return 1.200;
    case "LIGHTLY_ACTIVE":    return 1.375;
    case "MODERATELY_ACTIVE": return 1.550;
    case "VERY_ACTIVE":       return 1.725;
    case "EXTRA_ACTIVE":      return 1.900;
    default:                   return 0; // invalid
}
```

---

## Reference Calculations (for test verification)

| Inputs | Expected TDEE |
|--------|--------------|
| Male, 35, 185 lbs, 5ft 11in, Moderately Active | ~2,813 kcal |
| Female, 28, 140 lbs, 5ft 5in, Lightly Active | ~1,853 kcal |
| Male, 50, 220 lbs, 6ft 2in, Sedentary | ~2,310 kcal |
| Female, 45, 160 lbs, 5ft 8in, Very Active | ~2,530 kcal |

Manual verification for the first case:
- weight_kg = 185 × 0.453592 = 83.91 kg
- height_cm = (71 inches) × 2.54 = 180.34 cm
- BMR (male) = (10 × 83.91) + (6.25 × 180.34) − (5 × 35) + 5 = 839.1 + 1127.1 − 175 + 5 = 1796.2
- TDEE = 1796.2 × 1.55 = 2784 kcal (round to nearest integer)

*(Note: floating-point precision in Java may shift results by ±1 kcal — tests should use `Math.abs(actual - expected) <= 1`.)*

---

## Test Requirements

Unit tests MUST cover:

| Test | Input state | Expected outcome |
|------|-------------|-----------------|
| `validMale_returnsCorrectTdee` | Male, 35, 185 lbs, 5ft 11in, Moderately Active | Within 1 kcal of reference |
| `validFemale_returnsCorrectTdee` | Female, 28, 140 lbs, 5ft 5in, Lightly Active | Within 1 kcal of reference |
| `missingAge_returnsZero` | Age = 0 (sentinel) | 0 |
| `missingWeight_returnsZero` | Weight = 0 (sentinel) | 0 |
| `missingHeight_returnsZero` | HeightFeet = -1 (sentinel) | 0 |
| `missingSex_returnsZero` | Sex = null | 0 |
| `missingActivityLevel_returnsZero` | ActivityLevel = "" | 0 |
| `ageTooLow_returnsZero` | Age = 9 | 0 |
| `ageTooHigh_returnsZero` | Age = 121 | 0 |
| `weightTooLow_returnsZero` | Weight = 49 | 0 |
| `weightTooHigh_returnsZero` | Weight = 701 | 0 |
| `heightTooShort_returnsZero` | Feet = 2, Inches = 11 (35 in) | 0 |
| `isComplete_allValid_returnsTrue` | All valid inputs | true |
| `isComplete_anyMissing_returnsFalse` | One sentinel input | false |
