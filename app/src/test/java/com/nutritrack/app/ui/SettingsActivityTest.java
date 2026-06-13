package com.nutritrack.app.ui;

import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class SettingsActivityTest {

    @Test
    public void isPubSubEnabled_returnsTrueByDefault() {
        Context ctx = RuntimeEnvironment.getApplication();
        assertTrue(SettingsActivity.isPubSubEnabled(ctx));
    }

    @Test
    public void setPubSubEnabled_false_thenGetReturnsFalse() {
        Context ctx = RuntimeEnvironment.getApplication();
        SettingsActivity.setPubSubEnabled(ctx, false);
        assertFalse(SettingsActivity.isPubSubEnabled(ctx));
    }

    @Test
    public void setPubSubEnabled_falseThentrue_thenGetReturnsTrue() {
        Context ctx = RuntimeEnvironment.getApplication();
        SettingsActivity.setPubSubEnabled(ctx, false);
        SettingsActivity.setPubSubEnabled(ctx, true);
        assertTrue(SettingsActivity.isPubSubEnabled(ctx));
    }
}
