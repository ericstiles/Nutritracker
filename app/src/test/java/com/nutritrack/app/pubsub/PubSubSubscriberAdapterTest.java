package com.nutritrack.app.pubsub;

import com.google.api.client.googleapis.json.GoogleJsonError;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.HttpHeaders;
import com.google.api.client.http.HttpResponseException;
import com.google.api.services.pubsub.Pubsub;
import com.google.api.services.pubsub.model.AcknowledgeRequest;
import com.google.api.services.pubsub.model.PubsubMessage;
import com.google.api.services.pubsub.model.PullRequest;
import com.google.api.services.pubsub.model.PullResponse;
import com.google.api.services.pubsub.model.ReceivedMessage;
import com.google.api.services.pubsub.model.Subscription;
import com.google.gson.Gson;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class PubSubSubscriberAdapterTest {

    private static final String OWN_ID = "my-device-uuid";
    private static final String OTHER_ID = "other-device-uuid";
    private static final String SUB_NAME = "projects/proj/subscriptions/sub";
    private static final String TOPIC_NAME = "projects/proj/topics/topic";
    private static final Gson GSON = new Gson();

    @Mock Pubsub pubsub;
    @Mock Pubsub.Projects projects;
    @Mock Pubsub.Projects.Subscriptions subscriptions;
    @Mock Pubsub.Projects.Subscriptions.Pull pullCall;
    @Mock Pubsub.Projects.Subscriptions.Acknowledge ackCall;
    @Mock Pubsub.Projects.Subscriptions.Create createCall;
    @Mock Pubsub.Projects.Subscriptions.Delete deleteCall;
    @Mock ChangeEventRouter router;

    @Before
    public void setUp() throws IOException {
        MockitoAnnotations.openMocks(this);
        when(pubsub.projects()).thenReturn(projects);
        when(projects.subscriptions()).thenReturn(subscriptions);
        when(subscriptions.pull(anyString(), any(PullRequest.class))).thenReturn(pullCall);
        when(subscriptions.acknowledge(anyString(), any(AcknowledgeRequest.class))).thenReturn(ackCall);
        when(subscriptions.create(anyString(), any(Subscription.class))).thenReturn(createCall);
        when(subscriptions.delete(anyString())).thenReturn(deleteCall);
        when(ackCall.execute()).thenReturn(null);
    }

    // --- createSubscription tests (T005) ---

    @Test
    public void createSubscription_success_logsCreated() throws Exception {
        when(createCall.execute()).thenReturn(new Subscription());

        adapter().createSubscription();

        verify(subscriptions).create(anyString(), any(Subscription.class));
    }

    @Test
    public void createSubscription_alreadyExists_treatedAsSuccess() throws Exception {
        when(createCall.execute()).thenThrow(jsonException(409));

        adapter().createSubscription(); // must not throw
    }

    @Test
    public void createSubscription_networkError_doesNotThrow() throws Exception {
        when(createCall.execute()).thenThrow(new IOException("network error"));

        adapter().createSubscription(); // must not throw
    }

    // --- deleteSubscription tests (T008) ---

    @Test
    public void deleteSubscription_success_logsDeleted() throws Exception {
        when(deleteCall.execute()).thenReturn(null);

        adapter().deleteSubscription();

        verify(subscriptions).delete(anyString());
    }

    @Test
    public void deleteSubscription_notFound_treatedAsSuccess() throws Exception {
        when(deleteCall.execute()).thenThrow(jsonException(404));

        adapter().deleteSubscription(); // must not throw
    }

    @Test
    public void deleteSubscription_networkError_doesNotThrow() throws Exception {
        when(deleteCall.execute()).thenThrow(new IOException("network error"));

        adapter().deleteSubscription(); // must not throw
    }

    // --- pollOnce tests ---

    @Test
    public void pollOnce_routesForeignMessage() throws Exception {
        when(pullCall.execute()).thenReturn(responseWith("msg-001", OTHER_ID, "MEAL_ENTRY"));

        adapter().pollOnce();

        verify(router).route(any(ChangeEvent.class));
    }

    @Test
    public void pollOnce_discardsSelfOriginatedMessage() throws Exception {
        when(pullCall.execute()).thenReturn(responseWith("msg-002", OWN_ID, "MEAL_ENTRY"));

        adapter().pollOnce();

        verify(router, never()).route(any());
    }

    @Test
    public void pollOnce_deduplicatesDuplicateMessageId() throws Exception {
        when(pullCall.execute()).thenReturn(responseWith("msg-003", OTHER_ID, "WEIGHT_ENTRY"));

        PubSubSubscriberAdapter adapter = adapter();
        adapter.pollOnce();
        adapter.pollOnce();

        verify(router).route(any());
    }

    @Test
    public void pollOnce_acknowledgesAllMessages() throws Exception {
        when(pullCall.execute()).thenReturn(responseWith("msg-004", OTHER_ID, "MEAL_ENTRY"));

        adapter().pollOnce();

        verify(subscriptions).acknowledge(anyString(), any(AcknowledgeRequest.class));
    }

    // --- helpers ---

    private PubSubSubscriberAdapter adapter() {
        return new PubSubSubscriberAdapter(pubsub, SUB_NAME, TOPIC_NAME, OWN_ID, router);
    }

    private static GoogleJsonResponseException jsonException(int code) throws Exception {
        GoogleJsonError error = new GoogleJsonError();
        error.setCode(code);
        HttpResponseException.Builder builder =
                new HttpResponseException.Builder(code, "Status", new HttpHeaders());
        return new GoogleJsonResponseException(builder, error);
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
