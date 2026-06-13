package com.nutritrack.app.pubsub;

import android.util.Log;

import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.services.pubsub.Pubsub;
import com.google.api.services.pubsub.model.AcknowledgeRequest;
import com.google.api.services.pubsub.model.ExpirationPolicy;
import com.google.api.services.pubsub.model.PullRequest;
import com.google.api.services.pubsub.model.PullResponse;
import com.google.api.services.pubsub.model.ReceivedMessage;
import com.google.api.services.pubsub.model.Subscription;
import com.google.gson.Gson;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class PubSubSubscriberAdapter {

    private static final String TAG = "PubSubSubscriber";
    private static final int MAX_MESSAGES = 10;
    private static final int DEDUP_CAPACITY = 100;
    private static final Gson GSON = new Gson();

    private final Pubsub pubsub;
    private final String subscriptionName;
    private final String topicName;
    private final String ownInstallationId;
    private final ChangeEventRouter router;

    private final Map<String, Boolean> seenMessageIds = Collections.synchronizedMap(
            new LinkedHashMap<String, Boolean>(DEDUP_CAPACITY, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > DEDUP_CAPACITY;
                }
            });

    private ScheduledExecutorService scheduler;
    private ScheduledFuture<?> pollTask;

    public PubSubSubscriberAdapter(Pubsub pubsub, String subscriptionName, String topicName,
                                   String ownInstallationId, ChangeEventRouter router) {
        this.pubsub = pubsub;
        this.subscriptionName = subscriptionName;
        this.topicName = topicName;
        this.ownInstallationId = ownInstallationId;
        this.router = router;
    }

    public void createSubscription() {
        Subscription sub = new Subscription()
                .setTopic(topicName)
                .setExpirationPolicy(new ExpirationPolicy().setTtl("2678400s"));
        try {
            pubsub.projects().subscriptions().create(subscriptionName, sub).execute();
            Log.i(TAG, "createSubscription: created " + subscriptionName);
        } catch (GoogleJsonResponseException e) {
            if (e.getDetails().getCode() == 409) {
                Log.i(TAG, "createSubscription: already exists, reusing");
            } else {
                Log.w(TAG, "createSubscription: failed (" + e.getDetails().getCode() + "), continuing");
            }
        } catch (Exception e) {
            Log.w(TAG, "createSubscription: failed, continuing", e);
        }
    }

    public void deleteSubscription() {
        try {
            pubsub.projects().subscriptions().delete(subscriptionName).execute();
            Log.i(TAG, "deleteSubscription: deleted " + subscriptionName);
        } catch (GoogleJsonResponseException e) {
            if (e.getDetails().getCode() == 404) {
                Log.i(TAG, "deleteSubscription: already gone");
            } else {
                Log.w(TAG, "deleteSubscription: failed (" + e.getDetails().getCode() + "), continuing");
            }
        } catch (Exception e) {
            Log.w(TAG, "deleteSubscription: failed, continuing", e);
        }
    }

    public void start() {
        if (scheduler != null && !scheduler.isShutdown()) {
            return;
        }
        scheduler = Executors.newSingleThreadScheduledExecutor();
        pollTask = scheduler.scheduleWithFixedDelay(
                this::pollOnce, 0, 30, TimeUnit.SECONDS);
        Log.d(TAG, "start: subscriber polling started");
    }

    public void stop() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
            Log.d(TAG, "stop: subscriber polling stopped");
        }
    }

    void pollOnce() {
        try {
            PullRequest pullRequest = new PullRequest().setMaxMessages(MAX_MESSAGES);
            PullResponse response = pubsub.projects().subscriptions()
                    .pull(subscriptionName, pullRequest).execute();

            List<ReceivedMessage> received = response.getReceivedMessages();
            if (received == null || received.isEmpty()) {
                return;
            }

            List<String> ackIds = new ArrayList<>();
            for (ReceivedMessage rm : received) {
                ackIds.add(rm.getAckId());
                processMessage(rm);
            }

            AcknowledgeRequest ackReq = new AcknowledgeRequest().setAckIds(ackIds);
            pubsub.projects().subscriptions().acknowledge(subscriptionName, ackReq).execute();

        } catch (Exception e) {
            Log.e(TAG, "pollOnce: error during poll", e);
        }
    }

    private void processMessage(ReceivedMessage rm) {
        String messageId = rm.getMessage().getMessageId();

        if (seenMessageIds.containsKey(messageId)) {
            Log.d(TAG, "processMessage: duplicate messageId=" + messageId + ", skipping");
            return;
        }

        Map<String, String> attrs = rm.getMessage().getAttributes();
        String changedBy = attrs != null ? attrs.get("changedBy") : null;
        if (ownInstallationId.equals(changedBy)) {
            Log.d(TAG, "processMessage: skipping self-originated message changedBy=" + changedBy);
            seenMessageIds.put(messageId, Boolean.TRUE);
            return;
        }

        try {
            String data = rm.getMessage().getData();
            byte[] decoded = Base64.getDecoder().decode(data);
            String json = new String(decoded, StandardCharsets.UTF_8);

            @SuppressWarnings("unchecked")
            Map<String, Object> payload = GSON.fromJson(json, Map.class);

            String entityTypeStr = (String) payload.get("entityType");
            ChangeEntityType entityType = ChangeEntityType.valueOf(entityTypeStr);

            ChangeEvent event = new ChangeEvent(
                    (String) payload.get("entityId"),
                    entityType,
                    (String) payload.get("changedBy"),
                    Instant.parse((String) payload.get("occurredAt")),
                    (Map<String, Object>) payload.get("changedFields"));

            seenMessageIds.put(messageId, Boolean.TRUE);
            router.route(event);

        } catch (IllegalArgumentException e) {
            Log.w(TAG, "processMessage: unrecognised entityType in message, discarding");
            seenMessageIds.put(messageId, Boolean.TRUE);
        } catch (Exception e) {
            Log.e(TAG, "processMessage: failed to process message, will not ack", e);
        }
    }
}
