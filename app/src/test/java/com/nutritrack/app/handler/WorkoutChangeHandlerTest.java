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
public class WorkoutChangeHandlerTest {

    private Context context;
    private WorkoutChangeHandler handler;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        handler = new WorkoutChangeHandler(context);
    }

    @Test
    public void onChange_broadcastsSent() {
        handler.onChange(workoutEvent("2026-06-12"));

        List<Intent> broadcasts = ShadowApplication.getInstance().getBroadcastIntents();
        assertEquals(1, broadcasts.size());
        assertEquals(WorkoutChangeHandler.ACTION_WORKOUT_ENTRY_CHANGED, broadcasts.get(0).getAction());
    }

    @Test
    public void onChange_idempotentOnRedelivery() {
        ChangeEvent event = workoutEvent("2026-06-12");

        handler.onChange(event);
        handler.onChange(event);

        assertEquals(2, ShadowApplication.getInstance().getBroadcastIntents().size());
    }

    private static ChangeEvent workoutEvent(String latestDate) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("entryCount", 5);
        fields.put("latestDate", latestDate);
        return new ChangeEvent("workouts-batch", ChangeEntityType.WORKOUT_ENTRY,
                "other-device", Instant.now(), fields);
    }
}
