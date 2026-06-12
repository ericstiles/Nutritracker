package com.nutritrack.app.pubsub;

public interface ChangeNotificationPort {
    void publishChange(ChangeEvent event) throws PublishException;
}
