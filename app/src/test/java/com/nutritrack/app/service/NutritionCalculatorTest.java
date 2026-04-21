package com.nutritrack.app.service;

import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.NutritionPreview;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NutritionCalculatorTest {

    private final Food testFood = new Food(
            "Egg - Medium", 1.0, "Whole", 80, 50, 6, 0, 1);

    @Test
    public void shouldReturnBaseValuesForOneServing() {
        NutritionPreview result = NutritionCalculator.calculate(testFood, 1.0);

        assertEquals(80.0, result.getCalories(), 0.001);
        assertEquals(50.0, result.getFatCalories(), 0.001);
        assertEquals(6.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
        assertEquals(1.0, result.getCarbs(), 0.001);
    }

    @Test
    public void shouldDoubleValuesForTwoServings() {
        NutritionPreview result = NutritionCalculator.calculate(testFood, 2.0);

        assertEquals(160.0, result.getCalories(), 0.001);
        assertEquals(100.0, result.getFatCalories(), 0.001);
        assertEquals(12.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
        assertEquals(2.0, result.getCarbs(), 0.001);
    }

    @Test
    public void shouldHalveValuesForHalfServing() {
        NutritionPreview result = NutritionCalculator.calculate(testFood, 0.5);

        assertEquals(40.0, result.getCalories(), 0.001);
        assertEquals(25.0, result.getFatCalories(), 0.001);
        assertEquals(3.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
        assertEquals(0.5, result.getCarbs(), 0.001);
    }

    @Test
    public void shouldReturnQuarterValuesForQuarterServing() {
        NutritionPreview result = NutritionCalculator.calculate(testFood, 0.25);

        assertEquals(20.0, result.getCalories(), 0.001);
        assertEquals(12.5, result.getFatCalories(), 0.001);
        assertEquals(1.5, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
        assertEquals(0.25, result.getCarbs(), 0.001);
    }

    @Test
    public void shouldHandleFoodWithAllNutritionFields() {
        Food banana = new Food("Banana", 1.0, "Medium", 105, 3, 1.3, 3.1, 27);

        NutritionPreview result = NutritionCalculator.calculate(banana, 2.0);

        assertEquals(210.0, result.getCalories(), 0.001);
        assertEquals(6.0, result.getFatCalories(), 0.001);
        assertEquals(2.6, result.getProtein(), 0.001);
        assertEquals(6.2, result.getFiber(), 0.001);
        assertEquals(54.0, result.getCarbs(), 0.001);
    }

    // T001: standard percentage calculation
    @Test
    public void shouldCalculatePercentageOfCalories() {
        // 150g protein * 4 cal/g = 600 cal, 600/2000 = 30%
        assertEquals(30, NutritionCalculator.calculatePercentageOfCalories(150, 2000));
    }

    // T002: zero-calorie edge case
    @Test
    public void shouldReturnZeroPercentForZeroCalories() {
        assertEquals(0, NutritionCalculator.calculatePercentageOfCalories(150, 0));
    }

    // T003: rounding behavior
    @Test
    public void shouldRoundToNearestWholeNumber() {
        // 33g * 4 = 132 cal, 132/2000 = 6.6% → rounds to 7%
        assertEquals(7, NutritionCalculator.calculatePercentageOfCalories(33, 2000));
    }

    @Test
    public void shouldHandleSmallValues() {
        // 1g * 4 = 4 cal, 4/2000 = 0.2% → rounds to 0%
        assertEquals(0, NutritionCalculator.calculatePercentageOfCalories(1, 2000));
    }

    @Test
    public void shouldHandleHighPercentage() {
        // 500g * 4 = 2000 cal, 2000/1000 = 200%
        assertEquals(200, NutritionCalculator.calculatePercentageOfCalories(500, 1000));
    }

    // calculatePercentageOfGoal tests

    @Test
    public void shouldCalculatePercentageOfGoal_standard() {
        // 75g actual / 100g goal = 75%
        assertEquals(75, NutritionCalculator.calculatePercentageOfGoal(75, 100));
    }

    @Test
    public void shouldCalculatePercentageOfGoal_rounds() {
        // 10g actual / 30g goal = 33.33...% → rounds to 33
        assertEquals(33, NutritionCalculator.calculatePercentageOfGoal(10, 30));
    }

    @Test
    public void shouldCalculatePercentageOfGoal_overGoal() {
        // 120g actual / 100g goal = 120% (exceeding goal is allowed)
        assertEquals(120, NutritionCalculator.calculatePercentageOfGoal(120, 100));
    }

    @Test
    public void shouldCalculatePercentageOfGoal_zeroActual() {
        // 0g actual / 100g goal = 0%
        assertEquals(0, NutritionCalculator.calculatePercentageOfGoal(0, 100));
    }

    @Test
    public void shouldCalculatePercentageOfGoal_zeroGoalGuard() {
        // goal = 0 → return 0 (guard against division by zero)
        assertEquals(0, NutritionCalculator.calculatePercentageOfGoal(50, 0));
    }
}
