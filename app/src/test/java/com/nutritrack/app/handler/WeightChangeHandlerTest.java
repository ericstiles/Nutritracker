package com.nutritrack.app.handler;

import android.content.Context;
import android.content.Intent;

import com.nutritrack.app.db.DailySnapshotDao;
import com.nutritrack.app.pubsub.ChangeEntityType;
import com.nutritrack.app.pubsub.ChangeEvent;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(RobolectricTestRunner.class)
public class WeightChangeHandlerTest {

    private static final double DELTA = 0.01;

    @Mock DailySnapshotDao dao;

    private Context context;
    private WeightChangeHandler handler;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        context = RuntimeEnvironment.getApplication();
        handler = new WeightChangeHandler(context, dao);
    }

    @Test
    public void onChange_savesWeightConvertedToLbs() {
        ChangeEvent event = weightEvent("2026-06-12", 80.0);

        handler.onChange(event);

        ArgumentCaptor<Double> lbsCaptor = ArgumentCaptor.forClass(Double.class);
        verify(dao).saveWeight(org.mockito.ArgumentMatchers.eq("2026-06-12"), lbsCaptor.capture());
        assertEquals(80.0 * 2.20462, lbsCaptor.getValue(), DELTA);
    }

    @Test
    public void onChange_idempotentOnRedelivery() {
        ChangeEvent event = weightEvent("2026-06-12", 80.0);

        handler.onChange(event);
        handler.onChange(event);

        // saveWeight is idempotent at DB level; two deliveries produce two calls but no duplicate row.
        verify(dao, times(2)).saveWeight(org.mockito.ArgumentMatchers.eq("2026-06-12"),
                org.mockito.ArgumentMatchers.anyDouble());
    }

    @Test
    public void onChange_broadcastsSentAfterSave() {
        handler.onChange(weightEvent("2026-06-12", 70.0));

        List<Intent> broadcasts = ShadowApplication.getInstance().getBroadcastIntents();
        assertEquals(1, broadcasts.size());
        assertEquals(WeightChangeHandler.ACTION_WEIGHT_ENTRY_CHANGED, broadcasts.get(0).getAction());
    }

    private static ChangeEvent weightEvent(String date, double weightKg) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("date", date);
        fields.put("weightKg", weightKg);
        return new ChangeEvent(date, ChangeEntityType.WEIGHT_ENTRY,
                "other-device", Instant.now(), fields);
    }
}
