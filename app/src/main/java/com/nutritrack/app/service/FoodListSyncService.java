package com.nutritrack.app.service;

import android.util.Log;

import com.nutritrack.app.model.NewFoodListEntry;
import com.nutritrack.app.pubsub.ChangeEntityType;
import com.nutritrack.app.pubsub.ChangeEvent;
import com.nutritrack.app.pubsub.ChangeNotificationPort;
import com.nutritrack.app.pubsub.PublishException;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class FoodListSyncService {

    private static final String TAG = "FoodListSyncService";

    private final ChangeNotificationPort notificationPort;
    private final String installationId;

    public FoodListSyncService(ChangeNotificationPort notificationPort, String installationId) {
        this.notificationPort = notificationPort;
        this.installationId = installationId;
    }

    public interface LocalSaver {
        void save(NewFoodListEntry entry) throws Exception;
    }

    public interface SheetsWriter {
        void write(NewFoodListEntry entry) throws Exception;
    }

    public void addFoodItem(NewFoodListEntry entry, LocalSaver localSaver,
                            SheetsWriter sheetsWriter, boolean pubSubEnabled) throws Exception {
        localSaver.save(entry);
        Log.d(TAG, "addFoodItem: local save complete for food='" + entry.getName() + "'");

        sheetsWriter.write(entry);

        if (!pubSubEnabled) {
            Log.d(TAG, "addFoodItem: pub/sub disabled, skipping publish");
            return;
        }

        Map<String, Object> fields = new HashMap<>();
        fields.put("name", entry.getName());
        fields.put("calories", entry.getCalories());
        fields.put("protein", entry.getProtein());
        fields.put("fat", entry.getTotalFat());
        fields.put("carbs", entry.getCarbohydrates());
        fields.put("netCarbs", entry.getNetCarbs());
        fields.put("defaultServings", entry.getServingSize());

        ChangeEvent event = new ChangeEvent(
                entry.getName(),
                ChangeEntityType.FOOD_LIST_ITEM,
                installationId,
                Instant.now(),
                fields);

        try {
            notificationPort.publishChange(event);
            Log.d(TAG, "addFoodItem: publish succeeded");
        } catch (PublishException e) {
            Log.w(TAG, "addFoodItem: publish failed (silent)", e);
        }
    }
}
