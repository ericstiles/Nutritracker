package com.nutritrack.app.model;

import java.util.List;

public class CleanupResult {

    private final List<String> deletedTabs;
    private final List<String> failedTabs;
    private final int totalAttempted;

    public CleanupResult(List<String> deletedTabs, List<String> failedTabs, int totalAttempted) {
        this.deletedTabs = deletedTabs;
        this.failedTabs = failedTabs;
        this.totalAttempted = totalAttempted;
    }

    public List<String> getDeletedTabs() {
        return deletedTabs;
    }

    public List<String> getFailedTabs() {
        return failedTabs;
    }

    public int getTotalAttempted() {
        return totalAttempted;
    }

    public int getDeletedCount() {
        return deletedTabs.size();
    }

    public int getFailedCount() {
        return failedTabs.size();
    }

    public boolean hasFailures() {
        return !failedTabs.isEmpty();
    }
}
