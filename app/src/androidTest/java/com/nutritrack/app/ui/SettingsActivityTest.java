package com.nutritrack.app.ui;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.nutritrack.app.R;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Tests for SettingsActivity setup-guard mode (spec 019):
 * - Setup mode shows explanatory message (FR-003)
 * - Saving ID in setup mode navigates to dashboard (FR-004)
 * - Normal mode save still calls finish() (regression)
 */
@RunWith(AndroidJUnit4.class)
public class SettingsActivityTest {

    @Before
    public void clearSpreadsheetId() {
        // Ensure clean state — no saved Sheets ID before each test
        SettingsActivity.saveSpreadsheetId(
                ApplicationProvider.getApplicationContext(), "");
    }

    // --- 019: Setup mode message visibility ---

    @Test
    public void setupMode_showsSetupMessage() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(), SettingsActivity.class);
        intent.putExtra(SettingsActivity.EXTRA_FROM_SETUP, true);

        try (ActivityScenario<SettingsActivity> ignored =
                     ActivityScenario.launch(intent)) {
            onView(withId(R.id.textSetupMessage)).check(matches(isDisplayed()));
        }
    }

    @Ignore("Requires animations disabled in Developer Options — fails when Window/Transition/Animator scales are non-zero")
    @Test
    public void setupMode_sheetsIdSaved_activityFinishesAndIdPersisted() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(), SettingsActivity.class);
        intent.putExtra(SettingsActivity.EXTRA_FROM_SETUP, true);

        try (ActivityScenario<SettingsActivity> scenario =
                     ActivityScenario.launch(intent)) {
            onView(withId(R.id.editSpreadsheetId)).perform(replaceText("test-sheet-id-123"));
            onView(withId(R.id.btnSave)).perform(click());

            scenario.onActivity(activity -> {
                assertTrue("Activity must be finishing after save in setup mode",
                        activity.isFinishing());
                assertEquals("Sheets ID must be persisted",
                        "test-sheet-id-123",
                        SettingsActivity.getSpreadsheetId(activity));
            });
        }
    }

    // --- Regression: normal mode save behavior unchanged ---

    @Ignore("Requires animations disabled in Developer Options — fails when Window/Transition/Animator scales are non-zero")
    @Test
    public void normalMode_saveFinishesActivity() {
        try (ActivityScenario<SettingsActivity> scenario =
                     ActivityScenario.launch(SettingsActivity.class)) {
            onView(withId(R.id.editSpreadsheetId)).perform(replaceText("some-sheet-id"));
            onView(withId(R.id.btnSave)).perform(click());

            scenario.onActivity(activity ->
                    assertTrue("Normal save must call finish()", activity.isFinishing()));
        }
    }
}
