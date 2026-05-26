# Research: TDEE Body Stats Display

**Branch**: `037-tdee-body-stats` | **Date**: 2026-05-26

---

## Decision 1: TDEE Formula — Mifflin-St Jeor

**Decision**: Use the Mifflin-St Jeor BMR formula with Harris-Benedict activity multipliers.

**Rationale**: Specified explicitly in the feature request. Mifflin-St Jeor (1990) is the current clinical standard — more accurate than the older Harris-Benedict original (1919) on modern populations. Widely used in fitness apps (MyFitnessPal, MacroFactor, Cronometer).

**Formulas**:
- Male BMR:   (10 × weight_kg) + (6.25 × height_cm) − (5 × age) + 5
- Female BMR: (10 × weight_kg) + (6.25 × height_cm) − (5 × age) − 161
- TDEE = BMR × activity_multiplier

**Activity multipliers** (Harris-Benedict):

| Level | Multiplier |
|-------|-----------|
| Sedentary | 1.2 |
| Lightly Active | 1.375 |
| Moderately Active | 1.55 |
| Very Active | 1.725 |
| Extra Active | 1.9 |

**Unit conversions**:
- Pounds → kg: weight_kg = weight_lbs × 0.453592
- Inches → cm: height_cm = total_inches × 2.54

**Alternatives considered**: Harris-Benedict original (rejected — less accurate), Katch-McArdle (rejected — requires body fat %, not collected).

---

## Decision 2: Storage — Extend Existing SharedPreferences

**Decision**: Store all five body stats as additional keys in `nutritrack_settings` SharedPreferences. No new file or database table required.

**Rationale**: The existing pattern (SettingsActivity static getters/setters on `nutritrack_settings`) is consistent, simple, and already backed up by Android Auto Backup (feature 036). Adding five new keys follows the same pattern as protein_goal_grams and fiber_goal_grams.

**New keys**:

| Key | Type | Description |
|-----|------|-------------|
| `body_sex` | String | "MALE" or "FEMALE" |
| `body_age` | int | Age in whole years; 0 = not set |
| `body_weight_lbs` | int | Weight in pounds; 0 = not set |
| `body_height_feet` | int | Height feet component; -1 = not set |
| `body_height_inches` | int | Height inches component (0–11); -1 = not set |
| `body_activity_level` | String | Enum name: SEDENTARY, LIGHTLY_ACTIVE, MODERATELY_ACTIVE, VERY_ACTIVE, EXTRA_ACTIVE |

**Sentinel values**: age/weight 0 = unset; height_feet/inches -1 = unset; sex/activity_level absent or empty = unset. All five must be set to calculate TDEE.

**Alternatives considered**: New `nutritrack_body_stats` SharedPreferences file (rejected — unnecessary fragmentation; the data is not sensitive and belongs with other settings); SQLite table (rejected — over-engineering for five scalar values).

---

## Decision 3: TdeeCalculator — Pure Java Service Class

**Decision**: Implement TDEE logic in a new `TdeeCalculator` class in the `service/` package. This class is pure Java (no Android imports) so it can be unit-tested without Robolectric.

**Rationale**: Isolation of formula logic from UI and storage follows Single Responsibility. It is the pattern already established by `NutritionCalculator` (pure Java, easily unit-tested). The calculator is stateless — it receives parameters and returns a result.

**Interface**:
```java
public class TdeeCalculator {
    public static int calculateTdee(String sex, int agYears, int weightLbs, int heightFeet, int heightInches, String activityLevel);
}
```

Returns 0 (invalid) if any parameter is out of range.

**Alternatives considered**: Inline calculation in SettingsActivity (rejected — violates Single Responsibility; not testable in isolation).

---

## Decision 4: Dashboard Display — Calorie Row Addition

**Decision**: Add a new "Daily Target" row to the existing dashboard calorie section. Show it only when TDEE > 0. In daily view only (not weekly).

**Rationale**: The dashboard already has rows for Total Calories, Fat Calories, Protein, and Fiber. Adding a "Daily Target" row is consistent with the existing pattern. Hiding it in weekly view avoids confusion since weekly TDEE would need a different calculation.

**Alternatives considered**: Replace the existing calories row with "consumed / target" on one line (rejected — the row pattern is established and separating the values is more readable); show target in a separate card (rejected — unnecessary UI complexity).

---

## Summary: New and Modified Files

### New source files
| File | Purpose |
|------|---------|
| `app/src/main/java/com/nutritrack/app/service/TdeeCalculator.java` | Pure Java formula service |
| `app/src/test/java/com/nutritrack/app/service/TdeeCalculatorTest.java` | Unit tests for calculator |

### Modified source files
| File | Change |
|------|--------|
| `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java` | Add Body Stats section and static get/save methods |
| `app/src/main/res/layout/activity_settings.xml` | Add Body Stats UI fields |
| `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` | Load and display TDEE target |
| `app/src/main/res/layout/activity_dashboard.xml` | Add Daily Target row |
| `app/src/main/res/values/strings.xml` | Add new string resources |
