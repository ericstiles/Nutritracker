package com.nutritrack.app.service;

import com.nutritrack.app.model.NewFoodListEntry;
import com.nutritrack.app.pubsub.ChangeNotificationPort;
import com.nutritrack.app.pubsub.PublishException;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

public class FoodListSyncServiceTest {

    @Mock ChangeNotificationPort notificationPort;
    @Mock FoodListSyncService.LocalSaver localSaver;
    @Mock FoodListSyncService.SheetsWriter sheetsWriter;

    private FoodListSyncService service;

    private NewFoodListEntry sampleEntry() {
        return new NewFoodListEntry("Greek Yogurt", "", 1.0, "cup",
                100.0, 17.0, 0.7, 0.0, 6.0, 6.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new FoodListSyncService(notificationPort, "device-uuid-001");
    }

    @Test
    public void addFoodItem_localSaveAlwaysSucceeds() throws Exception {
        service.addFoodItem(sampleEntry(), localSaver, sheetsWriter, true);
        verify(localSaver).save(any());
    }

    @Test
    public void addFoodItem_writesSheetsBeforePublish() throws Exception {
        service.addFoodItem(sampleEntry(), localSaver, sheetsWriter, true);
        InOrder order = inOrder(sheetsWriter, notificationPort);
        order.verify(sheetsWriter).write(any());
        order.verify(notificationPort).publishChange(any());
    }

    @Test
    public void addFoodItem_continuesSheetsWriteWhenPublishFails() throws Exception {
        doThrow(new PublishException("network error")).when(notificationPort).publishChange(any());

        service.addFoodItem(sampleEntry(), localSaver, sheetsWriter, true);

        verify(localSaver).save(any());
        verify(sheetsWriter).write(any());
    }

    @Test
    public void addFoodItem_skipsPublishWhenPubSubDisabled() throws Exception {
        service.addFoodItem(sampleEntry(), localSaver, sheetsWriter, false);

        verify(notificationPort, never()).publishChange(any());
        verify(sheetsWriter).write(any());
    }
}
