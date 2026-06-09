package com.nutritrack.app.util;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class RestoreDetectorTest {

    @Mock private Context context;
    @Mock private SharedPreferences runtimePrefs;
    @Mock private SharedPreferences settingsPrefs;
    @Mock private SharedPreferences.Editor editor;

    @Before
    public void setUp() {
        when(context.getSharedPreferences(eq("nutritrack_runtime"), anyInt())).thenReturn(runtimePrefs);
        when(runtimePrefs.edit()).thenReturn(editor);
        when(editor.putBoolean(anyString(), anyBoolean())).thenReturn(editor);
    }

    private void stubSettingsPrefs() {
        when(context.getSharedPreferences(eq("nutritrack_settings"), anyInt())).thenReturn(settingsPrefs);
    }

    @Test
    public void freshInstall_noSettingsSet_doesNotShowToast() {
        stubSettingsPrefs();
        when(runtimePrefs.getBoolean(eq("restore_ack"), eq(false))).thenReturn(false);
        when(settingsPrefs.getString(eq("spreadsheet_id"), eq(null))).thenReturn(null);
        when(settingsPrefs.getInt(eq("body_weight_lbs"), eq(0))).thenReturn(0);

        boolean result = RestoreDetector.shouldShowRestoreToast(context);

        assertFalse(result);
    }

    @Test
    public void firstLaunchAfterRestore_settingsPresent_showsToast() {
        stubSettingsPrefs();
        when(runtimePrefs.getBoolean(eq("restore_ack"), eq(false))).thenReturn(false);
        when(settingsPrefs.getString(eq("spreadsheet_id"), eq(null))).thenReturn("abc123");

        boolean result = RestoreDetector.shouldShowRestoreToast(context);

        assertTrue(result);
    }

    @Test
    public void firstLaunchAfterRestore_onlyWeightSet_showsToast() {
        stubSettingsPrefs();
        when(runtimePrefs.getBoolean(eq("restore_ack"), eq(false))).thenReturn(false);
        when(settingsPrefs.getString(eq("spreadsheet_id"), eq(null))).thenReturn(null);
        when(settingsPrefs.getInt(eq("body_weight_lbs"), eq(0))).thenReturn(150);

        boolean result = RestoreDetector.shouldShowRestoreToast(context);

        assertTrue(result);
    }

    @Test
    public void subsequentLaunch_restoreAckAlreadySet_doesNotShowToast() {
        when(runtimePrefs.getBoolean(eq("restore_ack"), eq(false))).thenReturn(true);

        boolean result = RestoreDetector.shouldShowRestoreToast(context);

        assertFalse(result);
        verify(context, never()).getSharedPreferences(eq("nutritrack_settings"), anyInt());
    }

    @Test
    public void restoreAck_isWrittenAfterFirstCheck() {
        stubSettingsPrefs();
        when(runtimePrefs.getBoolean(eq("restore_ack"), eq(false))).thenReturn(false);
        when(settingsPrefs.getString(eq("spreadsheet_id"), eq(null))).thenReturn("abc123");

        RestoreDetector.shouldShowRestoreToast(context);

        verify(editor).putBoolean("restore_ack", true);
        verify(editor).apply();
    }
}
