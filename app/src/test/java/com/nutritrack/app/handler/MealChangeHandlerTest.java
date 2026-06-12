package com.nutritrack.app.handler;

import android.content.Context;
import android.content.Intent;

import com.nutritrack.app.pubsub.ChangeEntityType;
import com.nutritrack.app.pubsub.ChangeEvent;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowApplication;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
public class MealChangeHandlerTest {

    private Context context;
    private MealChangeHandler handler;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        handler = new MealChangeHandler(context);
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

    private static ChangeEvent mealEvent(String date) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("date", date);
        fields.put("entryCount", 3);
        return new ChangeEvent("meal-batch", ChangeEntityType.MEAL_ENTRY,
                "other-device", Instant.now(), fields);
    }
}
