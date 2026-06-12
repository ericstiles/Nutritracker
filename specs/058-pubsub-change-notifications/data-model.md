# Data Model: Pub/Sub Change Notifications

**Feature**: 058-pubsub-change-notifications
**Date**: 2026-06-11

---

## Domain Entities

### ChangeEvent

The core domain object carried through the system, from publication to inbound handling.

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `entityId` | `String` | Yes | Unique identifier for the changed entity. For meal/workout/weight entries, this is the local SQLite row ID as a string. For food list items, the food name (unique in the list). |
| `entityType` | `ChangeEntityType` | Yes | Enum discriminator — determines which handler processes the event. |
| `changedBy` | `String` | Yes | The app-installation UUID of the publishing app. Used for self-echo filtering. |
| `occurredAt` | `Instant` | Yes | ISO-8601 timestamp when the change occurred, set by the publisher. |
| `changedFields` | `Map<String, Object>` | Yes | Delta of changed field values. Keys are field names; values are the new values. See per-entity field lists below. |

### ChangeEntityType (enum)

| Value | Corresponding Domain Object | Affected Table |
|---|---|---|
| `MEAL_ENTRY` | `FoodEntry` | `food_entries` |
| `WORKOUT_ENTRY` | `WorkoutEntry` | `workout_entries` |
| `WEIGHT_ENTRY` | `WeightEntry` | `daily_snapshots` |
| `FOOD_LIST_ITEM` | `NewFoodListEntry` / `Food` | `food_list` |

---

## changedFields Payloads Per Entity Type

### MEAL_ENTRY

| Key | Type | Description |
|-----|------|-------------|
| `date` | `String` | Date of the meal entry (YYYY-MM-DD) |
| `mealCategory` | `String` | One of: BREAKFAST, LUNCH, DINNER, SNACK |
| `foodName` | `String` | Name of the food item |
| `servings` | `Double` | Number of servings consumed |
| `calories` | `Double` | Total calories for this entry |
| `protein` | `Double` | Grams of protein |
| `fat` | `Double` | Grams of fat |
| `carbs` | `Double` | Grams of carbohydrates |
| `netCarbs` | `Double` | Net carbohydrates (carbs minus fibre) |

### WORKOUT_ENTRY

| Key | Type | Description |
|-----|------|-------------|
| `date` | `String` | Date of the workout (YYYY-MM-DD) |
| `workoutType` | `String` | Workout category / name |
| `durationMinutes` | `Integer` | Duration in minutes |
| `savedAt` | `String` | ISO-8601 timestamp when the workout was saved |

### WEIGHT_ENTRY

| Key | Type | Description |
|-----|------|-------------|
| `date` | `String` | Date the weight was recorded (YYYY-MM-DD) |
| `weightKg` | `Double` | Body weight in kilograms |

### FOOD_LIST_ITEM

| Key | Type | Description |
|-----|------|-------------|
| `name` | `String` | Food item name (unique identifier in food list) |
| `calories` | `Double` | Calories per serving |
| `protein` | `Double` | Grams of protein per serving |
| `fat` | `Double` | Grams of fat per serving |
| `carbs` | `Double` | Grams of carbohydrates per serving |
| `netCarbs` | `Double` | Net carbs per serving |
| `defaultServings` | `Double` | Default serving size |

---

## Pub/Sub Message Envelope

The `ChangeEvent` is serialized to JSON and placed in the Pub/Sub message `data` field. The `changedBy` UUID is also stamped as a message **attribute** (separate from the data payload) to enable server-side filtering without deserializing the body.

```
PubsubMessage {
  data: base64( json(ChangeEvent) )
  attributes: {
    "changedBy": "<installation-uuid>",
    "entityType": "<MEAL_ENTRY|WORKOUT_ENTRY|WEIGHT_ENTRY|FOOD_LIST_ITEM>"
  }
  messageId: "<system-assigned>"   ← used for deduplication
}
```

---

## Persistence: App-Installation UUID

| Store | Key | Value |
|---|---|---|
| `nutritrack_settings` SharedPreferences | `app_installation_id` | `UUID.randomUUID().toString()` — generated once on first run |

The UUID is read by `InstallationIdProvider` and injected into both the publisher adapter (stamps `changedBy`) and the subscriber adapter (filters inbound messages).

---

## In-Memory Deduplication State

| Structure | Type | Capacity | Lifecycle |
|---|---|---|---|
| `seenMessageIds` | `LinkedHashSet<String>` | 100 entries (oldest evicted) | Lives in `PubSubSubscriberAdapter`; reset on process restart |

No SQLite schema changes are required for this feature.

---

## Entity Identity Rules

- `entityId` for `MEAL_ENTRY`: Composite string `"<date>:<mealCategory>:<foodName>"` — uniquely identifies an entry within a day and category.
- `entityId` for `WORKOUT_ENTRY`: Composite string `"<date>:<workoutType>:<savedAt>"` — timestamp disambiguates same-day same-type entries.
- `entityId` for `WEIGHT_ENTRY`: The date string `"<YYYY-MM-DD>"` — one weight entry per day.
- `entityId` for `FOOD_LIST_ITEM`: The food item name — unique in the food list.
