# Feature Specification: Pub/Sub Change Notifications

**Feature Branch**: `058-pubsub-change-notifications`
**Created**: 2026-06-11
**Status**: Draft
**Input**: User description: "Integrate Google Cloud Pub/Sub change notifications into the Android app as both publisher and subscriber. When the app writes data (weight entries, workout entries, daily meal entries, or adding a food item to the meal list), publish a ChangeEvent to the shared Pub/Sub topic before (or immediately after) pushing to Google Sheets, and only push to Sheets on successful publish. When the app receives a Pub/Sub message published by another client, apply the change to the relevant local SQLite tables, in-memory models, and refresh the affected UI screens. Self-originated messages must be filtered out."

---

## Clarifications

### Session 2026-06-11

- Q: Should the notification include a publisher-generated unique ID, or should the app rely on the message bus's system-assigned message ID for deduplication? → A: Use the system-assigned message ID provided by the delivery bus — no extra field in the event payload; the subscriber handler uses this ID to detect and discard re-deliveries.
- Q: What should the sender identifier be? → A: App-installation UUID — generated once on first install and stored in local settings; stable, private, not tied to any account.
- Q: When a food list item is added, should a successful notification publish also trigger a write to the shared remote store? → A: Yes — publish then write to Sheets, same pattern as meals and workouts.

---

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Meal Entry Syncs via Change Notification (Priority: P1)

When a user saves their daily meal entries and chooses to push them to the shared data store, the app first announces the change to all connected apps before completing the write. Other apps are immediately aware a meal change occurred without polling.

**Why this priority**: Meal logging is the most frequent data operation in the app and is the primary source of shared data that other clients need to react to.

**Independent Test**: Can be fully tested by logging a breakfast entry and triggering a push — the entry is saved to the shared data store only if the change notification was published successfully, and other connected apps reflect the change without requiring a manual refresh.

**Acceptance Scenarios**:

1. **Given** the user has entered breakfast items, **When** the user pushes the day's meals, **Then** a change notification is published for the meal data before it is written to the shared store.
2. **Given** the change notification publishes successfully, **When** the shared store write completes, **Then** the local record is marked as synced.
3. **Given** the change notification fails to publish, **When** the user attempts to push meals, **Then** the shared store write is skipped and the user sees a clear error message indicating the sync did not complete.
4. **Given** a meal change notification arrives from another client, **When** the app is active, **Then** the meal data visible on the relevant screen updates automatically without requiring a manual refresh.

---

### User Story 2 — Weight Entry Change Notification (Priority: P2)

When the user saves a body weight entry, the app immediately records it locally (as it does today) and also notifies other connected apps that a weight update occurred.

**Why this priority**: Weight tracking is a high-value health metric that needs to be immediately available across apps. The current local-save behaviour is preserved; the notification is additive.

**Independent Test**: Can be tested by entering a weight value — the entry saves immediately and a change notification is sent. Other clients see the new weight entry without polling.

**Acceptance Scenarios**:

1. **Given** the user enters a weight value and saves, **When** the save action completes, **Then** the entry is persisted locally and a change notification is published for the weight entry.
2. **Given** the notification publish fails, **When** the weight save is triggered, **Then** the local save still succeeds (weight entry is never lost), and a non-blocking warning informs the user the cross-app notification failed.
3. **Given** a weight change notification arrives from another client, **When** the app processes it, **Then** the local weight data and the weight-related UI reflect the inbound change.

---

### User Story 3 — Workout Entry Syncs via Change Notification (Priority: P3)

When the user logs a workout and pushes it to the shared data store, a change notification is published first. Only if the notification succeeds does the data get written remotely.

**Why this priority**: Workout data is written less frequently than meals but follows the same publish-then-write pattern. Consistency across all data types reduces edge cases.

**Independent Test**: Can be tested by logging a workout entry and triggering a push — the workout appears in the shared store only after a successful notification publish.

**Acceptance Scenarios**:

