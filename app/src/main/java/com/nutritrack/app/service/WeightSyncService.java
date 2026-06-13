package com.nutritrack.app.service;

import android.util.Log;

import com.nutritrack.app.pubsub.ChangeEntityType;
import com.nutritrack.app.pubsub.ChangeEvent;
import com.nutritrack.app.pubsub.ChangeNotificationPort;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class WeightSyncService {

    private static final String TAG = "WeightSyncService";

    private final ChangeNotificationPort notificationPort;
    private final String installationId;

    public WeightSyncService(ChangeNotificationPort notificationPort, String installationId) {
        this.notificationPort = notificationPort;
        this.installationId = installationId;
    }

    public interface LocalSaver {
        void save(String date, double weightKg) throws Exception;
    }

    public interface WarningCallback {
        void onPublishFailed();
    }

    public void saveAndNotify(String date, double weightKg, LocalSaver localSaver,
                              Runnable onComplete, WarningCallback warningCallback) {
        new Thread(() -> {
            try {
                localSaver.save(date, weightKg);
                Log.d(TAG, "saveAndNotify: local save complete for date=" + date);
            } catch (Exception e) {
                Log.e(TAG, "saveAndNotify: local save failed", e);
                if (onComplete != null) onComplete.run();
                return;
            }

            Map<String, Object> fields = new HashMap<>();
            fields.put("date", date);
            fields.put("weightLbs", weightKg);

            ChangeEvent event = new ChangeEvent(
                    date,
                    ChangeEntityType.WEIGHT_ENTRY,
                    installationId,
                    Instant.now(),
                    fields);

            try {
                notificationPort.publishChange(event);
                Log.d(TAG, "saveAndNotify: published weight change for date=" + date);
            } catch (Exception e) {
                Log.w(TAG, "saveAndNotify: publish failed (non-fatal)", e);
                if (warningCallback != null) warningCallback.onPublishFailed();
            }

            if (onComplete != null) onComplete.run();
        }).start();
    }
}
