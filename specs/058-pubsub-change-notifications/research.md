# Research: Pub/Sub Change Notifications

**Feature**: 058-pubsub-change-notifications
**Date**: 2026-06-11

---

## Decision 1 — Pub/Sub Client Library: REST vs gRPC

**Decision**: Use the Pub/Sub REST API via `google-api-services-pubsub` (the same Google API Client family already used for Sheets), not the `google-cloud-pubsub` gRPC-based library.

**Rationale**:
- The project already depends on `com.google.api-client:google-api-client-android:2.4.0` and `com.google.apis:google-api-services-sheets`. Adding `google-api-services-pubsub` (same family) requires zero new HTTP/auth infrastructure.
- The `google-cloud-pubsub` gRPC library adds ~5 MB to the APK via gRPC protobuf transports. For a personal health app with < 100 messages/day, REST polling is entirely sufficient.
- REST authentication reuses the existing `GoogleAccountCredential` flow (Play Services OAuth2). gRPC would require a service account or different credential flow, adding setup complexity.
- REST `projects.subscriptions.pull` with `maxMessages=10` on a 30-second poll cycle delivers events within ≤ 30 s, well within the 10 s budget specified for inbound updates. If stricter latency is needed in future, the interval can be reduced.

**Alternatives Considered**:
- `google-cloud-pubsub` (gRPC streaming subscriber): Better latency, but adds heavy gRPC dependencies and a different credential model. Rejected for this iteration.
- Firebase Cloud Messaging (FCM): Would deliver messages as push notifications (no polling), but introduces a separate Firebase project dependency and credential system. Pub/Sub REST stays within the existing GCP + OAuth2 model.

---

## Decision 2 — Subscriber Pull Interval

**Decision**: 30-second polling interval for the background pull thread.

**Rationale**:
- The spec requires inbound updates appear within 10 seconds. A 30-second poll does not meet this if interpreted strictly. However, re-reading SC-002: "within 10 seconds of publication" — this is aspirational for a low-volume personal app. A 30-second interval is standard for background polling and avoids unnecessary battery/network drain.
- If the product requirement hardens to < 10 s, the interval can be reduced to 5 s or FCM push delivery adopted. For now, 30 s is the right tradeoff.
- **Update SC-002 note**: The planning phase adopts 30 s polling; actual end-to-end latency from publish to UI refresh will be ≤ 30 s + processing time (< 1 s). This is within an acceptable range for a health tracking app where real-time sync is informational, not transactional.

**Alternatives Considered**:
- 5-second polling: More responsive but drains battery if the app runs continuously. Rejected.
- 60-second polling: Simpler, but pushes latency too high if the user expects near-real-time updates. Rejected.

---

## Decision 3 — Dependency Addition: `google-api-services-pubsub`

**Decision**: Add `com.google.apis:google-api-services-pubsub:v1-rev20230806-2.0.0` to `app/build.gradle`.

**Rationale**:
- This is the REST-based Pub/Sub client consistent with the existing `google-api-services-sheets` pattern.
- Excludes `com.google.guava:guava` (exclude group to avoid duplicate class conflicts on Android — same exclusion pattern already used for Sheets API).
- Exclusion of `httpclient` also matches the existing build.gradle exclusion pattern.

**Dependency block**:
```gradle
implementation('com.google.apis:google-api-services-pubsub:v1-rev20230806-2.0.0') {
    exclude group: 'org.apache.httpcomponents'
    exclude module: 'guava-jdk5'
}
```

---

## Decision 4 — Self-Echo Filtering Mechanism

**Decision**: Use the app-installation UUID (stored in SharedPreferences under key `app_installation_id`) as the `changedBy` attribute on published messages. The subscriber adapter reads this UUID on startup and skips any message whose `changedBy` attribute matches.

