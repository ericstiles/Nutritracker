package com.nutritrack.app.pubsub;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.UUID;

public final class InstallationIdProvider {

    // nutritrack_runtime is excluded from cloud backup (see backup_rules.xml / data_extraction_rules.xml)
    // so the UUID is never restored from backup, preventing cross-device UUID collisions.
    private static final String PREFS_NAME = "nutritrack_runtime";
    private static final String KEY = "app_installation_id";

    private InstallationIdProvider() {}

    public static String getInstallationId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String existing = prefs.getString(KEY, null);
        if (existing != null) {
            return existing;
        }
        String newId = UUID.randomUUID().toString();
        prefs.edit().putString(KEY, newId).apply();
        return newId;
    }
}
