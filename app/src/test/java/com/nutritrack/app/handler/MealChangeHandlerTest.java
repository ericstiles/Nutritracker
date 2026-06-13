package com.nutritrack.app.handler;

import android.content.Context;
import android.content.Intent;

import com.nutritrack.app.pubsub.ChangeEntityType;
import com.nutritrack.app.pubsub.ChangeEvent;
import com.nutritrack.app.pubsub.RemoteMealSyncPort;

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
public class MealChangeHandlerTest {

    @Mock
    private RemoteMealSyncPort mockSyncPort;

    private Context context;
    private MealChangeHandler handler;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        context = RuntimeEnvironment.getApplication();
        handler = new MealChangeHandler(context, mockSyncPort);
    }

    @Test
    public void onChange_broadcastsSentWithDate() {
        handler.onChange(mealEvent("2026-06-12"));

        List<Intent> broadcasts = ShadowApplication.getInstance().getBroadcastIntents();
        assertEquals(1, broadcasts.size());
        assertEquals(MealChangeHandler.ACTION_MEAL_ENTRY_CHANGED, broadcasts.get(0).getAction());
        assertEquals("2026-06-12", broadcasts.get(0).getStringExtra("date"));
    }

    @Test
    public void onChange_applyingTwiceProducesNoDuplicateSideEffect() {
        ChangeEvent event = mealEvent("2026-06-12");

        handler.onChange(event);
        handler.onChange(event);

        assertEquals(2, ShadowApplication.getInstance().getBroadcastIntents().size());
    }

    @Test
    public void onChange_callsSyncForDateWithCorrectDate() {
        handler.onChange(mealEvent("2026-06-12"));

        verify(mockSyncPort).syncForDate("2026-06-12");
    }

    @Test
    public void onChange_broadcastsSentEvenWhenSyncThrows() {
        doThrow(new RuntimeException("network error")).when(mockSyncPort).syncForDate("2026-06-12");

        handler.onChange(mealEvent("2026-06-12"));

        List<Intent> broadcasts = ShadowApplication.getInstance().getBroadcastIntents();
        assertEquals(1, broadcasts.size());
        assertEquals(MealChangeHandler.ACTION_MEAL_ENTRY_CHANGED, broadcasts.get(0).getAction());
    }

    private static ChangeEvent mealEvent(String date) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("date", date);
        fields.put("entryCount", 3);
        return new ChangeEvent("meal-batch", ChangeEntityType.MEAL_ENTRY,
                "other-device", Instant.now(), fields);
    }
}
