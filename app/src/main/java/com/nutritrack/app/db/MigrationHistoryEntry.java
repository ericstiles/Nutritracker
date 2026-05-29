package com.nutritrack.app.db;

public class MigrationHistoryEntry {
    public final int version;
    public final String description;
    public final String appliedAt;

    public MigrationHistoryEntry(int version, String description, String appliedAt) {
        this.version = version;
        this.description = description;
        this.appliedAt = appliedAt;
    }
}
