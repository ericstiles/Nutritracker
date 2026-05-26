package com.nutritrack.app.util;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class RestoreDetectorTest {

    private Context mockContext;
    private FakeSharedPreferences settingsPrefs;
    private FakeSharedPreferences credentialsPrefs;

    @Before
    public void setUp() {
        mockContext = mock(Context.class);
        settingsPrefs = new FakeSharedPreferences();
        credentialsPrefs = new FakeSharedPreferences();

        when(mockContext.getSharedPreferences(eq("nutritrack_settings"), anyInt()))
                .thenReturn(settingsPrefs);
        when(mockContext.getSharedPreferences(eq("nutritrack_credentials"), anyInt()))
                .thenReturn(credentialsPrefs);
    }

    @Test
    public void freshInstall_writesMatchingUuids() {
        // Both UUIDs absent on fresh install
        RestoreDetector.checkAndNotify(mockContext);

        String settingsUuid = settingsPrefs.getString("install_uuid", null);
        String credentialsUuid = credentialsPrefs.getString("install_uuid", null);

        assertNotNull("settings UUID must be written on fresh install", settingsUuid);
        assertNotNull("credentials UUID must be written on fresh install", credentialsUuid);
        assertEquals("UUIDs must match on fresh install", settingsUuid, credentialsUuid);
    }

    @Test
    public void normalLaunch_noNotice() {
        // UUIDs match — normal launch, no action needed
        settingsPrefs.putString("install_uuid", "test-uuid-abc");
        credentialsPrefs.putString("install_uuid", "test-uuid-abc");

        RestoreDetector.checkAndNotify(mockContext);

        // Prefs should remain unchanged
        assertEquals("test-uuid-abc", settingsPrefs.getString("install_uuid", null));
        assertEquals("test-uuid-abc", credentialsPrefs.getString("install_uuid", null));
    }

    @Test
    public void restoreDetected_credentialsUuidAbsent_syncsUuid() {
        // Restore: backed-up UUID present, credentials UUID absent
        settingsPrefs.putString("install_uuid", "backed-up-uuid");
        // credentialsPrefs has no install_uuid key

        RestoreDetector.checkAndNotify(mockContext);

        // Credentials UUID must be synced to backed-up UUID
        assertEquals("backed-up-uuid", credentialsPrefs.getString("install_uuid", null));
    }

    @Test
    public void restoreDetected_uuidMismatch_syncsUuid() {
        // Restore: UUIDs differ between backed-up and credentials prefs
        settingsPrefs.putString("install_uuid", "backed-up-uuid");
        credentialsPrefs.putString("install_uuid", "old-device-uuid");

        RestoreDetector.checkAndNotify(mockContext);

        // Credentials UUID must be updated to match backed-up UUID
        assertEquals("backed-up-uuid", credentialsPrefs.getString("install_uuid", null));
    }

    @Test
    public void afterRestore_subsequentLaunch_noNotice() {
        // Post-restore state: UUIDs now match after prior sync
        settingsPrefs.putString("install_uuid", "backed-up-uuid");
        credentialsPrefs.putString("install_uuid", "backed-up-uuid");

        RestoreDetector.checkAndNotify(mockContext);

        // No change — UUIDs remain equal
        assertEquals("backed-up-uuid", settingsPrefs.getString("install_uuid", null));
        assertEquals("backed-up-uuid", credentialsPrefs.getString("install_uuid", null));
    }

    /** In-memory SharedPreferences stub — avoids Android framework dependency in unit tests. */
    private static class FakeSharedPreferences implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();

        public void putString(String key, String value) {
            data.put(key, value);
        }

        @Override
        public String getString(String key, String defValue) {
            Object val = data.get(key);
            return val instanceof String ? (String) val : defValue;
        }

        @Override
        public SharedPreferences.Editor edit() {
            return new FakeEditor();
        }

        @Override public Map<String, ?> getAll() { return data; }
        @Override public boolean contains(String key) { return data.containsKey(key); }
        @Override public int getInt(String key, int defValue) { Object v = data.get(key); return v instanceof Integer ? (Integer) v : defValue; }
        @Override public long getLong(String key, long defValue) { Object v = data.get(key); return v instanceof Long ? (Long) v : defValue; }
        @Override public float getFloat(String key, float defValue) { Object v = data.get(key); return v instanceof Float ? (Float) v : defValue; }
        @Override public boolean getBoolean(String key, boolean defValue) { Object v = data.get(key); return v instanceof Boolean ? (Boolean) v : defValue; }
        @Override public java.util.Set<String> getStringSet(String key, java.util.Set<String> defValues) { return defValues; }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {}

        private class FakeEditor implements SharedPreferences.Editor {
            private final Map<String, Object> pending = new HashMap<>();

            @Override
            public SharedPreferences.Editor putString(String key, String value) {
                pending.put(key, value);
                return this;
            }

            @Override
            public void apply() {
                data.putAll(pending);
            }

            @Override
            public boolean commit() {
                data.putAll(pending);
                return true;
            }

            @Override public SharedPreferences.Editor putStringSet(String key, java.util.Set<String> values) { pending.put(key, values); return this; }
            @Override public SharedPreferences.Editor putInt(String key, int value) { pending.put(key, value); return this; }
            @Override public SharedPreferences.Editor putLong(String key, long value) { pending.put(key, value); return this; }
            @Override public SharedPreferences.Editor putFloat(String key, float value) { pending.put(key, value); return this; }
            @Override public SharedPreferences.Editor putBoolean(String key, boolean value) { pending.put(key, value); return this; }
            @Override public SharedPreferences.Editor remove(String key) { pending.remove(key); return this; }
            @Override public SharedPreferences.Editor clear() { pending.clear(); return this; }
        }
    }
}
