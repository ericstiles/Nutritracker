package com.nutritrack.app.service;

import com.nutritrack.app.model.NewFoodListEntry;
import com.nutritrack.app.pubsub.ChangeEntityType;
import com.nutritrack.app.pubsub.ChangeEvent;
import com.nutritrack.app.pubsub.ChangeNotificationPort;
import com.nutritrack.app.pubsub.PublishException;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

public class FoodListSyncServiceTest {

    @Mock ChangeNotificationPort notificationPort;
    @Mock FoodListSyncService.LocalSaver localSaver;
    @Mock FoodListSyncService.SheetsWriter sheetsWriter;
    @Mock FoodListSyncService.LocalDeleter localDeleter;
    @Mock FoodListSyncService.SheetsDeleter sheetsDeleter;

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

    // ─── deleteFoodItem tests ──────────────────────────────────────────────────

    @Test
    public void deleteFoodItem_callsSheetsThenPublishThenLocalDelete() throws Exception {
        service.deleteFoodItem("Banana", localDeleter, sheetsDeleter, true);
        InOrder order = inOrder(sheetsDeleter, notificationPort, localDeleter);
        order.verify(sheetsDeleter).delete("Banana");
        order.verify(notificationPort).publishChange(any());
        order.verify(localDeleter).delete("Banana");
    }

    @Test
    public void deleteFoodItem_publishesDeleteEventWithDeletedFlag() throws Exception {
        service.deleteFoodItem("Banana", localDeleter, sheetsDeleter, true);
        ArgumentCaptor<ChangeEvent> captor = ArgumentCaptor.forClass(ChangeEvent.class);
        verify(notificationPort).publishChange(captor.capture());
        ChangeEvent event = captor.getValue();
        assertEquals(ChangeEntityType.FOOD_LIST_ITEM, event.getEntityType());
        assertEquals("Banana", event.getEntityId());
        assertEquals(true, event.getChangedFields().get("deleted"));
    }

    @Test
    public void deleteFoodItem_skipsPublishWhenPubSubDisabled() throws Exception {
        service.deleteFoodItem("Banana", localDeleter, sheetsDeleter, false);
        verify(notificationPort, never()).publishChange(any());
        verify(localDeleter).delete("Banana");
    }

    @Test
    public void deleteFoodItem_sheetsDeleteFailure_preventsPublishAndLocalDelete() throws Exception {
        doThrow(new Exception("network error")).when(sheetsDeleter).delete("Banana");

        try {
            service.deleteFoodItem("Banana", localDeleter, sheetsDeleter, true);
            fail("expected exception to propagate");
        } catch (Exception expected) {
            // expected
        }

        verify(notificationPort, never()).publishChange(any());
        verify(localDeleter, never()).delete(any());
    }

    @Test
    public void deleteFoodItem_publishFailure_preventsLocalDeleteAndPropagates() throws Exception {
        doThrow(new PublishException("network error")).when(notificationPort).publishChange(any());

        try {
            service.deleteFoodItem("Banana", localDeleter, sheetsDeleter, true);
            fail("expected PublishException to propagate");
        } catch (PublishException expected) {
            // expected
        }

        verify(localDeleter, never()).delete(any());
    }
}
