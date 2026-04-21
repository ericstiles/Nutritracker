package com.nutritrack.app.ui;

import com.nutritrack.app.model.MealCategory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FoodDetailActivityTest {

    @Test
    public void shouldPreSelectMealChipWhenExtraProvided_lunch() {
        MealCategory result = FoodDetailActivity.parseMealCategoryExtra("LUNCH");
        assertEquals(MealCategory.LUNCH, result);
    }

    @Test
    public void shouldPreSelectMealChipWhenExtraProvided_snack1() {
        MealCategory result = FoodDetailActivity.parseMealCategoryExtra("SNACK_1");
        assertEquals(MealCategory.SNACK_1, result);
    }

    @Test
    public void shouldPreSelectMealChipWhenExtraProvided_allValues() {
        assertEquals(MealCategory.BREAKFAST, FoodDetailActivity.parseMealCategoryExtra("BREAKFAST"));
        assertEquals(MealCategory.SNACK_1,   FoodDetailActivity.parseMealCategoryExtra("SNACK_1"));
        assertEquals(MealCategory.LUNCH,     FoodDetailActivity.parseMealCategoryExtra("LUNCH"));
        assertEquals(MealCategory.SNACK_2,   FoodDetailActivity.parseMealCategoryExtra("SNACK_2"));
        assertEquals(MealCategory.DINNER,    FoodDetailActivity.parseMealCategoryExtra("DINNER"));
        assertEquals(MealCategory.SNACK_3,   FoodDetailActivity.parseMealCategoryExtra("SNACK_3"));
    }

    @Test
    public void shouldReturnNullWhenExtraIsNull() {
        assertNull(FoodDetailActivity.parseMealCategoryExtra(null));
    }

    @Test
    public void shouldReturnNullWhenExtraIsInvalid() {
        assertNull(FoodDetailActivity.parseMealCategoryExtra("INVALID_MEAL"));
    }
}
