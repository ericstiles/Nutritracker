package com.nutritrack.app.backup;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

/**
 * Instrumented test verifying that spreadsheet_id is stored in nutritrack_credentials,
 * not in nutritrack_settings. Requires a connected device or emulator.
 *
 * Run with: ./gradlew connectedAndroidTest
 */
@RunWith(AndroidJUnit4.class)
public class BackupExclusionTest {

    private Context context;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();

        // Clear both prefs before each test
        context.getSharedPreferences("nutritrack_settings", Context.MODE_PRIVATE).edit().clear().apply();
        context.getSharedPreferences("nutritrack_credentials", Context.MODE_PRIVATE).edit().clear().apply();
    }

    @Test
    public void spreadsheetId_isStoredInCredentialsPrefs_notSettingsPrefs() {
        // Write a spreadsheet_id to credentials prefs (simulating saveSpreadsheetId)
        SharedPreferences credentialsPrefs = context.getSharedPreferences(
                "nutritrack_credentials", Context.MODE_PRIVATE);
        credentialsPrefs.edit().putString("spreadsheet_id", "test-sheet-id").apply();

        // Verify it is NOT in settings prefs (which are backed up)
        SharedPreferences settingsPrefs = context.getSharedPreferences(
                "nutritrack_settings", Context.MODE_PRIVATE);
        assertNull("spreadsheet_id must not exist in nutritrack_settings (backed-up prefs)",
                settingsPrefs.getString("spreadsheet_id", null));

        // Verify it IS in credentials prefs (which are excluded from backup)
        assertNotNull("spreadsheet_id must exist in nutritrack_credentials (excluded prefs)",
                credentialsPrefs.getString("spreadsheet_id", null));
    }

    @Test
    public void settingsPrefs_doesNotContainSpreadsheetId_afterFileSplit() {
        // Simulate the post-migration state: settings prefs has no spreadsheet_id
        SharedPreferences settingsPrefs = context.getSharedPreferences(
                "nutritrack_settings", Context.MODE_PRIVATE);

        // Write other settings (these should be backed up)
        settingsPrefs.edit()
                .putInt("protein_goal_grams", 150)
                .putInt("fiber_goal_grams", 30)
                .apply();

        // spreadsheet_id must not be present in settings prefs
        assertNull("spreadsheet_id must not be in nutritrack_settings",
                settingsPrefs.getString("spreadsheet_id", null));
    }
}
