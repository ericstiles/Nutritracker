package com.nutritrack.app.pubsub;

import com.google.api.services.pubsub.Pubsub;
import com.google.api.services.pubsub.model.AcknowledgeRequest;
import com.google.api.services.pubsub.model.PubsubMessage;
import com.google.api.services.pubsub.model.PullRequest;
import com.google.api.services.pubsub.model.PullResponse;
import com.google.api.services.pubsub.model.ReceivedMessage;
import com.google.gson.Gson;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class PubSubSubscriberAdapterTest {

    private static final String OWN_ID = "my-device-uuid";
    private static final String OTHER_ID = "other-device-uuid";
    private static final String SUB_NAME = "projects/proj/subscriptions/sub";
    private static final Gson GSON = new Gson();

    @Mock Pubsub pubsub;
    @Mock Pubsub.Projects projects;
    @Mock Pubsub.Projects.Subscriptions subscriptions;
    @Mock Pubsub.Projects.Subscriptions.Pull pullCall;
    @Mock Pubsub.Projects.Subscriptions.Acknowledge ackCall;
    @Mock ChangeEventRouter router;

    @Before
    public void setUp() throws IOException {
        MockitoAnnotations.openMocks(this);
        when(pubsub.projects()).thenReturn(projects);
        when(projects.subscriptions()).thenReturn(subscriptions);
        when(subscriptions.pull(anyString(), any(PullRequest.class))).thenReturn(pullCall);
        when(subscriptions.acknowledge(anyString(), any(AcknowledgeRequest.class))).thenReturn(ackCall);
        when(ackCall.execute()).thenReturn(null);
    }

    @Test
    public void pollOnce_routesForeignMessage() throws Exception {
        when(pullCall.execute()).thenReturn(responseWith("msg-001", OTHER_ID, "MEAL_ENTRY"));

        PubSubSubscriberAdapter adapter =
                new PubSubSubscriberAdapter(pubsub, SUB_NAME, OWN_ID, router);
        adapter.pollOnce();

        verify(router).route(any(ChangeEvent.class));
    }

    @Test
    public void pollOnce_discardsSelfOriginatedMessage() throws Exception {
        when(pullCall.execute()).thenReturn(responseWith("msg-002", OWN_ID, "MEAL_ENTRY"));

        PubSubSubscriberAdapter adapter =
                new PubSubSubscriberAdapter(pubsub, SUB_NAME, OWN_ID, router);
        adapter.pollOnce();

        verify(router, never()).route(any());
    }

    @Test
    public void pollOnce_deduplicatesDuplicateMessageId() throws Exception {
        when(pullCall.execute()).thenReturn(responseWith("msg-003", OTHER_ID, "WEIGHT_ENTRY"));

        PubSubSubscriberAdapter adapter =
                new PubSubSubscriberAdapter(pubsub, SUB_NAME, OWN_ID, router);
        adapter.pollOnce();
        adapter.pollOnce();

        verify(router).route(any());
    }

    @Test
    public void pollOnce_acknowledgesAllMessages() throws Exception {
        when(pullCall.execute()).thenReturn(responseWith("msg-004", OTHER_ID, "MEAL_ENTRY"));

        PubSubSubscriberAdapter adapter =
                new PubSubSubscriberAdapter(pubsub, SUB_NAME, OWN_ID, router);
        adapter.pollOnce();

        verify(subscriptions).acknowledge(anyString(), any(AcknowledgeRequest.class));
    }

    private PullResponse responseWith(String messageId, String changedBy, String entityType) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("entityId", "entity-1");
        payload.put("entityType", entityType);
        payload.put("changedBy", changedBy);
        payload.put("occurredAt", Instant.now().toString());
        payload.put("changedFields", Collections.singletonMap("date", "2026-06-12"));

        String json = GSON.toJson(payload);
        String data = Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));

        Map<String, String> attributes = new HashMap<>();
        attributes.put("changedBy", changedBy);
        attributes.put("entityType", entityType);

        PubsubMessage message = new PubsubMessage();
        message.setMessageId(messageId);
        message.setData(data);
        message.setAttributes(attributes);

        ReceivedMessage received = new ReceivedMessage();
        received.setAckId("ack-" + messageId);
        received.setMessage(message);

        PullResponse response = new PullResponse();
        response.setReceivedMessages(Collections.singletonList(received));
        return response;
    }
}
