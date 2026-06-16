package com.nutritrack.app.ui;

import android.content.Intent;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class EditEntryActivityServingsTest {

    @Test
    public void onCreate_launchesWithValidExtras() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), EditEntryActivity.class);
        intent.putExtra(EditEntryActivity.EXTRA_DATE, "2026-06-16");
        intent.putExtra(EditEntryActivity.EXTRA_FOOD_NAME, "Apple");
        intent.putExtra(EditEntryActivity.EXTRA_SERVING_COUNT, 2.5);
        intent.putExtra(EditEntryActivity.EXTRA_MEAL_CATEGORY, "BREAKFAST");
        intent.putExtra(EditEntryActivity.EXTRA_ROW_INDEX, 3);
        try (ActivityScenario<EditEntryActivity> scenario =
                     ActivityScenario.launch(intent)) {
            assertNotEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }


    // SC-E: stepper sets EditText to "1.25" → parseServings reads it correctly (regression)
    @Test
    public void stepperServingsAreSavedOnEdit() {
        double result = EditEntryActivity.parseServings("1.25");
        assertEquals(1.25, result, 0.001);
    }

    // SC-F: user types "3.0" directly → parseServings returns 3.0
    @Test
    public void typedServingsAreSavedOnEdit() {
        double result = EditEntryActivity.parseServings("3.0");
        assertEquals(3.0, result, 0.001);
    }

    // SC-G: typed value of 0.0 → IllegalArgumentException (below minimum)
    @Test(expected = IllegalArgumentException.class)
    public void typedValueBelowMinimumShowsErrorOnEdit() {
        EditEntryActivity.parseServings("0.0");
    }
}