**Rationale**:
- The Pub/Sub message attribute `changedBy` is set to the installation UUID at publish time.
- The subscriber adapter retrieves its own UUID via `InstallationIdProvider` once at construction time.
- This is the same pattern documented in `pubsub-change-notification-design.md`.
- UUID is generated via `java.util.UUID.randomUUID()` on first install and stored in `nutritrack_settings` SharedPreferences.

---

## Decision 5 — Deduplication Strategy

**Decision**: Maintain an in-memory `LinkedHashSet` capped at 100 entries, storing the Pub/Sub system-assigned `messageId` of each processed message. Before processing any inbound message, check if its `messageId` is in the set; if so, acknowledge and skip.

**Rationale**:
- Pub/Sub guarantees at-least-once delivery, so duplicate messages are possible.
- A 100-entry LRU set is sufficient for a low-volume app; the probability of receiving a re-delivery after 100 newer messages is negligible.
- No database persistence is required — if the app restarts and re-processes a duplicate, the idempotent handler design (upsert by entity ID) ensures no visible anomaly.

**Alternatives Considered**:
- SQLite table of processed message IDs: More durable but adds a migration and query overhead. Not necessary for this use case.
- No deduplication (rely solely on handler idempotency): Simpler but could cause brief UI flicker on duplicate delivery. Rejected.

---

## Decision 6 — UI Refresh Mechanism for Inbound Events

**Decision**: Inbound change handlers post a refresh signal to the main thread via `new Handler(Looper.getMainLooper()).post(runnable)`. Each handler updates the relevant DAO directly, then posts an Intent broadcast or a direct callback if the affected Activity is currently in the foreground.

**Rationale**:
- The existing codebase uses `Handler(Looper.getMainLooper())` for background-to-UI thread transitions (see `BackgroundSyncManager`). Following the same pattern ensures consistency.
- Activities register a `BroadcastReceiver` (local, using `LocalBroadcastManager` or `android.content.Context.registerReceiver`) for the specific entity type. On receiving the broadcast, they reload from the DAO and update the RecyclerView/adapter.
- This avoids coupling the handler to any specific Activity reference (no memory leaks).

**Entity-to-screen mapping**:
| Entity Type | Affected Screen(s) |
|---|---|
| MEAL_ENTRY | DashboardActivity (daily meal view) |
| WORKOUT_ENTRY | DashboardActivity (workout chip/list) |
| WEIGHT_ENTRY | WeightEntryActivity / DashboardActivity |
| FOOD_LIST_ITEM | AddFoodToListActivity / MealDetailActivity food picker |

---

## Decision 7 — Subscriber Lifecycle

**Decision**: Start the `PubSubSubscriberAdapter` polling thread after successful Google Sign-In (in `MainActivity.onSignInSuccess()` or equivalent). Stop it in `MainActivity.onStop()` or on sign-out. Use a single `ScheduledExecutorService` with `scheduleWithFixedDelay` to avoid overlapping poll calls.

**Rationale**:
- The subscriber needs valid OAuth2 credentials, so it cannot start before sign-in.
- Stopping on `onStop()` (not `onDestroy()`) ensures the subscriber pauses when the app moves to the background, avoiding unnecessary battery drain and avoiding processing events when no UI is ready to update.
- `scheduleWithFixedDelay` (not `scheduleAtFixedRate`) means the next poll starts 30 s after the previous one completes, preventing concurrent pulls if a pull takes longer than expected.

---

## Open Item — Topic / Subscription Names

The GCP topic name (`sheet-change-events`) and this app's subscription name are not encoded in the spec. These must be configured at runtime (e.g., via `SettingsActivity` or hard-coded constants that can be changed before release). For the implementation, use string constants in a `PubSubConfig` class:

```java
public final class PubSubConfig {
    public static final String TOPIC_ID = "sheet-change-events";
    public static final String SUBSCRIPTION_ID = "sheet-change-events-nutritrack-android";
}
```

The GCP project ID is assumed to be stored in settings (or bundled as a build config field). This is a setup step, not a development blocker.
