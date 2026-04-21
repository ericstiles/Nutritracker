package com.nutritrack.app.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FoodTest {

    @Test
    public void shouldCreateFoodWithAllFields() {
        Food food = new Food("Banana", 1.0, "Medium", 105, 3, 1.3, 3.1, 27);

        assertEquals("Banana", food.getName());
        assertEquals(1.0, food.getServingSize(), 0.001);
        assertEquals("Medium", food.getServingUnit());
        assertEquals(105, food.getCalories(), 0.001);
        assertEquals(3, food.getFatCalories(), 0.001);
        assertEquals(1.3, food.getProtein(), 0.001);
        assertEquals(3.1, food.getFiber(), 0.001);
        assertEquals(27, food.getCarbs(), 0.001);
    }

    @Test
    public void shouldReturnFoodNameFromToString() {
        Food food = new Food("Egg - Medium", 1.0, "Whole", 80, 50, 6, 0, 1);

        assertTrue(food.toString().contains("Egg - Medium"));
    }

    @Test
    public void shouldHandleZeroNutritionValues() {
        Food food = new Food("Water", 1.0, "Cup", 0, 0, 0, 0, 0);

        assertEquals(0, food.getCalories(), 0.001);
        assertEquals(0, food.getFatCalories(), 0.001);
        assertEquals(0, food.getProtein(), 0.001);
        assertEquals(0, food.getFiber(), 0.001);
        assertEquals(0, food.getCarbs(), 0.001);
    }

    @Test
    public void shouldCreateCustomFoodWithZeroNutrition() {
        // Custom foods entered via search bar have name only, defaults for everything else
        Food food = new Food("My Custom Meal", 1.0, "serving", 0, 0, 0, 0, 0);

        assertEquals("My Custom Meal", food.getName());
        assertEquals(1.0, food.getServingSize(), 0.001);
        assertEquals("serving", food.getServingUnit());
        assertEquals(0, food.getCalories(), 0.001);
        assertEquals(0, food.getFatCalories(), 0.001);
        assertEquals(0, food.getProtein(), 0.001);
        assertEquals(0, food.getFiber(), 0.001);
        assertEquals(0, food.getCarbs(), 0.001);
    }
}
