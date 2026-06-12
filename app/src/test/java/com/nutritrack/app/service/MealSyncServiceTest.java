package com.nutritrack.app.service;

import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.pubsub.ChangeNotificationPort;
import com.nutritrack.app.pubsub.PublishException;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

public class MealSyncServiceTest {

    @Mock ChangeNotificationPort notificationPort;
    @Mock MealSyncService.SheetsWriter sheetsWriter;

    private MealSyncService service;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new MealSyncService(notificationPort, "device-uuid-001");
    }

    @Test
    public void pushMeals_publishesBeforeWritingToSheets() throws Exception {
        List<SheetEntry> entries = Collections.singletonList(
                new SheetEntry("Eggs", 2.0, MealCategory.BREAKFAST, 0));
        service.pushMeals("2026-06-12", "6/12", entries, sheetsWriter);

        verify(notificationPort).publishChange(any());
        verify(sheetsWriter).write(any(), any());
    }

    @Test
    public void pushMeals_skippsSheetsWriteWhenPublishFails() throws Exception {
        doThrow(new PublishException("network error")).when(notificationPort).publishChange(any());

        List<SheetEntry> entries = Collections.singletonList(
                new SheetEntry("Eggs", 2.0, MealCategory.BREAKFAST, 0));

        assertThrows(PublishException.class,
                () -> service.pushMeals("2026-06-12", "6/12", entries, sheetsWriter));

        verify(sheetsWriter, never()).write(any(), any());
    }

    @Test
    public void pushMeals_publishesOneEventForTheBatch() throws Exception {
        List<SheetEntry> entries = Arrays.asList(
                new SheetEntry("Eggs", 2.0, MealCategory.BREAKFAST, 0),
                new SheetEntry("Toast", 1.0, MealCategory.BREAKFAST, 0));

        service.pushMeals("2026-06-12", "6/12", entries, sheetsWriter);

        verify(notificationPort).publishChange(any());
        verify(sheetsWriter).write(any(), any());
    }
}
