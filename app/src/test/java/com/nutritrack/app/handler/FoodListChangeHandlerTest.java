package com.nutritrack.app.handler;

import android.content.Context;
import android.content.Intent;

import com.nutritrack.app.pubsub.ChangeEntityType;
import com.nutritrack.app.pubsub.ChangeEvent;
import com.nutritrack.app.pubsub.RemoteFoodListSyncPort;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowApplication;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@RunWith(RobolectricTestRunner.class)
public class FoodListChangeHandlerTest {

    @Mock RemoteFoodListSyncPort mockSyncPort;

    private Context context;
    private FoodListChangeHandler handler;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        context = RuntimeEnvironment.getApplication();
        handler = new FoodListChangeHandler(context, mockSyncPort);
    }

    @Test
    public void onChange_callsSyncFoodList() {
        handler.onChange(foodListEvent("Chicken Breast"));

        verify(mockSyncPort).syncFoodList();
    }

    @Test
    public void onChange_broadcastSentEvenWhenSyncThrows() {
        doThrow(new RuntimeException("sync failed")).when(mockSyncPort).syncFoodList();

        handler.onChange(foodListEvent("Chicken Breast"));

        List<Intent> broadcasts = ShadowApplication.getInstance().getBroadcastIntents();
        assertEquals(1, broadcasts.size());
        assertEquals(FoodListChangeHandler.ACTION_FOOD_LIST_ITEM_CHANGED,
                broadcasts.get(0).getAction());
    }

    private static ChangeEvent foodListEvent(String name) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("name", name);
        return new ChangeEvent(name, ChangeEntityType.FOOD_LIST_ITEM,
                "other-device", Instant.now(), fields);
    }
}
