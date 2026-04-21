package com.nutritrack.app.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SheetEntryTest {

    @Test
    public void shouldCreateSheetEntryWithAllFields() {
        SheetEntry entry = new SheetEntry("Banana", 2.0, MealCategory.BREAKFAST, 5);

        assertEquals("Banana", entry.getFoodName());
        assertEquals(2.0, entry.getServingCount(), 0.001);
        assertEquals(MealCategory.BREAKFAST, entry.getMealCategory());
        assertEquals(5, entry.getRowIndex());
    }

    @Test
    public void shouldReturnCorrectGetterValues() {
        SheetEntry entry = new SheetEntry("Egg - Medium", 1.5, MealCategory.LUNCH, 12);

        assertEquals("Egg - Medium", entry.getFoodName());
        assertEquals(1.5, entry.getServingCount(), 0.001);
        assertEquals(MealCategory.LUNCH, entry.getMealCategory());
        assertEquals(12, entry.getRowIndex());
    }

    @Test
    public void shouldHandleFractionalServingCount() {
        SheetEntry entry = new SheetEntry("Rice", 0.25, MealCategory.DINNER, 20);

        assertEquals(0.25, entry.getServingCount(), 0.001);
    }

    @Test
    public void shouldHandleAllMealCategories() {
        SheetEntry breakfast = new SheetEntry("Food", 1.0, MealCategory.BREAKFAST, 0);
        SheetEntry snack1 = new SheetEntry("Food", 1.0, MealCategory.SNACK_1, 1);
        SheetEntry lunch = new SheetEntry("Food", 1.0, MealCategory.LUNCH, 2);
        SheetEntry snack2 = new SheetEntry("Food", 1.0, MealCategory.SNACK_2, 3);
        SheetEntry dinner = new SheetEntry("Food", 1.0, MealCategory.DINNER, 4);
        SheetEntry snack3 = new SheetEntry("Food", 1.0, MealCategory.SNACK_3, 5);

        assertEquals(MealCategory.BREAKFAST, breakfast.getMealCategory());
        assertEquals(MealCategory.SNACK_1, snack1.getMealCategory());
        assertEquals(MealCategory.LUNCH, lunch.getMealCategory());
        assertEquals(MealCategory.SNACK_2, snack2.getMealCategory());
        assertEquals(MealCategory.DINNER, dinner.getMealCategory());
        assertEquals(MealCategory.SNACK_3, snack3.getMealCategory());
    }

    @Test
    public void shouldReturnDescriptiveToString() {
        SheetEntry entry = new SheetEntry("Banana", 2.0, MealCategory.BREAKFAST, 5);

        String str = entry.toString();
        assertTrue(str.contains("Banana"));
        assertTrue(str.contains("BREAKFAST"));
    }
}
