package com.nutritrack.app.ui;

import android.content.Intent;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
public class CleanupConfirmActivityTest {

    @Test
    public void onCreate_runsOnCreateAndFinishesWithNoCredential() {
        // onCreate() fully runs (recycler setup, button wiring, loadCandidates call)
        // then loadCandidates() calls finish() because sharedCredential is null in tests
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), CleanupConfirmActivity.class);
        intent.putExtra(CleanupConfirmActivity.EXTRA_TAB_DELETE_COUNT, 3);
        try (ActivityScenario<CleanupConfirmActivity> scenario =
                     ActivityScenario.launch(intent)) {
            assertEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    @Test
    public void onCreate_runsWithDefaultTabCount() {
        try (ActivityScenario<CleanupConfirmActivity> scenario =
                     ActivityScenario.launch(CleanupConfirmActivity.class)) {
            assertEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }
}
