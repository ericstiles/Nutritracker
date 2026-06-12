# Quickstart: Pub/Sub Change Notifications

**Feature**: 058-pubsub-change-notifications
**Date**: 2026-06-11

---

## Prerequisites

1. A Google Cloud project with the Pub/Sub API enabled.
2. A service account (or user account) with `roles/pubsub.publisher` and `roles/pubsub.subscriber` on the project.
3. The Pub/Sub topic `sheet-change-events` created.
4. A subscription `sheet-change-events-nutritrack-android` created on that topic.

### GCP Setup (one-time)

```bash
# Enable Pub/Sub API
gcloud services enable pubsub.googleapis.com

# Create shared topic (if not exists)
gcloud pubsub topics create sheet-change-events

# Create this app's subscription
gcloud pubsub subscriptions create sheet-change-events-nutritrack-android \
  --topic=sheet-change-events \
  --ack-deadline=60
```

---

## Configuration

Add the GCP project ID to the app. For development, hard-code in `PubSubConfig.java`:

```java
public final class PubSubConfig {
    public static final String PROJECT_ID    = "your-gcp-project-id";
    public static final String TOPIC_ID      = "sheet-change-events";
    public static final String SUBSCRIPTION_ID = "sheet-change-events-nutritrack-android";
}
```

For production, surface `PROJECT_ID` as a user-configurable setting in `SettingsActivity` alongside the existing Spreadsheet ID setting.

---

## Gradle Dependency

Add to `app/build.gradle` in the `dependencies` block:

```gradle
implementation('com.google.apis:google-api-services-pubsub:v1-rev20230806-2.0.0') {
    exclude group: 'org.apache.httpcomponents'
    exclude module: 'guava-jdk5'
}
```

---

## Running the App Locally

1. Sign in with a Google account that has access to the GCP project.
2. The subscriber starts polling automatically after sign-in (30 s interval).
3. Save a meal entry and trigger a push — check Logcat for `PubSubPublisher` and `BackgroundSyncManager` tags.
4. To test the subscriber: use the GCP console to publish a synthetic message to `sheet-change-events` and watch Logcat for `PubSubSubscriber` and `MealChangeHandler` tags.

---

## Manual End-to-End Test Plan

### Test 1 — Meal publish + Sheets write

1. Open the app, navigate to the daily meal view for today.
2. Add a food entry to Breakfast.
3. Tap "Push to Sheets".
4. **Expected**: Toast "Synced" appears; entry visible in Google Sheets within 5 s.
5. **Logcat check**: `PubSubPublisher: published messageId=<id>` then `BackgroundSyncManager: sync SUCCESS`.

### Test 2 — Publish failure blocks Sheets write

1. Disable network (Airplane Mode) on the device.
2. Add a food entry and tap "Push to Sheets".
3. **Expected**: Toast "Sync failed — could not notify other apps" appears; entry NOT written to Sheets.
4. Re-enable network; no automatic retry (by design for this iteration).

### Test 3 — Self-echo filter

1. Add a food entry and push to Sheets (with network enabled).
2. Watch `DashboardActivity` — the meal list should NOT reload or flash.
3. **Logcat check**: `PubSubSubscriber: skipping self-originated message changedBy=<own-uuid>`.

### Test 4 — Inbound event from another client

1. From the GCP console, publish a synthetic `MEAL_ENTRY` message to `sheet-change-events`:
   ```json
   {
     "entityId": "2026-06-11:LUNCH:Test Food",
     "entityType": "MEAL_ENTRY",
     "changedBy": "00000000-0000-0000-0000-000000000001",
     "occurredAt": "2026-06-11T12:00:00Z",
     "changedFields": {
       "date": "2026-06-11",
       "mealCategory": "LUNCH",
       "foodName": "Test Food",
       "servings": 1.0,
       "calories": 200.0,
       "protein": 10.0,
       "fat": 5.0,
       "carbs": 20.0,
       "netCarbs": 20.0
     }
   }
   ```
   Set attribute `changedBy=00000000-0000-0000-0000-000000000001` (different from this device's UUID).
2. Wait up to 30 s (next poll cycle).
3. **Expected**: Lunch section in DashboardActivity shows "Test Food" without requiring a manual refresh.

### Test 5 — Weight entry local persistence on publish failure

1. Disable network.
2. Enter a weight value and save.
3. **Expected**: Weight saved to local database immediately; non-blocking Toast warns "Could not notify other apps".
4. Re-enable network; confirm the weight entry is still in the local database.

---

## Logcat Tags

| Tag | Component |
|-----|-----------|
| `PubSubPublisher` | `PubSubPublisherAdapter` |
| `PubSubSubscriber` | `PubSubSubscriberAdapter` |
| `ChangeEventRouter` | `ChangeEventRouter` |
| `MealChangeHandler` | `MealChangeHandler` |
| `WorkoutChangeHandler` | `WorkoutChangeHandler` |
| `WeightChangeHandler` | `WeightChangeHandler` |
| `FoodListChangeHandler` | `FoodListChangeHandler` |
| `MealSyncService` | `MealSyncService` |
| `WorkoutSyncService` | `WorkoutSyncService` |
| `WeightSyncService` | `WeightSyncService` |
| `FoodListSyncService` | `FoodListSyncService` |
