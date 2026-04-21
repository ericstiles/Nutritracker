package com.nutritrack.app.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MealCategoryTest {

    @Test
    public void shouldHaveSixMealCategories() {
        assertEquals(6, MealCategory.values().length);
    }

    @Test
    public void shouldReturnCorrectDisplayLabels() {
        assertEquals("Breakfast", MealCategory.BREAKFAST.getDisplayLabel());
        assertEquals("Snack 1", MealCategory.SNACK_1.getDisplayLabel());
        assertEquals("Lunch", MealCategory.LUNCH.getDisplayLabel());
        assertEquals("Snack 2", MealCategory.SNACK_2.getDisplayLabel());
        assertEquals("Dinner", MealCategory.DINNER.getDisplayLabel());
        assertEquals("Snack 3", MealCategory.SNACK_3.getDisplayLabel());
    }

    @Test
    public void shouldFindCategoryByDisplayLabel() {
        assertEquals(MealCategory.BREAKFAST, MealCategory.fromDisplayLabel("Breakfast"));
        assertEquals(MealCategory.SNACK_1, MealCategory.fromDisplayLabel("Snack 1"));
        assertEquals(MealCategory.LUNCH, MealCategory.fromDisplayLabel("Lunch"));
        assertEquals(MealCategory.DINNER, MealCategory.fromDisplayLabel("Dinner"));
    }

    @Test
    public void shouldReturnNullForUnknownDisplayLabel() {
        assertNull(MealCategory.fromDisplayLabel("Brunch"));
    }
}
