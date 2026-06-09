package com.nutritrack.app.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.nutritrack.app.ui.SettingsActivity;

public class RestoreDetector {

    private RestoreDetector() {}

    private static final String RUNTIME_PREFS = "nutritrack_runtime";
    private static final String KEY_RESTORE_ACK = "restore_ack";

    public static boolean shouldShowRestoreToast(Context context) {
        SharedPreferences runtime = context.getSharedPreferences(RUNTIME_PREFS, Context.MODE_PRIVATE);
        if (runtime.getBoolean(KEY_RESTORE_ACK, false)) {
            return false;
        }
        runtime.edit().putBoolean(KEY_RESTORE_ACK, true).apply();
        return hasRestoredSettings(context);
    }

    private static boolean hasRestoredSettings(Context context) {
        String spreadsheetId = SettingsActivity.getSpreadsheetId(context);
        if (spreadsheetId != null && !spreadsheetId.isEmpty()) {
            return true;
        }
        return SettingsActivity.getBodyWeightLbs(context) > 0;
    }
}
