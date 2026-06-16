package com.nutritrack.app.ui;

import android.content.Intent;
import android.view.View;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;

import com.nutritrack.app.R;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

@RunWith(RobolectricTestRunner.class)
public class MealDetailActivityTest {

    @Test
    public void onCreate_finishesImmediatelyWithNoExtras() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), MealDetailActivity.class);
        try (ActivityScenario<MealDetailActivity> scenario =
                     ActivityScenario.launch(intent)) {
            // Activity calls finish() in onCreate when extras are missing — state will be DESTROYED
            assertEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    @Test
    public void onCreate_doesNotFinishWithValidExtras() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), MealDetailActivity.class);
        intent.putExtra(MealDetailActivity.EXTRA_DATE, "2099-01-01");
        intent.putExtra(MealDetailActivity.EXTRA_MEAL_CATEGORY, "BREAKFAST");
        try (ActivityScenario<MealDetailActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> assertFalse(activity.isFinishing()));
        }
    }

    @Test
    public void onCreate_showsLoadingIndicatorOnLaunch() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), MealDetailActivity.class);
        intent.putExtra(MealDetailActivity.EXTRA_DATE, "2099-01-01");
        intent.putExtra(MealDetailActivity.EXTRA_MEAL_CATEGORY, "BREAKFAST");
        try (ActivityScenario<MealDetailActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                View loading = activity.findViewById(R.id.textLoadingMealTotals);
                assertNotNull("Loading indicator view must exist", loading);
            });
        }
    }
}
