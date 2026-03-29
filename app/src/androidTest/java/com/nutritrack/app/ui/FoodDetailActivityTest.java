package com.nutritrack.app.ui;

import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.gson.Gson;
import com.nutritrack.app.R;
import com.nutritrack.app.model.Food;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import androidx.test.core.app.ActivityScenario;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;

@RunWith(AndroidJUnit4.class)
public class FoodDetailActivityTest {

    private static Intent createIntent() {
        Food food = new Food("Egg - Medium", 1.0, "Whole", 80, 50, 6, 0, 1);
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), FoodDetailActivity.class);
        intent.putExtra("food_json", new Gson().toJson(food));
        return intent;
    }

    private static Intent createIntentWithMeal(String meal) {
        Food food = new Food("Egg - Medium", 1.0, "Whole", 80, 50, 6, 0, 1);
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), FoodDetailActivity.class);
        intent.putExtra("food_json", new Gson().toJson(food));
        intent.putExtra("meal_category", meal);
        return intent;
    }

    @Rule
    public ActivityScenarioRule<FoodDetailActivity> activityRule =
            new ActivityScenarioRule<>(createIntent());

    // --- 021: Meal chip group visibility ---

    @Test
    public void mealSelectionGroup_isVisible_whenNoMealCategoryExtra() {
        onView(withId(R.id.mealSelectionGroup)).check(matches(isDisplayed()));
    }

    @Test
    public void mealSelectionGroup_isHidden_whenMealCategoryProvided() {
        try (ActivityScenario<FoodDetailActivity> scenario =
                     ActivityScenario.launch(createIntentWithMeal("BREAKFAST"))) {
            onView(withId(R.id.mealSelectionGroup)).check(matches(not(isDisplayed())));
        }
    }

    @Test
    public void shouldDisplayDefaultNutritionAtOneServing() {
        onView(withId(R.id.textCalories))
                .check(matches(withText("80.0")));
    }

    @Test
    public void shouldUpdateNutritionOnPlusButtonTap() {
        onView(withId(R.id.btnPlus)).perform(click());

        // After tap, serving = 1.25, calories = 80 * 1.25 = 100.0
        onView(withId(R.id.textCalories))
                .check(matches(withText("100.0")));
    }

    @Test
    public void shouldUpdateNutritionOnMinusButtonTap() {
        // Start at 1.0, tap + to 1.25, then - back to 1.0
        onView(withId(R.id.btnPlus)).perform(click());
        onView(withId(R.id.btnMinus)).perform(click());

        onView(withId(R.id.textCalories))
                .check(matches(withText("80.0")));
    }

    @Test
    public void shouldDisplayDefaultServingDescription() {
        // servingSize=1.0, multiplier=1.0 → "1.0 Whole per serving"
        onView(withId(R.id.textServingUnit))
                .check(matches(withText("1.0 Whole per serving")));
    }

    @Test
    public void shouldUpdateServingDescriptionOnPlusButtonTap() {
        onView(withId(R.id.btnPlus)).perform(click());

        // servingSize=1.0, multiplier=1.25 → 1.0 * 1.25 = 1.25
        onView(withId(R.id.textServingUnit))
                .check(matches(withText("1.25 Whole per serving")));
    }

    @Test
    public void shouldUpdateServingDescriptionOnMultiplePlusTaps() {
        // Tap + twice: 1.0 → 1.25 → 1.5
        onView(withId(R.id.btnPlus)).perform(click());
        onView(withId(R.id.btnPlus)).perform(click());

        // servingSize=1.0, multiplier=1.5 → 1.5
        onView(withId(R.id.textServingUnit))
                .check(matches(withText("1.5 Whole per serving")));
    }
}
