package com.nutritrack.app.pubsub;

import com.nutritrack.app.BuildConfig;

public final class PubSubConfig {
    public static String PROJECT_ID = "";
    public static final String TOPIC_ID = BuildConfig.PUBSUB_TOPIC_ID;

    private PubSubConfig() {}

    public static String topicName() {
        return "projects/" + PROJECT_ID + "/topics/" + TOPIC_ID;
    }

    public static String subscriptionName(String installationId) {
        return "projects/" + PROJECT_ID + "/subscriptions/" + TOPIC_ID + "-" + installationId;
    }
}
