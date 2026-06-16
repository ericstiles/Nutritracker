package com.nutritrack.app.ui;

import android.content.Intent;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;

import com.nutritrack.app.model.MealCategory;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class FoodDetailActivityTest {

    @Test
    public void onCreate_launchesWithoutCrash() {
        // Minimal Food JSON matching com.nutritrack.app.model.Food Gson serialization
        String foodJson = "{\"name\":\"Apple\",\"servingSize\":1.0,\"servingUnit\":\"medium\","
                + "\"calories\":95.0,\"fatCalories\":2.0,\"protein\":0.5,\"fiber\":4.0,"
                + "\"carbs\":25.0,\"totalFat\":0.3,\"satFat\":0.1,\"carbohydrates\":25.0,"
                + "\"sugar\":19.0,\"cholesterol\":0.0,\"sodium\":2.0,\"potassium\":195.0,"
                + "\"defaultServings\":1.0,\"isRecipe\":false}";
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), FoodDetailActivity.class);
        intent.putExtra("food_json", foodJson);
        intent.putExtra("meal_category", "BREAKFAST");
        try (ActivityScenario<FoodDetailActivity> scenario =
                     ActivityScenario.launch(intent)) {
            assertNotEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }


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
