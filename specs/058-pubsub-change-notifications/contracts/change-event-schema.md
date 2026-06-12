# Contract: ChangeEvent Message Schema

**Feature**: 058-pubsub-change-notifications
**Version**: 1.0
**Date**: 2026-06-11

---

## Overview

All Pub/Sub messages published by the NutriTrack Android app conform to this schema. Other apps subscribing to the shared topic must be able to parse messages in this format.

---

## Message Structure

### Attributes (message-level, not in JSON body)

| Attribute Key | Type | Required | Description |
|---|---|---|---|
| `changedBy` | string | Yes | App-installation UUID of the publishing app |
| `entityType` | string | Yes | One of: `MEAL_ENTRY`, `WORKOUT_ENTRY`, `WEIGHT_ENTRY`, `FOOD_LIST_ITEM` |

### Data Payload (JSON, base64-encoded in `data` field)

```json
{
  "entityId":     "<string>",
  "entityType":   "<MEAL_ENTRY|WORKOUT_ENTRY|WEIGHT_ENTRY|FOOD_LIST_ITEM>",
  "changedBy":    "<installation-uuid-string>",
  "occurredAt":   "<ISO-8601 instant, e.g. 2026-06-11T14:30:00Z>",
  "changedFields": {
    "<fieldName>": "<value>"
  }
}
```

---

## Example Messages

### MEAL_ENTRY

```json
{
  "entityId":   "2026-06-11:BREAKFAST:Greek Yogurt",
  "entityType": "MEAL_ENTRY",
  "changedBy":  "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "occurredAt": "2026-06-11T08:45:00Z",
  "changedFields": {
    "date":         "2026-06-11",
    "mealCategory": "BREAKFAST",
    "foodName":     "Greek Yogurt",
    "servings":     1.0,
    "calories":     100.0,
    "protein":      17.0,
    "fat":          0.7,
    "carbs":        6.0,
    "netCarbs":     6.0
  }
}
```

### WEIGHT_ENTRY

```json
{
  "entityId":   "2026-06-11",
  "entityType": "WEIGHT_ENTRY",
  "changedBy":  "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "occurredAt": "2026-06-11T07:00:00Z",
  "changedFields": {
    "date":     "2026-06-11",
    "weightKg": 74.5
  }
}
```

### WORKOUT_ENTRY

```json
{
  "entityId":   "2026-06-11:Burpees:2026-06-11T18:00:00Z",
  "entityType": "WORKOUT_ENTRY",
  "changedBy":  "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "occurredAt": "2026-06-11T18:00:00Z",
  "changedFields": {
    "date":            "2026-06-11",
    "workoutType":     "Burpees",
    "durationMinutes": 20,
    "savedAt":         "2026-06-11T18:00:00Z"
  }
}
```

### FOOD_LIST_ITEM

```json
{
  "entityId":   "Cottage Cheese",
  "entityType": "FOOD_LIST_ITEM",
  "changedBy":  "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "occurredAt": "2026-06-11T12:00:00Z",
  "changedFields": {
    "name":            "Cottage Cheese",
    "calories":        98.0,
    "protein":         11.0,
    "fat":             4.3,
    "carbs":           3.4,
    "netCarbs":        3.4,
    "defaultServings": 1.0
  }
}
```

---

## Versioning

This schema is version 1.0. Future changes that add optional fields are backward-compatible. Subscribers MUST tolerate unknown fields gracefully (deserialise to `Map<String, Object>` and ignore unrecognised keys). Breaking changes require a version bump and coordinated rollout across all subscriber apps.

---

## Validation Rules for Publishers

1. `entityId` MUST NOT be null or empty.
2. `entityType` MUST be one of the four defined enum values.
3. `changedBy` MUST be a valid UUID string (non-null, non-empty).
4. `occurredAt` MUST be a valid ISO-8601 instant string.
5. `changedFields` MUST NOT be null and MUST contain at least one entry.
6. The `changedBy` attribute MUST be set on the message attributes (not only in the JSON body) to enable server-side or subscriber-side self-echo filtering without full JSON deserialization.
