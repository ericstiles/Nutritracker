# Feature Specification: Meal Sync on Receive

**Feature Branch**: `060-meal-sync-on-receive`
**Created**: 2026-06-12
**Status**: Draft
**Input**: User description: "When a device receives a real-time meal change notification, automatically fetch updated meal entries from Google Sheets and sync to local database so the UI reflects remote changes without manual sync."

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Auto-sync meals on receive (Priority: P1)

When a user's second device receives a real-time meal change notification published by their first device, the second device automatically fetches the updated meal entries from the shared cloud data store and updates its local copy. The second device's dashboard then refreshes to show the new totals — without the user needing to manually trigger a sync.

**Why this priority**: This is the core gap. Without it, cross-device meal sync requires manual intervention on the receiving side, making real-time sync meaningless for meals.

**Independent Test**: Sign in on two devices. Add or modify a meal entry on device A. Within 60 seconds, verify that device B's dashboard totals update automatically to reflect the change — without the user touching device B.

**Acceptance Scenarios**:

1. **Given** device A and device B are both signed in and viewing the dashboard, **When** a new meal entry is saved on device A, **Then** device B's dashboard totals update within 60 seconds without any user action on device B.
2. **Given** device B receives a meal change notification, **When** the notification is for the date device B is currently displaying, **Then** device B fetches the updated data and refreshes the displayed calorie, protein, carb, fiber, and fat totals.
3. **Given** device B receives a meal change notification but the cloud data store is temporarily unreachable, **When** the fetch fails, **Then** device B logs a warning, does not crash, and retains its existing local data.

---

### User Story 2 — No spurious fetch on self-origination (Priority: P2)

When a user saves a meal entry on device A, device A publishes a notification. Device A's own subscriber picks up that notification but must not re-fetch data it just wrote locally — the self-origination filter should prevent this.

**Why this priority**: Without this, device A would trigger a redundant cloud fetch every time the user saves a meal, wasting bandwidth.

**Independent Test**: Save a meal entry on a single signed-in device. Verify via logs that no cloud fetch is initiated as a result of the self-originated notification.

**Acceptance Scenarios**:

1. **Given** a device saves a meal and publishes a notification with its own installation ID as `changedBy`, **When** the same device's subscriber receives that notification, **Then** no cloud data fetch is initiated.

---

### Edge Cases

- What happens when the notification date does not match any existing local data? System fetches and creates a fresh local record from the cloud data.
- What if multiple notifications arrive in quick succession for the same date? Only one fetch should be triggered — redundant notifications within a short window are absorbed by the existing in-memory deduplication.
- What if the device is not signed in when a notification arrives? The fetch is silently skipped (no credential available).
- What if the user is mid-entry on the receiving device when a background sync completes? The background sync and display refresh must not interrupt or corrupt the in-progress entry.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: When a device receives a meal change notification from another device, the system MUST automatically fetch the updated meal entries for the notified date from the cloud data store.
- **FR-002**: The system MUST update the device's local meal data with the fetched entries, replacing the existing data for that date.
- **FR-003**: After a successful fetch and local update, the system MUST refresh the dashboard display if the notified date matches the date currently being viewed.
- **FR-004**: The fetch and local update MUST occur on a background thread and MUST NOT block the UI.
- **FR-005**: If the fetch fails for any reason (network error, auth error, service unavailable), the system MUST log a warning and retain existing local data — it MUST NOT crash or show an error to the user.
- **FR-006**: Self-originated notifications MUST NOT trigger a cloud fetch.
- **FR-007**: The system MUST only perform a fetch when the user is signed in and credentials are available. If not signed in, the notification is silently ignored.

### Key Entities

- **Meal Change Notification**: A real-time signal that meal entries for a specific date changed on another device. Contains the date of the change but not the entry data itself.
- **Daily Meal Set**: The complete collection of meal entries for a given date. The unit of sync — a fetch retrieves all entries for the day, not individual items.
- **Meal Entry**: A single food item logged for a specific date and meal category with a serving count.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A meal change on device A is reflected on device B's dashboard within 60 seconds (poll interval + fetch time) without any user action on device B.
- **SC-002**: 100% of received cross-device meal notifications result in either a successful data refresh or a logged warning — no silent failures, no crashes.
- **SC-003**: Self-originated notifications never trigger a cloud fetch (0 spurious fetches for own-device changes).
- **SC-004**: The background sync adds no perceptible UI latency — the dashboard remains fully interactive during the fetch.

## Assumptions

- The cloud data store (Google Sheets) is the authoritative source of meal data across devices. On receiving a notification, the device fetches the full day's entries from Sheets and replaces its local copy.
- Conflict resolution is last-write-wins at the day level: whatever was pushed to Sheets most recently is what the receiving device displays.
- The feature depends on meal publish-on-save (feature 059) being present — without it, notifications only arrive on manual sync, which limits but does not break this feature.
- Notifications contain the date but not the actual entries, so a full day fetch is required on every receipt.
