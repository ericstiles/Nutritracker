package com.nutritrack.app.pubsub;

public interface RemoteMealSyncPort {
    void syncForDate(String sqliteDate);
}
