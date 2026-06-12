package com.nutritrack.app.service;

import com.nutritrack.app.pubsub.ChangeNotificationPort;
import com.nutritrack.app.pubsub.PublishException;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

public class WeightSyncServiceTest {

    @Mock ChangeNotificationPort notificationPort;
    @Mock WeightSyncService.LocalSaver localSaver;
    @Mock WeightSyncService.WarningCallback warningCallback;

    private WeightSyncService service;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new WeightSyncService(notificationPort, "device-uuid-001");
    }

    @Test
    public void saveWeight_alwaysCallsLocalSaveRegardlessOfPublishOutcome() throws Exception {
        doThrow(new PublishException("network error")).when(notificationPort).publishChange(any());

        CountDownLatch latch = new CountDownLatch(1);
        service.saveAndNotify("2026-06-12", 74.5, localSaver,
                () -> latch.countDown(), warningCallback);
        assertTrue(latch.await(3, TimeUnit.SECONDS));

        verify(localSaver).save("2026-06-12", 74.5);
    }

    @Test
    public void saveWeight_invokesWarningCallbackOnPublishFailure() throws Exception {
        doThrow(new PublishException("network error")).when(notificationPort).publishChange(any());

        AtomicBoolean warnInvoked = new AtomicBoolean(false);
        CountDownLatch latch = new CountDownLatch(1);
        service.saveAndNotify("2026-06-12", 74.5, localSaver,
                () -> latch.countDown(),
                () -> warnInvoked.set(true));
        latch.await(3, TimeUnit.SECONDS);

        assertTrue(warnInvoked.get());
    }

    @Test
    public void saveWeight_noWarningOnSuccessfulPublish() throws Exception {
        AtomicBoolean warnInvoked = new AtomicBoolean(false);
        CountDownLatch latch = new CountDownLatch(1);
        service.saveAndNotify("2026-06-12", 74.5, localSaver,
                () -> latch.countDown(),
                () -> warnInvoked.set(true));
        latch.await(3, TimeUnit.SECONDS);

        assertFalse(warnInvoked.get());
        verify(localSaver).save("2026-06-12", 74.5);
    }
}
