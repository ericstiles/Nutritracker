package com.nutritrack.app.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import java.util.UUID;

public class RestoreDetector {

    private static final String SETTINGS_PREFS = "nutritrack_settings";
    private static final String CREDENTIALS_PREFS = "nutritrack_credentials";
    private static final String KEY_INSTALL_UUID = "install_uuid";

    /**
     * Detects Android Auto Backup restores and shows a one-time informational Toast.
     *
     * Must be called on the main thread from DashboardActivity.onResume().
     */
    public static void checkAndNotify(Context context) {
        SharedPreferences settingsPrefs = context.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE);
        SharedPreferences credentialsPrefs = context.getSharedPreferences(CREDENTIALS_PREFS, Context.MODE_PRIVATE);

        String backedUpUuid = settingsPrefs.getString(KEY_INSTALL_UUID, null);
        String excludedUuid = credentialsPrefs.getString(KEY_INSTALL_UUID, null);

        if (backedUpUuid == null && excludedUuid == null) {
            // Fresh install: write matching UUIDs to both prefs
            String newUuid = UUID.randomUUID().toString();
            settingsPrefs.edit().putString(KEY_INSTALL_UUID, newUuid).apply();
            credentialsPrefs.edit().putString(KEY_INSTALL_UUID, newUuid).apply();
            return;
        }

        if (backedUpUuid != null && !backedUpUuid.equals(excludedUuid)) {
            // Restore detected: backed-up UUID present but credentials UUID absent or differs.
            // Sync UUID first so the notice never repeats, even if Toast fails (e.g., test env).
            credentialsPrefs.edit().putString(KEY_INSTALL_UUID, backedUpUuid).apply();
            try {
                Toast.makeText(context,
                        "Your data was restored from a recent backup — entries from the last 24 hours may not appear",
                        Toast.LENGTH_LONG).show();
            } catch (Exception ignored) {
                // Toast requires a real Android looper; swallow in test environments
            }
        }
        // UUIDs match: normal launch, no action
    }
}
