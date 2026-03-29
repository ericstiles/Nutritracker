package com.nutritrack.app.ui;

import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.gson.Gson;
import com.nutritrack.app.R;
import com.nutritrack.app.model.Food;

import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import static org.hamcrest.Matchers.not;

@RunWith(AndroidJUnit4.class)
public class FoodDetailActivityInsertTest {

    private static Intent createIntent() {
        Food food = new Food("Egg - Medium", 1.0, "Whole", 80, 50, 6, 0, 1);
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), FoodDetailActivity.class);
        intent.putExtra("food_json", new Gson().toJson(food));
        return intent;
    }

    @Rule
    public ActivityScenarioRule<FoodDetailActivity> activityRule =
            new ActivityScenarioRule<>(createIntent());

    @Ignore("Requires Google Sign-In: without a credential the button re-enables synchronously before assertion runs")
    @Test
    public void insertButton_shouldBeDisabledAfterTap() {
        // Select a meal category first
        onView(withId(R.id.chipBreakfast)).perform(click());

        // Tap insert
        onView(withId(R.id.btnInsert)).perform(click());

        // Button should be disabled to prevent duplicate insert
        onView(withId(R.id.btnInsert)).check(matches(not(isEnabled())));
    }
}
