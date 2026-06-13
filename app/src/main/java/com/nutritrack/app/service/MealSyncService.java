package com.nutritrack.app.service;

import android.util.Log;

import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.pubsub.ChangeEntityType;
import com.nutritrack.app.pubsub.ChangeEvent;
import com.nutritrack.app.pubsub.ChangeNotificationPort;
import com.nutritrack.app.pubsub.PublishException;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MealSyncService {

    private static final String TAG = "MealSyncService";

    private final ChangeNotificationPort notificationPort;
    private final String installationId;

    public MealSyncService(ChangeNotificationPort notificationPort, String installationId) {
        this.notificationPort = notificationPort;
        this.installationId = installationId;
    }

    public interface SheetsWriter {
        void write(String sheetsTab, List<SheetEntry> entries) throws Exception;
    }

    public void notifyChange(String date) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("date", date);
        ChangeEvent event = new ChangeEvent(
                date,
                ChangeEntityType.MEAL_ENTRY,
                installationId,
                Instant.now(),
                fields);
        try {
            notificationPort.publishChange(event);
            Log.d(TAG, "notifyChange: published meal change for date=" + date);
        } catch (Exception e) {
            Log.w(TAG, "notifyChange: publish failed (non-fatal)", e);
        }
    }

    public void pushMeals(String sqliteDate, String sheetsTab, List<SheetEntry> entries,
                          SheetsWriter sheetsWriter) throws PublishException, Exception {
        Log.d(TAG, "pushMeals: publishing change event for date=" + sqliteDate
                + " entries=" + entries.size());

        Map<String, Object> fields = new HashMap<>();
        fields.put("date", sqliteDate);
        fields.put("entryCount", entries.size());

        ChangeEvent event = new ChangeEvent(
                sqliteDate,
                ChangeEntityType.MEAL_ENTRY,
                installationId,
                Instant.now(),
                fields);

        notificationPort.publishChange(event);

        Log.d(TAG, "pushMeals: publish succeeded, writing to Sheets tab=" + sheetsTab);
        sheetsWriter.write(sheetsTab, entries);
    }
}
