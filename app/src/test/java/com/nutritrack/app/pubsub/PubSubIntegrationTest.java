package com.nutritrack.app.pubsub;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.pubsub.Pubsub;
import com.google.api.services.pubsub.model.AcknowledgeRequest;
import com.google.api.services.pubsub.model.PullRequest;
import com.google.api.services.pubsub.model.PullResponse;
import com.google.api.services.pubsub.model.ReceivedMessage;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.OAuth2Credentials;

import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Live integration test against the real GCP Pub/Sub topic and subscription.
 *
 * Two authentication modes (tried in order):
 *
 *   Mode 1 — pass a token directly (easiest):
 *     1. gcloud auth login
 *     2. TOKEN=$(gcloud auth print-access-token --scopes=https://www.googleapis.com/auth/pubsub)
 *     3. ./gradlew testReleaseUnitTest -Dpubsub.integration=true -Dpubsub.access.token=$TOKEN
 *
 *   Mode 2 — Application Default Credentials (if ADC is configured):
 *     1. gcloud auth application-default login
 *     2. ./gradlew testReleaseUnitTest -Dpubsub.integration=true
 *
 * Must use testReleaseUnitTest (not testDebugUnitTest) — the debug variant has JaCoCo
 * coverage instrumentation enabled which conflicts with the JaCoCo runtime agent.
 *
 * Skipped automatically in normal `./gradlew test` runs.
 */
public class PubSubIntegrationTest {

    private static final String PROJECT_ID = "nutritrack-490120";
    private static final String TOPIC_ID = "Nutritrack-meals";
    private static final String TOPIC_NAME = "projects/" + PROJECT_ID + "/topics/" + TOPIC_ID;
    private static final String SUBSCRIPTION_NAME = "projects/" + PROJECT_ID + "/subscriptions/Nutritrack-meals-sub";
    private static final String TEST_INSTALLATION_ID = "integration-test-sender";
    private static final String LIFECYCLE_INSTALLATION_ID = "integration-test-lifecycle";

    private Pubsub pubsubClient;

    @Before
    public void setUp() throws Exception {
        Assume.assumeTrue(
                "Skipping Pub/Sub integration test — run with -Dpubsub.integration=true to enable",
                System.getProperty("pubsub.integration") != null);

        HttpRequestInitializer requestInitializer = buildRequestInitializer();

        pubsubClient = new Pubsub.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                requestInitializer)
                .setApplicationName("NutriTrack-Integration-Test")
                .build();
    }

    private HttpRequestInitializer buildRequestInitializer() throws Exception {
        String rawToken = System.getProperty("pubsub.access.token");
        if (rawToken != null && !rawToken.isEmpty()) {
            // Mode 1: raw access token passed via -Dpubsub.access.token
            AccessToken accessToken = new AccessToken(rawToken, new Date(Long.MAX_VALUE));
            return new HttpCredentialsAdapter(OAuth2Credentials.create(accessToken));
        }

        // Mode 2: Application Default Credentials
        GoogleCredentials credentials = GoogleCredentials.getApplicationDefault()
                .createScoped(Collections.singletonList("https://www.googleapis.com/auth/pubsub"));
        return new HttpCredentialsAdapter(credentials);
    }

    @Test
    public void publishAndSubscribe_roundTrip_messageReceivedWithCorrectEntityType() throws Exception {
        Map<String, Object> fields = new HashMap<>();
        fields.put("date", "2026-06-12");
        fields.put("entryCount", 3.0);

        ChangeEvent event = new ChangeEvent(
                "test-entity-id-" + System.currentTimeMillis(),
                ChangeEntityType.MEAL_ENTRY,
                TEST_INSTALLATION_ID,
                Instant.now(),
                fields);

        PubSubPublisherAdapter publisher = new PubSubPublisherAdapter(
                pubsubClient, TOPIC_NAME, TEST_INSTALLATION_ID);

        publisher.publishChange(event);

        // Pull and find the message we just published (allow a few attempts for propagation)
        AtomicReference<ReceivedMessage> found = new AtomicReference<>();
        for (int attempt = 0; attempt < 10 && found.get() == null; attempt++) {
            PullResponse response = pubsubClient.projects().subscriptions()
                    .pull(SUBSCRIPTION_NAME, new PullRequest().setMaxMessages(10))
                    .execute();

            List<ReceivedMessage> messages = response.getReceivedMessages();
            if (messages != null) {
                for (ReceivedMessage rm : messages) {
                    Map<String, String> attrs = rm.getMessage().getAttributes();
                    String changedBy = attrs != null ? attrs.get("changedBy") : null;
                    String entityType = attrs != null ? attrs.get("entityType") : null;

                    // Ack every message to keep the subscription clean
                    pubsubClient.projects().subscriptions()
                            .acknowledge(SUBSCRIPTION_NAME,
                                    new AcknowledgeRequest().setAckIds(
                                            Collections.singletonList(rm.getAckId())))
                            .execute();

                    if (TEST_INSTALLATION_ID.equals(changedBy) &&
                            ChangeEntityType.MEAL_ENTRY.name().equals(entityType)) {
                        found.set(rm);
                    }
                }
            }
            if (found.get() == null) Thread.sleep(500);
        }

        assertNotNull("Published message was not received within timeout", found.get());

        Map<String, String> receivedAttrs = found.get().getMessage().getAttributes();
        assertEquals(ChangeEntityType.MEAL_ENTRY.name(), receivedAttrs.get("entityType"));
        assertEquals(TEST_INSTALLATION_ID, receivedAttrs.get("changedBy"));
    }

    @Test
    public void subscriptionLifecycle_create_publish_receive_delete() throws Exception {
        String lifecycleSubName = "projects/" + PROJECT_ID + "/subscriptions/"
                + TOPIC_ID + "-" + LIFECYCLE_INSTALLATION_ID;

        // Create the per-device subscription
        PubSubSubscriberAdapter subscriber = new PubSubSubscriberAdapter(
                pubsubClient, lifecycleSubName, TOPIC_NAME, LIFECYCLE_INSTALLATION_ID, null);
        subscriber.createSubscription();

        try {
            // Publish a message to the topic
            Map<String, Object> fields = new HashMap<>();
            fields.put("date", "2026-06-12");
            ChangeEvent event = new ChangeEvent(
                    "lifecycle-test-" + System.currentTimeMillis(),
                    ChangeEntityType.MEAL_ENTRY,
                    LIFECYCLE_INSTALLATION_ID,
                    Instant.now(),
                    fields);

            PubSubPublisherAdapter publisher = new PubSubPublisherAdapter(
                    pubsubClient, TOPIC_NAME, LIFECYCLE_INSTALLATION_ID);
            publisher.publishChange(event);

            // Pull from the newly created subscription and verify the message arrives
            AtomicReference<ReceivedMessage> found = new AtomicReference<>();
            for (int attempt = 0; attempt < 10 && found.get() == null; attempt++) {
                PullResponse response = pubsubClient.projects().subscriptions()
                        .pull(lifecycleSubName, new PullRequest().setMaxMessages(10))
                        .execute();

                List<ReceivedMessage> messages = response.getReceivedMessages();
                if (messages != null) {
                    for (ReceivedMessage rm : messages) {
                        Map<String, String> attrs = rm.getMessage().getAttributes();
                        String entityType = attrs != null ? attrs.get("entityType") : null;

                        pubsubClient.projects().subscriptions()
                                .acknowledge(lifecycleSubName,
                                        new AcknowledgeRequest().setAckIds(
                                                Collections.singletonList(rm.getAckId())))
                                .execute();

                        if (ChangeEntityType.MEAL_ENTRY.name().equals(entityType)) {
                            found.set(rm);
                        }
                    }
                }
                if (found.get() == null) Thread.sleep(500);
            }

            assertNotNull("Message was not received on newly created subscription", found.get());

        } finally {
            // Delete the subscription whether or not the assertions passed
            subscriber.deleteSubscription();
        }
    }
}
