# Quickstart: Protein & Fiber Percentage on Daily Total

**Feature**: 004-macro-percentages | **Date**: 2026-03-18

## Prerequisites

- Android Studio with Java 11 build tooling
- Existing NutriTrack app running with logged food entries

## Files to Modify

1. **NutritionCalculator.java** — Add `calculatePercentageOfCalories(int grams, int totalCalories)` method
2. **DashboardActivity.java** — Update `displayDailyTotals()` to format protein and fiber as "Xg (Y%)"
3. **NutritionCalculatorTest.java** — Add tests for percentage calculation

## Build & Test

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Run specific test class
./gradlew testDebugUnitTest --tests "com.nutritrack.app.service.NutritionCalculatorTest"

# Build and deploy
./gradlew installDebug
```

## Suggested Implementation Order

1. Add `calculatePercentageOfCalories()` to `NutritionCalculator` + tests (TDD)
2. Update `DashboardActivity` display formatting for protein
3. Update `DashboardActivity` display formatting for fiber
4. Test zero-calorie edge case
5. Verify layout fits the longer text strings
