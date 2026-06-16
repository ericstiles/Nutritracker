package com.nutritrack.app.ui;

import android.view.View;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import com.nutritrack.app.R;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class DashboardActivityTest {

    @Test
    public void onCreate_activityDoesNotCrash() {
        try (ActivityScenario<DashboardActivity> scenario =
                     ActivityScenario.launch(DashboardActivity.class)) {
            assertNotEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    @Test
    public void onCreate_showsSetupScreenWhenNotSignedIn() {
        try (ActivityScenario<DashboardActivity> scenario =
                     ActivityScenario.launch(DashboardActivity.class)) {
            scenario.onActivity(activity -> {
                View signInBtn = activity.findViewById(R.id.btnSignIn);
                assertNotNull("Sign-in button must exist on setup screen", signInBtn);
                assertEquals(View.VISIBLE, signInBtn.getVisibility());
            });
        }
    }

    @Test
    public void onResume_registersWithoutCrash() {
        try (ActivityScenario<DashboardActivity> scenario =
                     ActivityScenario.launch(DashboardActivity.class)) {
            scenario.moveToState(Lifecycle.State.RESUMED);
            scenario.onActivity(activity -> assertFalse(activity.isFinishing()));
        }
    }

    @Test
    public void shouldFormatDateAsAbbreviatedMonthAndDay() {
        String result = DashboardActivity.formatDateForTitle(2026, 4, 18);
        assertEquals("Apr 18", result);
    }

    @Test
    public void shouldFormatSingleDigitDay() {
        String result = DashboardActivity.formatDateForTitle(2026, 1, 5);
        assertEquals("Jan 5", result);
    }

    @Test
    public void shouldFormatDecemberCorrectly() {
        String result = DashboardActivity.formatDateForTitle(2025, 12, 31);
        assertEquals("Dec 31", result);
    }

    @Test
    public void shouldFormatFirstOfMonth() {
        String result = DashboardActivity.formatDateForTitle(2026, 7, 1);
        assertEquals("Jul 1", result);
    }
}
