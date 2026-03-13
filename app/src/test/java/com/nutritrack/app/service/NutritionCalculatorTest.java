package com.nutritrack.app.service;

import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.NutritionPreview;

import org.junit.Test;

import static org.junit.Assert.*;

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
}
