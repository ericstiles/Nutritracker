package com.nutritrack.app.pubsub;

public final class PubSubConfig {
    public static String PROJECT_ID = "";
    public static final String TOPIC_ID = "sheet-change-events";
    public static final String SUBSCRIPTION_ID = "sheet-change-events-nutritrack-android";

    private PubSubConfig() {}

    public static String topicName() {
        return "projects/" + PROJECT_ID + "/topics/" + TOPIC_ID;
    }

    public static String subscriptionName() {
        return "projects/" + PROJECT_ID + "/subscriptions/" + SUBSCRIPTION_ID;
    }
}