1. **Given** the user logs a workout, **When** the push to the shared store is triggered, **Then** a change notification is published for the workout entry before the remote write.
2. **Given** the change notification succeeds, **When** the remote write completes, **Then** the workout is visible in the shared store.
3. **Given** a workout change notification arrives from another client, **When** the app processes it, **Then** the local workout list updates to reflect the inbound entry.

---

### User Story 4 — Food List Item Add Triggers Change Notification (Priority: P4)

When the user adds a new food item to the list of food entries available for meal selection, a change notification is published so other connected apps can update their local food lists.

**Why this priority**: The food list is a shared reference catalogue. When one app adds an item, other apps should see it without a full resync.

**Independent Test**: Can be tested by adding a new food item — the notification is published immediately after the item is saved locally, and another client running simultaneously reflects the new item in its food list.

**Acceptance Scenarios**:

1. **Given** the user adds a new food item to the meal food list, **When** the item is saved, **Then** a change notification is published for the new food list entry.
2. **Given** a food list change notification arrives from another client, **When** the app processes it, **Then** the local food list is updated and the change is visible the next time the food picker is opened.
3. **Given** the notification publish fails on food list item add, **Then** the shared store write is skipped, the item is still saved locally, and the user is informed the sync did not complete.

---

### User Story 5 — Incoming Change Notifications Applied Without User Action (Priority: P5)

When another client publishes a change notification, the app receives and processes it in the background, updating local data and refreshing any on-screen views that display the affected data.

**Why this priority**: This is the subscriber half of the feature. Without it, other apps' changes are invisible until the user manually refreshes.

**Independent Test**: Can be tested by publishing a synthetic change event from a second device — the app under test updates the corresponding screen without the user touching it.

**Acceptance Scenarios**:

1. **Given** a change notification arrives from a different client, **When** the app is open on a screen showing the affected data, **Then** the screen refreshes to show the updated data within a few seconds.
2. **Given** a change notification is from the same device that published it (self-originated), **When** the app would otherwise process it, **Then** the message is silently discarded and no duplicate update is applied.
3. **Given** a change notification arrives for an entity type the app does not recognise, **When** the message is processed, **Then** it is acknowledged and discarded without error.
4. **Given** processing an inbound change notification fails (e.g., data is malformed), **When** the error occurs, **Then** the message delivery system is signalled to retry, and no partial update is applied.

---

### Edge Cases

- What happens when the app is offline when a change notification arrives? Missed messages are replayed from the message retention window on reconnect; the app reconciles against the shared data store on restart if the retention window has expired.
- What happens when the same change is delivered more than once? All inbound handlers must be idempotent — applying the same change twice produces the same result as applying it once.
- What happens when the shared data store write fails after a successful notification publish? The notification cannot be un-sent; the app retries the store write and surfaces an error to the user if it cannot succeed.
- What happens when the user exits the app before a pending notification publish completes? The pending publish is abandoned; on next open, any un-synced local data is flagged for retry.
- What happens when two clients publish changes to the same entity at nearly the same time? The last write wins at the shared store level; message ordering is not guaranteed by default.

---

## Requirements *(mandatory)*

### Functional Requirements

**Publisher side:**

- **FR-001**: The app MUST publish a change notification for each of the following write operations before writing to the shared remote data store: saving daily meal entries, saving a workout entry, saving a body weight entry, adding a food item to the meal food list. All four operation types follow the same publish-then-write pattern.
- **FR-002**: The app MUST only write data to the shared remote store after a change notification has been successfully published for that write.
- **FR-003**: For weight entry saves, the app MUST always persist the entry locally regardless of notification publish outcome, and MUST display a non-blocking warning if the publish fails.
- **FR-004**: For meal, workout, and food-list item writes, the app MUST display a clear error to the user and skip the shared remote store write if the notification publish fails.
- **FR-005**: Each published change notification MUST carry a stable sender identifier so the receiving app can determine whether the notification originated from itself. The sender identifier MUST be an app-installation UUID generated once on first install and stored in local settings; it MUST NOT be a user account identifier or device hardware ID.

