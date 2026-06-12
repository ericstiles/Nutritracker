package com.nutritrack.app.service;

import android.util.Log;

import com.nutritrack.app.model.WorkoutEntry;
import com.nutritrack.app.pubsub.ChangeEntityType;
import com.nutritrack.app.pubsub.ChangeEvent;
import com.nutritrack.app.pubsub.ChangeNotificationPort;
import com.nutritrack.app.pubsub.PublishException;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WorkoutSyncService {

    private static final String TAG = "WorkoutSyncService";

    private final ChangeNotificationPort notificationPort;
    private final String installationId;

    public WorkoutSyncService(ChangeNotificationPort notificationPort, String installationId) {
        this.notificationPort = notificationPort;
        this.installationId = installationId;
    }

    public interface SheetsWriter {
        void write(List<WorkoutEntry> entries) throws Exception;
    }

    public void pushWorkouts(List<WorkoutEntry> entries, SheetsWriter sheetsWriter)
            throws PublishException, Exception {
        Log.d(TAG, "pushWorkouts: publishing change event for " + entries.size() + " entries");

        Map<String, Object> fields = new HashMap<>();
        fields.put("entryCount", entries.size());
        if (!entries.isEmpty()) {
            fields.put("latestDate", entries.get(entries.size() - 1).getDate());
        }

        ChangeEvent event = new ChangeEvent(
                "workouts-batch",
                ChangeEntityType.WORKOUT_ENTRY,
                installationId,
                Instant.now(),
                fields);

        notificationPort.publishChange(event);

        Log.d(TAG, "pushWorkouts: publish succeeded, writing to Sheets");
        sheetsWriter.write(entries);
    }
}
