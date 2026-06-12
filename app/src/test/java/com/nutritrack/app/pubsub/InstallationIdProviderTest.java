package com.nutritrack.app.pubsub;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

@RunWith(RobolectricTestRunner.class)
public class InstallationIdProviderTest {

    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        context.getSharedPreferences("nutritrack_runtime", Context.MODE_PRIVATE)
                .edit().clear().apply();
    }

    @Test
    public void getInstallationId_generatesUuidOnFirstCall() {
        String id = InstallationIdProvider.getInstallationId(context);
        assertNotNull(id);
        assertFalse(id.isEmpty());
    }

    @Test
    public void getInstallationId_returnsSameValueOnSubsequentCalls() {
        String first = InstallationIdProvider.getInstallationId(context);
        String second = InstallationIdProvider.getInstallationId(context);
        assertEquals(first, second);
    }

    @Test
    public void getInstallationId_persistsAcrossNewProviderCallsWithSameContext() {
        String original = InstallationIdProvider.getInstallationId(context);
        SharedPreferences prefs = context.getSharedPreferences("nutritrack_runtime", Context.MODE_PRIVATE);
        String stored = prefs.getString("app_installation_id", null);
        assertNotNull(stored);
        assertEquals(original, stored);
    }
}
