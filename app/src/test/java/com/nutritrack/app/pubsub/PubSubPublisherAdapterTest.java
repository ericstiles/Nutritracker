package com.nutritrack.app.pubsub;

import com.google.api.services.pubsub.Pubsub;
import com.google.api.services.pubsub.model.PublishRequest;
import com.google.api.services.pubsub.model.PublishResponse;
import com.google.api.services.pubsub.model.PubsubMessage;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.time.Instant;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class PubSubPublisherAdapterTest {

    @Mock Pubsub pubsub;
    @Mock Pubsub.Projects projects;
    @Mock Pubsub.Projects.Topics topics;
    @Mock Pubsub.Projects.Topics.Publish publishCall;

    private PubSubPublisherAdapter adapter;
    private static final String INSTALLATION_ID = "test-uuid-1234";
    private static final String TOPIC = "projects/test-project/topics/sheet-change-events";

    @Before
    public void setUp() throws IOException {
        MockitoAnnotations.openMocks(this);
        when(pubsub.projects()).thenReturn(projects);
        when(projects.topics()).thenReturn(topics);
        when(topics.publish(anyString(), any(PublishRequest.class))).thenReturn(publishCall);
        PublishResponse response = new PublishResponse();
        response.setMessageIds(Collections.singletonList("msg-id-001"));
        when(publishCall.execute()).thenReturn(response);

        adapter = new PubSubPublisherAdapter(pubsub, TOPIC, INSTALLATION_ID);
    }

    @Test
    public void publishChange_setsChangedByAttributeOnMessage() throws Exception {
        ChangeEvent event = new ChangeEvent(
                "2026-06-12:BREAKFAST:Eggs",
                ChangeEntityType.MEAL_ENTRY,
                INSTALLATION_ID,
                Instant.now(),
                Collections.singletonMap("date", "2026-06-12"));

        adapter.publishChange(event);

        ArgumentCaptor<PublishRequest> captor = ArgumentCaptor.forClass(PublishRequest.class);
        verify(topics).publish(anyString(), captor.capture());
        PubsubMessage msg = captor.getValue().getMessages().get(0);
        assertEquals(INSTALLATION_ID, msg.getAttributes().get("changedBy"));
    }

    @Test
    public void publishChange_includesEntityTypeAttribute() throws Exception {
        ChangeEvent event = new ChangeEvent(
                "2026-06-12",
                ChangeEntityType.WEIGHT_ENTRY,
                INSTALLATION_ID,
                Instant.now(),
                Collections.singletonMap("weightKg", 74.5));

        adapter.publishChange(event);

        ArgumentCaptor<PublishRequest> captor = ArgumentCaptor.forClass(PublishRequest.class);
        verify(topics).publish(anyString(), captor.capture());
        PubsubMessage msg = captor.getValue().getMessages().get(0);
        assertEquals("WEIGHT_ENTRY", msg.getAttributes().get("entityType"));
    }

    @Test
    public void publishChange_throwsPublishExceptionOnIoFailure() throws Exception {
        when(publishCall.execute()).thenThrow(new IOException("network error"));

        ChangeEvent event = new ChangeEvent(
                "2026-06-12",
                ChangeEntityType.WEIGHT_ENTRY,
                INSTALLATION_ID,
                Instant.now(),
                Collections.singletonMap("weightKg", 74.5));

        assertThrows(PublishException.class, () -> adapter.publishChange(event));
    }

    @Test
    public void publishChange_encodesMsgDataAsBase64() throws Exception {
        ChangeEvent event = new ChangeEvent(
                "entity-1",
                ChangeEntityType.MEAL_ENTRY,
                INSTALLATION_ID,
                Instant.now(),
                Collections.singletonMap("date", "2026-06-12"));

        adapter.publishChange(event);

        ArgumentCaptor<PublishRequest> captor = ArgumentCaptor.forClass(PublishRequest.class);
        verify(topics).publish(anyString(), captor.capture());
        PubsubMessage msg = captor.getValue().getMessages().get(0);
        assertNotNull(msg.getData());
    }
}
