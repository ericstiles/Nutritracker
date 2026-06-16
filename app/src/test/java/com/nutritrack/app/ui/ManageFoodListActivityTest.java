package com.nutritrack.app.ui;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import static org.junit.Assert.assertNotEquals;

@RunWith(RobolectricTestRunner.class)
public class ManageFoodListActivityTest {

    @Test
    public void onCreate_launchesWithoutCrash() {
        try (ActivityScenario<ManageFoodListActivity> scenario =
                     ActivityScenario.launch(ManageFoodListActivity.class)) {
            assertNotEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    @Test
    public void onResume_doesNotCrash() {
        try (ActivityScenario<ManageFoodListActivity> scenario =
                     ActivityScenario.launch(ManageFoodListActivity.class)) {
            scenario.moveToState(Lifecycle.State.RESUMED);
            assertNotEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }
}