**Subscriber side:**

- **FR-006**: The app MUST listen for incoming change notifications in the background while the app is running.
- **FR-007**: The app MUST discard any change notification whose sender identifier matches the current app's own identifier without processing it.
- **FR-008**: On receiving a valid inbound change notification, the app MUST apply the change to the relevant local data and update any on-screen views currently displaying the affected data.
- **FR-009**: Inbound change notification processing MUST be idempotent — processing the same notification more than once MUST NOT produce duplicate entries or inconsistent state. The app MUST use the system-assigned message ID provided by the delivery bus as the deduplication key; no additional unique ID field is required in the notification payload.
- **FR-010**: If processing an inbound notification fails, the app MUST signal the message delivery system to retry delivery; it MUST NOT silently drop the message.
- **FR-011**: Unrecognised entity types in inbound notifications MUST be acknowledged and discarded without crashing or showing an error to the user.

**Change event content:**

- **FR-012**: Every change notification MUST include: a unique entity identifier, the entity type (one of: meal entry, workout entry, weight entry, food list item), the sender identifier, the timestamp of the change, and the set of changed field values.

### Key Entities

- **Change Notification**: An event broadcast when app data is created or modified. Contains entity type, entity identity, sender, timestamp, and the specific fields that changed.
- **Entity Types**: The four data domains that generate notifications — meal entry, workout entry, weight entry, food list item.
- **Sender Identity**: A UUID generated once on first install and stored in local settings. Stamped on every outbound notification; compared against the incoming sender field to filter self-originated messages.
- **Inbound Change Handler**: The app-side component that receives, validates, and applies incoming notifications to local data and live UI.

---

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: When a user saves a meal, workout, or weight entry, the change notification is published and the remote write completes within 5 seconds of the user's save action under normal network conditions.
- **SC-002**: When another client publishes a change notification, the app reflects the updated data on any active screen within 10 seconds of publication, without the user taking any manual action.
- **SC-003**: 100% of write operations that fail at the notification publish step do NOT result in data being written to the shared remote store (no partial syncs).
- **SC-004**: Weight entries are never lost due to a notification publish failure — local persistence succeeds in 100% of cases regardless of notification outcome.
- **SC-005**: Processing the same inbound change notification two or more times produces no duplicate records or visible UI anomalies (idempotency verified).
- **SC-006**: Self-originated notifications are never applied — 0% of the app's own published notifications trigger a local update.
- **SC-007**: The feature introduces no visible latency increase to the user's save interaction — the UI acknowledgement for a save appears within the same time window as before this feature was added.

---

## Assumptions

- The shared remote data store (Google Sheets) and the message bus share the same project and credentials already configured in the app.
- A topic and at least one subscription for this app already exist or will be provisioned as part of delivery.
- The app has network access to both the message bus and the shared store when publishing; offline queueing beyond best-effort local persistence is out of scope.
- Message ordering is not guaranteed; handlers must not assume updates arrive in chronological order.
- Message retention in the bus is sufficient to cover brief offline periods; if the app is offline longer, reconciliation from the shared store on restart is acceptable.
- Adding a food item to the meal food list follows the same publish-then-write pattern as meals and workouts: a notification is published first, and on success the item is written to the shared remote store. The local save always succeeds regardless of publish outcome.
- The existing weight-save flow (local-first) is preserved; the notification is a best-effort side effect and does not gate local persistence.

---

## Out of Scope

- Provisioning cloud infrastructure (topic, subscriptions, service accounts) — assumed pre-existing or handled separately.
- Conflict resolution when two clients update the same entity simultaneously — last write wins at the store level.
- Offline message queuing — if the app cannot publish at save time, the publish is abandoned (not queued for retry on reconnect), except for weight entries which are always saved locally.
- Notifications for data deletion events.
- Notifications for settings or configuration changes.
- End-to-end encryption of notification payloads beyond what the message bus provides by default.
