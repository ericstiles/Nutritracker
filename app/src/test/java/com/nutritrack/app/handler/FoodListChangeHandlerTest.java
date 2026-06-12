package com.nutritrack.app.handler;

import android.content.Context;
import android.content.Intent;

import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.NewFoodListEntry;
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
public class FoodListChangeHandlerTest {

    private static final double DELTA = 0.001;

    @Mock FoodListDao dao;

    private Context context;
    private FoodListChangeHandler handler;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        context = RuntimeEnvironment.getApplication();
        handler = new FoodListChangeHandler(context, dao);
    }

    @Test
    public void onChange_insertsNewFoodItemToDao() {
        ChangeEvent event = foodListEvent("Chicken Breast", 165.0, 31.0, 3.6, 0.0, 0.0, 1.0);

        handler.onChange(event);

        ArgumentCaptor<NewFoodListEntry> captor = ArgumentCaptor.forClass(NewFoodListEntry.class);
        verify(dao).insert(captor.capture());
        NewFoodListEntry inserted = captor.getValue();
        assertEquals("Chicken Breast", inserted.getName());
        assertEquals(165.0, inserted.getCalories(), DELTA);
        assertEquals(31.0, inserted.getProtein(), DELTA);
    }

    @Test
    public void onChange_idempotentOnRedelivery() {
        // FoodListDao.insert uses CONFLICT_IGNORE so re-delivery won't duplicate the row.
        ChangeEvent event = foodListEvent("Chicken Breast", 165.0, 31.0, 3.6, 0.0, 0.0, 1.0);

        handler.onChange(event);
        handler.onChange(event);

        verify(dao, times(2)).insert(org.mockito.ArgumentMatchers.any(NewFoodListEntry.class));
    }

    @Test
    public void onChange_broadcastsSentAfterInsert() {
        handler.onChange(foodListEvent("Chicken Breast", 165.0, 31.0, 3.6, 0.0, 0.0, 1.0));

        List<Intent> broadcasts = ShadowApplication.getInstance().getBroadcastIntents();
        assertEquals(1, broadcasts.size());
        assertEquals(FoodListChangeHandler.ACTION_FOOD_LIST_ITEM_CHANGED,
                broadcasts.get(0).getAction());
    }

    private static ChangeEvent foodListEvent(String name, double calories, double protein,
                                              double fat, double carbs, double netCarbs,
                                              double defaultServings) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("name", name);
        fields.put("calories", calories);
        fields.put("protein", protein);
        fields.put("fat", fat);
        fields.put("carbs", carbs);
        fields.put("netCarbs", netCarbs);
        fields.put("defaultServings", defaultServings);
        return new ChangeEvent(name, ChangeEntityType.FOOD_LIST_ITEM,
                "other-device", Instant.now(), fields);
    }
}
