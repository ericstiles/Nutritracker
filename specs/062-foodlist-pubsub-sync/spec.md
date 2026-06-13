# Feature Specification: Food List Pub/Sub Real-Time Sync

**Feature Branch**: `062-foodlist-pubsub-sync`
**Created**: 2026-06-13
**Status**: Draft
**Input**: User description: "When a user adds, edits, or deletes an item in the food list, the app pushes the updated food list to Google Sheets and publishes a FOOD_LIST change notification to the Pub/Sub topic. The app also subscribes to the topic and, when a FOOD_LIST notification arrives from a different device, fetches the updated food list from Google Sheets and refreshes the local food list cache. Self-originated messages are ignored."

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Publish food list changes to other devices (Priority: P1)

A signed-in user who manages their personal food list (adding, editing, or deleting items) expects those changes to propagate to their other devices automatically. When the user saves a change to the food list on device A, the app writes the updated list to the shared cloud store and notifies other devices that a change has occurred. No manual push step is required.

**Why this priority**: Publishing is the prerequisite for receiving. Without publishing, there is nothing to sync across devices. This story delivers standalone value — at minimum the cloud store stays up to date after every edit, even before the subscriber side is implemented.

**Independent Test**: Add a new food item on device A. Open the cloud food list directly and confirm the new item appears there. Verify a notification was dispatched (logcat publish line appears).

**Acceptance Scenarios**:

1. **Given** the user is signed in and real-time sync is enabled, **When** the user adds a new food item and saves, **Then** the cloud food list is updated within 5 seconds and a change notification is sent.
2. **Given** the user edits an existing food item and saves, **When** the save completes, **Then** the cloud food list reflects the edited item and a change notification is sent.
3. **Given** the user deletes a food item, **When** the deletion is confirmed, **Then** the item is absent from the cloud food list and a change notification is sent.
4. **Given** the real-time sync toggle is Off (feature 061), **When** the user makes any food list change, **Then** no change notification is published (cloud write behaviour is unchanged by the toggle).

---

### User Story 2 — Receive food list changes from other devices (Priority: P2)

A signed-in user on device B expects to see food list changes made on device A without manually refreshing. When device B receives a `FOOD_LIST` notification that originated from a different installation, it fetches the latest food list from the cloud store and updates the local cache. The next time the user opens the food search or food list screen, the new or changed item is visible.

**Why this priority**: The receive side delivers the core cross-device sync value. It depends on US1 (publishing) being in place on the sending device.

**Independent Test**: With device A and device B both signed in to the same account, add a food item on device A. Within 60 seconds, open the food list on device B and confirm the new item appears without manual refresh.

**Acceptance Scenarios**:

1. **Given** device B is subscribed and signed in, **When** a `FOOD_LIST` notification arrives from a different device, **Then** device B fetches the updated food list from the cloud store and refreshes the local cache within 60 seconds.
2. **Given** a `FOOD_LIST` notification arrives that was sent by device B itself, **When** the notification is processed, **Then** the local cache is NOT refreshed (self-originated messages are ignored).
3. **Given** the user is on the food list or food search screen when a remote change arrives, **When** the cache is refreshed, **Then** the screen updates automatically to show the latest items without requiring a manual action.
4. **Given** device B is offline when the notification is published, **When** device B comes back online and the next poll cycle runs, **Then** the food list is refreshed from the cloud store.

---

### Edge Cases

- What if the cloud store is unavailable when a food list change is saved locally? The local save succeeds; the cloud push and publish are attempted and silently log failure — no user-facing error is shown.
- What if two devices edit the food list simultaneously? The last write to the cloud store wins; both devices eventually converge to the same state after their respective notifications are processed.
- What if the food list notification arrives but the cloud fetch fails? The local cache is left unchanged; the error is logged silently.
- What if the user is not signed in? No notification is published and no subscription is active; food list changes remain local only.
- What if the real-time sync toggle is Off? No `FOOD_LIST` notification is published on save; inbound notifications are already suppressed by the subscriber guard added in feature 061.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: When the user successfully adds, edits, or deletes a food item, the app MUST push the full updated food list to the cloud store.
- **FR-002**: After a successful cloud push, the app MUST publish a `FOOD_LIST` change notification to the real-time notification channel.
- **FR-003**: The `FOOD_LIST` notification MUST include a device identifier so that receivers can determine whether the notification originated on their own device.
- **FR-004**: The app MUST subscribe to the real-time notification channel and process inbound `FOOD_LIST` notifications.
- **FR-005**: Upon receiving a `FOOD_LIST` notification from a different device, the app MUST fetch the updated food list from the cloud store and replace the local food list cache.
- **FR-006**: Upon receiving a `FOOD_LIST` notification from its own device, the app MUST discard it without fetching or updating anything.
- **FR-007**: After the local cache is refreshed, any open food list or food search screen MUST reflect the updated list without requiring a manual refresh.
- **FR-008**: The real-time sync toggle (feature 061) MUST suppress `FOOD_LIST` publish calls when set to Off; local save and cloud push behaviour is unchanged by the toggle.
- **FR-009**: All publish and fetch failures MUST be logged silently; no user-facing error message is shown for background sync failures.
- **FR-010**: Manual food list import (existing "Import from Sheets" button in Settings) MUST be unaffected by this feature.

### Key Entities

- **Food List Change Event**: A notification record indicating the food list has been modified. Carries at minimum the entity type (`FOOD_LIST`) and a device identifier for self-origination filtering.
- **Local Food List Cache**: The device-local copy of the food list used for food search and meal entry. Replaced atomically when a remote change is received.
- **Cloud Food List**: The authoritative copy of the food list stored in the shared cloud data store. Updated on every local add, edit, or delete.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A food item added on device A appears on device B's food list within 60 seconds, with no manual action required on device B.
- **SC-002**: 100% of food list add/edit/delete operations trigger a cloud update and a change notification when the user is signed in and real-time sync is enabled.
- **SC-003**: Self-originated `FOOD_LIST` notifications cause 0 unnecessary cache refreshes or network fetches.
- **SC-004**: The food list screen on the receiving device reflects remote changes automatically — no pull-to-refresh or screen re-open is required.

## Assumptions

- The food list is represented as a single collection in the cloud store; a change to any item pushes the full updated list (same pattern as the existing manual import).
- `FOOD_LIST` is added as a new entity type in the existing change notification infrastructure alongside `MEAL_ENTRY`, `WORKOUT`, and `WEIGHT`.
- Self-origination filtering uses the same installation ID mechanism already in place for other entity types.
- The real-time sync toggle from feature 061 governs all real-time publish calls uniformly; no per-entity-type toggle is introduced.
- Food list changes made while offline are not retroactively published when the device comes back online — only foreground saves trigger the publish flow.
