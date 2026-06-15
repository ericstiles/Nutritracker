package com.nutritrack.app.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class FoodEntryTest {

    @Test
    public void constructorWithNutritionSnapshot_exposesAllTwelvePerServingGetters() {
        FoodEntry entry = new FoodEntry(
                "Greek Yogurt", 1.0, MealCategory.BREAKFAST,
                100.0, 10.0, 17.0,
                1.0, 0.5, 7.0,
                6.0, 1.0, 5.0,
                12.0, 60.0, 200.0);

        assertEquals(100.0, entry.getCaloriesPerServing(), 0.001);
        assertEquals(10.0, entry.getFatCaloriesPerServing(), 0.001);
        assertEquals(17.0, entry.getProteinPerServing(), 0.001);
        assertEquals(1.0, entry.getTotalFatPerServing(), 0.001);
        assertEquals(0.5, entry.getSatFatPerServing(), 0.001);
        assertEquals(7.0, entry.getCarbohydratesPerServing(), 0.001);
        assertEquals(6.0, entry.getNetCarbsPerServing(), 0.001);
        assertEquals(1.0, entry.getFiberPerServing(), 0.001);
        assertEquals(5.0, entry.getSugarPerServing(), 0.001);
        assertEquals(12.0, entry.getCholesterolPerServing(), 0.001);
        assertEquals(60.0, entry.getSodiumPerServing(), 0.001);
        assertEquals(200.0, entry.getPotassiumPerServing(), 0.001);
    }

    @Test
    public void threeArgConstructor_defaultsNutritionToZero() {
        FoodEntry entry = new FoodEntry("Apple", 1.0, MealCategory.LUNCH);

        assertEquals(0.0, entry.getCaloriesPerServing(), 0.001);
        assertEquals(0.0, entry.getPotassiumPerServing(), 0.001);
    }
}
