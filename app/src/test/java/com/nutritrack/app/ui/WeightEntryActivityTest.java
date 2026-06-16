package com.nutritrack.app.ui;

import android.content.Intent;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

@RunWith(RobolectricTestRunner.class)
public class WeightEntryActivityTest {

    @Test
    public void onCreate_launchesWithDate() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightEntryActivity.class);
        intent.putExtra(WeightEntryActivity.EXTRA_DATE, "2026-06-16");
        try (ActivityScenario<WeightEntryActivity> scenario =
                     ActivityScenario.launch(intent)) {
            assertNotEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    @Test
    public void onCreate_launchesWithNoDate() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightEntryActivity.class);
        try (ActivityScenario<WeightEntryActivity> scenario =
                     ActivityScenario.launch(intent)) {
            // No EXTRA_DATE supplied — activity handles null date gracefully
            assertNotEquals(Lifecycle.State.CREATED, scenario.getState());
        }
    }
}
