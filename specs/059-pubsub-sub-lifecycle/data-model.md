# Data Model: Pub/Sub Subscription Lifecycle Management

## Entities

### DeviceSubscription (GCP-side resource, no local persistence)

Represents the per-device pull subscription in Google Cloud Pub/Sub.

| Attribute | Type | Description |
|-----------|------|-------------|
| name | String | Full resource path: `projects/{projectId}/subscriptions/{TOPIC_ID}-{installationId}` |
| topic | String | Full topic path: `projects/{projectId}/topics/{TOPIC_ID}` |
| expirationPolicy.ttl | String | `"2678400s"` (31 days) — auto-deletes after this period of inactivity |

**Identity rule**: Name is derived at runtime from `PubSubConfig.PROJECT_ID` + `PubSubConfig.TOPIC_ID` + `InstallationIdProvider.getInstallationId()`. Never persisted locally — recomputed on each app launch.

**Lifecycle**:
- `CREATED` → on successful sign-in (or already exists → treated as CREATED)
- `ACTIVE` → while app is signed in and polling
- `DELETED` → on sign-out (best-effort)
- `EXPIRED` → GCP auto-deletes after 31 days of inactivity (handles uninstall-without-sign-out case)

---

## Removed Configuration

The following static configuration is removed by this feature (replaced by dynamic per-device naming):

| Removed | Replaced by |
|---------|-------------|
| `PubSubConfig.SUBSCRIPTION_ID` | `PubSubConfig.subscriptionName(installationId)` |
| `local.properties: pubsub.subscriptionId` | Computed at runtime |
| `BuildConfig.PUBSUB_SUBSCRIPTION_ID` | Not generated |

---

## No Local Persistence Changes

This feature adds no new SQLite tables, SharedPreferences keys, or local storage. The installation UUID already stored in `nutritrack_runtime` SharedPreferences (by `InstallationIdProvider`) is the only identifier needed.
