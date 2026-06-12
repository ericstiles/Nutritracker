package com.nutritrack.app.pubsub;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;

public final class ChangeEvent {
    private final String entityId;
    private final ChangeEntityType entityType;
    private final String changedBy;
    private final Instant occurredAt;
    private final Map<String, Object> changedFields;

    public ChangeEvent(String entityId, ChangeEntityType entityType, String changedBy,
                       Instant occurredAt, Map<String, Object> changedFields) {
        this.entityId = entityId;
        this.entityType = entityType;
        this.changedBy = changedBy;
        this.occurredAt = occurredAt;
        this.changedFields = Collections.unmodifiableMap(changedFields);
    }

    public String getEntityId() { return entityId; }
    public ChangeEntityType getEntityType() { return entityType; }
    public String getChangedBy() { return changedBy; }
    public Instant getOccurredAt() { return occurredAt; }
    public Map<String, Object> getChangedFields() { return changedFields; }
}
