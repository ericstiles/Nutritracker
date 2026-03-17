package com.nutritrack.app.model;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class NewFoodListEntryTest {

    // --- Construction and field access ---

    @Test
    public void shouldConstructWithAllFields() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Chicken Breast", "Protein", 4.0, "oz",
                120, 26, 1.5, 0.5, 0, 0, 0, 0, 70, 60, 300);

        assertEquals("Chicken Breast", entry.getName());
        assertEquals("Protein", entry.getCategory());
        assertEquals(4.0, entry.getServingSize(), 0.001);
        assertEquals("oz", entry.getMeasurement());
        assertEquals(120, entry.getCalories(), 0.001);
        assertEquals(26, entry.getProtein(), 0.001);
        assertEquals(1.5, entry.getTotalFat(), 0.001);
        assertEquals(0.5, entry.getSatFat(), 0.001);
        assertEquals(0, entry.getNetCarbs(), 0.001);
        assertEquals(0, entry.getCarbohydrates(), 0.001);
        assertEquals(0, entry.getFiber(), 0.001);
        assertEquals(0, entry.getSugar(), 0.001);
        assertEquals(70, entry.getCholesterol(), 0.001);
        assertEquals(60, entry.getSodium(), 0.001);
        assertEquals(300, entry.getPotassium(), 0.001);
    }

    // --- Fat calories auto-calculation ---

    @Test
    public void shouldAutoCalculateFatCaloriesFromTotalFat() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Butter", "Fat", 1.0, "tbsp",
                100, 0, 11.5, 7.3, 0, 0, 0, 0, 30, 90, 3);

        // Fat calories = totalFat × 9
        assertEquals(11.5 * 9, entry.getFatCalories(), 0.001);
    }

    @Test
    public void shouldReturnZeroFatCaloriesWhenZeroTotalFat() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Sugar", "Sweetener", 1.0, "tsp",
                16, 0, 0, 0, 4, 4, 0, 4, 0, 0, 0);

        assertEquals(0, entry.getFatCalories(), 0.001);
    }

    // --- toRowValues column order ---

    @Test
    public void shouldProduceCorrectColumnOrderInRowValues() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", 1.0, "Whole",
                80, 6, 5.5, 1.5, 0, 1, 0, 0, 186, 62, 63);

        List<Object> row = entry.toRowValues();

        assertEquals(16, row.size());
        assertEquals("Egg", row.get(0));           // A: Food Name
        assertEquals("Protein", row.get(1));        // B: Category
        assertEquals(1.0, row.get(2));              // C: Serving
        assertEquals("Whole", row.get(3));          // D: Measurement
        assertEquals(80.0, row.get(4));             // E: Calories
        assertEquals(5.5 * 9, (double) row.get(5), 0.001); // F: Fat Calories (auto)
        assertEquals(6.0, row.get(6));              // G: Protein
        assertEquals(5.5, row.get(7));              // H: Total Fat
        assertEquals(1.5, row.get(8));              // I: Sat Fat
        assertEquals(0.0, row.get(9));              // J: Net Carbs
        assertEquals(1.0, row.get(10));             // K: Carbohydrates
        assertEquals(0.0, row.get(11));             // L: Fiber
        assertEquals(0.0, row.get(12));             // M: Sugar
        assertEquals(186.0, row.get(13));           // N: Cholesterol
        assertEquals(62.0, row.get(14));            // O: Sodium
        assertEquals(63.0, row.get(15));            // P: Potassium
    }

    // --- Validation ---

    @Test
    public void shouldRejectEmptyName() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "", "Protein", 1.0, "Whole",
                0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

        assertNotNull(entry.validate());
    }

    @Test
    public void shouldRejectEmptyCategory() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "", 1.0, "Whole",
                0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

        assertNotNull(entry.validate());
    }

    @Test
    public void shouldRejectEmptyMeasurement() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", 1.0, "",
                0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

        assertNotNull(entry.validate());
    }

    @Test
    public void shouldRejectZeroServingSize() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", 0, "Whole",
                0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

        assertNotNull(entry.validate());
    }

    @Test
    public void shouldRejectNegativeServingSize() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", -1.0, "Whole",
                0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

        assertNotNull(entry.validate());
    }

    @Test
    public void shouldPassValidationWithAllRequiredFields() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", 1.0, "Whole",
                80, 6, 5.5, 1.5, 1, 1, 1, 1, 186, 62, 63);

        assertNull(entry.validate());
    }

    @Test
    public void shouldPassValidationWithZeroNutritionValues() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Water", "Beverage", 1.0, "cup",
                0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

        assertNull(entry.validate());
    }

    @Test
    public void shouldRejectNegativeCalories() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", 1.0, "Whole",
                -1, 6, 5.5, 1.5, 1, 1, 1, 1, 186, 62, 63);

        assertNotNull(entry.validate());
    }

    @Test
    public void shouldRejectNegativeProtein() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", 1.0, "Whole",
                80, -1, 5.5, 1.5, 1, 1, 1, 1, 186, 62, 63);

        assertNotNull(entry.validate());
    }

    @Test
    public void shouldRejectNegativeTotalFat() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", 1.0, "Whole",
                80, 6, -1, 1.5, 1, 1, 1, 1, 186, 62, 63);

        assertNotNull(entry.validate());
    }

    @Test
    public void shouldRejectNegativeSatFat() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", 1.0, "Whole",
                80, 6, 5.5, -1, 1, 1, 1, 1, 186, 62, 63);

        assertNotNull(entry.validate());
    }

    @Test
    public void shouldRejectNegativeNetCarbs() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", 1.0, "Whole",
                80, 6, 5.5, 1.5, -1, 1, 1, 1, 186, 62, 63);

        assertNotNull(entry.validate());
    }

    @Test
    public void shouldRejectNegativeCarbohydrates() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", 1.0, "Whole",
                80, 6, 5.5, 1.5, 1, -1, 1, 1, 186, 62, 63);

        assertNotNull(entry.validate());
    }

    @Test
    public void shouldRejectNegativeFiber() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", 1.0, "Whole",
                80, 6, 5.5, 1.5, 1, 1, -1, 1, 186, 62, 63);

        assertNotNull(entry.validate());
    }

    @Test
    public void shouldRejectNegativeSugar() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", 1.0, "Whole",
                80, 6, 5.5, 1.5, 1, 1, 1, -1, 186, 62, 63);

        assertNotNull(entry.validate());
    }

    @Test
    public void shouldRejectNegativeCholesterol() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", 1.0, "Whole",
                80, 6, 5.5, 1.5, 1, 1, 1, 1, -1, 62, 63);

        assertNotNull(entry.validate());
    }

    @Test
    public void shouldRejectNegativeSodium() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", 1.0, "Whole",
                80, 6, 5.5, 1.5, 1, 1, 1, 1, 186, -1, 63);

        assertNotNull(entry.validate());
    }

    @Test
    public void shouldRejectNegativePotassium() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Egg", "Protein", 1.0, "Whole",
                80, 6, 5.5, 1.5, 1, 1, 1, 1, 186, 62, -1);

        assertNotNull(entry.validate());
    }
}
