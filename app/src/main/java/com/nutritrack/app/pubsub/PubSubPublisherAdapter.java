package com.nutritrack.app.pubsub;

import android.util.Log;

import com.google.api.services.pubsub.Pubsub;
import com.google.api.services.pubsub.model.PublishRequest;
import com.google.api.services.pubsub.model.PubsubMessage;
import com.google.gson.Gson;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class PubSubPublisherAdapter implements ChangeNotificationPort {

    private static final String TAG = "PubSubPublisher";
    private static final Gson GSON = new Gson();

    private final Pubsub pubsub;
    private final String topicName;
    private final String installationId;

    public PubSubPublisherAdapter(Pubsub pubsub, String topicName, String installationId) {
        this.pubsub = pubsub;
        this.topicName = topicName;
        this.installationId = installationId;
    }

    @Override
    public void publishChange(ChangeEvent event) throws PublishException {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("entityId", event.getEntityId());
        payload.put("entityType", event.getEntityType().name());
        payload.put("changedBy", event.getChangedBy());
        payload.put("occurredAt", event.getOccurredAt().toString());
        payload.put("changedFields", event.getChangedFields());

        byte[] jsonBytes = GSON.toJson(payload).getBytes(StandardCharsets.UTF_8);
        String base64Data = Base64.getEncoder().encodeToString(jsonBytes);

        Map<String, String> attributes = new HashMap<>();
        attributes.put("changedBy", event.getChangedBy());
        attributes.put("entityType", event.getEntityType().name());

        PubsubMessage message = new PubsubMessage();
        message.setData(base64Data);
        message.setAttributes(attributes);

        PublishRequest request = new PublishRequest();
        request.setMessages(Collections.singletonList(message));

        try {
            com.google.api.services.pubsub.model.PublishResponse response =
                    pubsub.projects().topics().publish(topicName, request).execute();
            Log.d(TAG, "publishChange: published messageId=" + response.getMessageIds());
        } catch (IOException e) {
            Log.e(TAG, "publishChange: failed to publish", e);
            throw new PublishException("Failed to publish change event: " + e.getMessage(), e);
        }
    }
}
