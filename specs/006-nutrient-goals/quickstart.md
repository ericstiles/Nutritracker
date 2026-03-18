# Quickstart: Nutrient Goals & Display Polish

**Feature**: 006-nutrient-goals | **Date**: 2026-03-18

## What This Feature Does

Adds configurable daily protein and fiber goals to the Settings screen. Once set, the dashboard shows protein and fiber percentages relative to those goals (e.g., "75g (50%)") instead of as a share of total calories. Weekly view averages are rounded to whole numbers, and the nutrition card is repositioned to the top of the dashboard.

## Touch Points

### 1. NutritionCalculator.java

**Add one method**:

```java
public int calculatePercentageOfGoal(int actual, int goal) {
    if (goal <= 0) return 0;
    return (int) Math.round((actual * 100.0) / goal);
}
```

### 2. SettingsActivity.java

**Add two preference keys and helpers** (follow the existing `retention_days` pattern):

```java
private static final String KEY_PROTEIN_GOAL = "protein_goal_grams";
private static final String KEY_FIBER_GOAL = "fiber_goal_grams";
private static final int DEFAULT_PROTEIN_GOAL = 100;
private static final int DEFAULT_FIBER_GOAL = 30;

public static int getProteinGoal(Context context) { ... }
public static void saveProteinGoal(Context context, int grams) { ... }
public static int getFiberGoal(Context context) { ... }
public static void saveFiberGoal(Context context, int grams) { ... }
```

**Validation**: reject values < 1 with an error message (same UX as retention days validation).

### 3. activity_settings.xml

Add two `TextInputEditText` fields (number input type) for protein goal and fiber goal, below the existing retention days field.

### 4. DashboardActivity.java — daily view

Replace calorie-based percentage calls for protein and fiber with goal-based calls:

```java
int proteinGoal = SettingsActivity.getProteinGoal(this);
int fiberGoal = SettingsActivity.getFiberGoal(this);
int proteinPct = nutritionCalculator.calculatePercentageOfGoal(totals.getProtein(), proteinGoal);
int fiberPct   = nutritionCalculator.calculatePercentageOfGoal(totals.getFiber(), fiberGoal);
```

### 5. DashboardActivity.java — weekly view

Wrap average values in `Math.round()` before passing to `formatValue()`:

```java
textCalories.setText(formatValue(Math.round(summary.getAvgCalories())) + "/day");
```

### 6. activity_dashboard.xml

Move the `<View android:layout_weight="1" />` spacer from its current position (between the nutrition card and the date selector) to below the date selector row — so free space falls between navigation and the action buttons.

## Test Coverage

**NutritionCalculatorTest.java** — add tests for `calculatePercentageOfGoal`:
- 75 actual / 100 goal → 75
- 10 actual / 30 goal → 33 (rounds)
- 120 actual / 100 goal → 120 (over 100% allowed)
- 0 actual / 100 goal → 0
- any actual / 0 goal → 0 (guard)

## Acceptance Check

| Scenario | Expected |
|----------|----------|
| Set protein goal 150g, log 75g | Dashboard shows "75g (50%)" |
| No goal configured | Defaults: protein 100g, fiber 30g |
| Log 0g protein | Dashboard shows "0g (0%)" |
| Log 10g fiber with 30g goal | Dashboard shows "10g (33%)" |
| Weekly view, 7 days, 14150 cal total | Average shows "2021/day" |
| Nutrition card visible at top | No spacer above card |
