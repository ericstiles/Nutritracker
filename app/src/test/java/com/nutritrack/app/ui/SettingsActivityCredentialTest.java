package com.nutritrack.app.ui;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SettingsActivityCredentialTest {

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
    public void getSpreadsheetId_readsFromCredentialsPrefs() {
        credentialsPrefs.putString("spreadsheet_id", "my-sheet-id");

        String result = SettingsActivity.getSpreadsheetId(mockContext);

        assertEquals("my-sheet-id", result);
    }

    @Test
    public void getSpreadsheetId_returnsNullWhenAbsent() {
        // credentialsPrefs has no spreadsheet_id

        String result = SettingsActivity.getSpreadsheetId(mockContext);

        assertNull(result);
    }

    @Test
    public void saveSpreadsheetId_writesToCredentialsPrefs() {
        SettingsActivity.saveSpreadsheetId(mockContext, "new-sheet-id");

        assertEquals("new-sheet-id", credentialsPrefs.getString("spreadsheet_id", null));
    }

    @Test
    public void saveSpreadsheetId_doesNotWriteToSettingsPrefs() {
        SettingsActivity.saveSpreadsheetId(mockContext, "new-sheet-id");

        assertNull("spreadsheet_id must not be in nutritrack_settings",
                settingsPrefs.getString("spreadsheet_id", null));
    }

    @Test
    public void proteinGoal_remainsInSettingsPrefs() {
        SettingsActivity.saveProteinGoal(mockContext, 150);

        assertEquals(150, settingsPrefs.getInt("protein_goal_grams", 0));
    }

    @Test
    public void fiberGoal_remainsInSettingsPrefs() {
        SettingsActivity.saveFiberGoal(mockContext, 35);

        assertEquals(35, settingsPrefs.getInt("fiber_goal_grams", 0));
    }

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
        public int getInt(String key, int defValue) {
            Object val = data.get(key);
            return val instanceof Integer ? (Integer) val : defValue;
        }

        @Override
        public SharedPreferences.Editor edit() {
            return new FakeEditor();
        }

        @Override public Map<String, ?> getAll() { return data; }
        @Override public boolean contains(String key) { return data.containsKey(key); }
        @Override public long getLong(String key, long defValue) { Object v = data.get(key); return v instanceof Long ? (Long) v : defValue; }
        @Override public float getFloat(String key, float defValue) { Object v = data.get(key); return v instanceof Float ? (Float) v : defValue; }
        @Override public boolean getBoolean(String key, boolean defValue) { Object v = data.get(key); return v instanceof Boolean ? (Boolean) v : defValue; }
        @Override public java.util.Set<String> getStringSet(String key, java.util.Set<String> defValues) { return defValues; }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {}

        private class FakeEditor implements SharedPreferences.Editor {
            private final Map<String, Object> pending = new HashMap<>();

            @Override public SharedPreferences.Editor putString(String key, String value) { pending.put(key, value); return this; }
            @Override public SharedPreferences.Editor putStringSet(String key, java.util.Set<String> values) { pending.put(key, values); return this; }
            @Override public SharedPreferences.Editor putInt(String key, int value) { pending.put(key, value); return this; }
            @Override public SharedPreferences.Editor putLong(String key, long value) { pending.put(key, value); return this; }
            @Override public SharedPreferences.Editor putFloat(String key, float value) { pending.put(key, value); return this; }
            @Override public SharedPreferences.Editor putBoolean(String key, boolean value) { pending.put(key, value); return this; }
            @Override public SharedPreferences.Editor remove(String key) { data.remove(key); return this; }
            @Override public SharedPreferences.Editor clear() { data.clear(); return this; }
            @Override public boolean commit() { data.putAll(pending); return true; }
            @Override public void apply() { data.putAll(pending); }
        }
    }
}
