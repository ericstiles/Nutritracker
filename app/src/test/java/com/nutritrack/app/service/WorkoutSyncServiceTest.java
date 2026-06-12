package com.nutritrack.app.service;

import com.nutritrack.app.model.WorkoutEntry;
import com.nutritrack.app.model.WorkoutType;
import com.nutritrack.app.pubsub.ChangeNotificationPort;
import com.nutritrack.app.pubsub.PublishException;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

public class WorkoutSyncServiceTest {

    @Mock ChangeNotificationPort notificationPort;
    @Mock WorkoutSyncService.SheetsWriter sheetsWriter;

    private WorkoutSyncService service;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new WorkoutSyncService(notificationPort, "device-uuid-001");
    }

    @Test
    public void pushWorkouts_publishesBeforeWritingToSheets() throws Exception {
        List<WorkoutEntry> entries = Collections.singletonList(
                new WorkoutEntry(1L, "2026-06-12", WorkoutType.BURPEES, "20", "18:00"));

        service.pushWorkouts(entries, sheetsWriter);

        verify(notificationPort).publishChange(any());
        verify(sheetsWriter).write(any());
    }

    @Test
    public void pushWorkouts_skipsSheetsWriteWhenPublishFails() throws Exception {
        doThrow(new PublishException("network error")).when(notificationPort).publishChange(any());

        List<WorkoutEntry> entries = Collections.singletonList(
                new WorkoutEntry(1L, "2026-06-12", WorkoutType.BURPEES, "20", "18:00"));

        assertThrows(PublishException.class, () -> service.pushWorkouts(entries, sheetsWriter));

        verify(sheetsWriter, never()).write(any());
    }
}
