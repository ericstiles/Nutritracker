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
public class EditEntriesActivityTest {

    @Test
    public void onCreate_finishesWithNoDate() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), EditEntriesActivity.class);
        try (ActivityScenario<EditEntriesActivity> scenario =
                     ActivityScenario.launch(intent)) {
            assertEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    @Test
    public void onCreate_launchesWithDate() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), EditEntriesActivity.class);
        intent.putExtra(EditEntriesActivity.EXTRA_DATE, "2026-06-16");
        try (ActivityScenario<EditEntriesActivity> scenario =
                     ActivityScenario.launch(intent)) {
            assertNotEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }
}
