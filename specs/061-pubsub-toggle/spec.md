# Feature Specification: Pub/Sub Real-Time Sync Toggle

**Feature Branch**: `061-pubsub-toggle`  
**Created**: 2026-06-13  
**Status**: Draft  
**Input**: User description: "In Settings, add a toggle to enable or disable the Pub/Sub real-time sync feature. When disabled, the app stops subscribing to change notifications and stops publishing them. When enabled, the app resumes normal Pub/Sub behavior. The setting persists across app restarts."

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Disable real-time sync from Settings (Priority: P1)

A signed-in user who does not want automatic cross-device sync (e.g., to save battery, avoid background data usage, or troubleshoot sync issues) can go to Settings and turn off real-time sync. Once disabled, the app immediately stops receiving change notifications from other devices and stops sending notifications when the user makes changes locally. The setting is remembered so it stays off after the app is restarted.

**Why this priority**: The core ask — giving users control over whether the feature runs at all.

**Independent Test**: Open Settings, flip the toggle to Off. Return to the dashboard, add or delete a meal. Verify no sync notification is published (no log entry for a publish call). Restart the app and reopen Settings — toggle must still show Off.

**Acceptance Scenarios**:

1. **Given** the user is signed in and real-time sync is enabled, **When** the user turns off the sync toggle in Settings, **Then** the app immediately stops receiving change notifications and stops publishing them for any subsequent local changes.
2. **Given** the user has turned off the sync toggle, **When** the app is closed and reopened, **Then** the sync toggle in Settings still shows Off and the app does not start background sync.
3. **Given** the sync toggle is Off, **When** the user makes a meal, workout, weight, or food-list change, **Then** no real-time notification is sent to other devices.

---

### User Story 2 — Re-enable real-time sync from Settings (Priority: P2)

A user who previously disabled real-time sync can return to Settings and turn the toggle back On. The app immediately resumes subscribing to change notifications and publishing them on local changes — no app restart required.

**Why this priority**: Disabling without re-enabling would be a dead end; both directions are needed for the toggle to be useful.

**Independent Test**: With sync toggled Off, flip it back to On. Make a change on a second device and verify the first device's dashboard updates automatically within 60 seconds.

**Acceptance Scenarios**:

1. **Given** the sync toggle is Off, **When** the user turns the toggle back On in Settings, **Then** the app immediately resumes subscribing to remote change notifications and publishing local changes.
2. **Given** the sync toggle has just been turned On, **When** the user closes and reopens the app, **Then** sync remains On and the app starts background sync normally.

---

### Edge Cases

- What is the default state of the toggle for a newly signed-in user? Default is **On** — existing behaviour is unchanged for users who never touch this setting.
- What if the user disables sync while a poll cycle is in progress? The in-progress cycle completes; further polls stop immediately after.
- What if the user disables sync while not signed in? The setting is saved but has no observable effect (sync is already inactive without a sign-in).
- What if the user toggles sync rapidly on/off several times? Each state change is honoured; the app starts or stops sync accordingly without crashing.
- What if the user enables sync but is not signed in? The toggle is saved as On but sync remains inactive until sign-in occurs.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The Settings screen MUST include a toggle control labelled "Real-time sync" (or equivalent) that enables or disables cross-device real-time notifications.
- **FR-002**: When sync is disabled, the app MUST stop receiving incoming change notifications immediately.
- **FR-003**: When sync is disabled, the app MUST stop sending outgoing change notifications for any subsequent local change (meal, workout, weight, food-list).
- **FR-004**: When sync is re-enabled, the app MUST resume receiving incoming change notifications immediately — no app restart required.
- **FR-005**: When sync is re-enabled, the app MUST resume sending outgoing change notifications for subsequent local changes.
- **FR-006**: The sync toggle preference MUST persist across app restarts.
- **FR-007**: The default value of the toggle MUST be On, so that existing behaviour is unchanged for users who never visit Settings.
- **FR-008**: The toggle state MUST be accurately reflected in the Settings screen each time the screen is opened.
- **FR-009**: Manual push/pull to the cloud data store (not real-time) MUST be unaffected by this toggle.

### Key Entities

- **Sync Toggle Preference**: A boolean user preference stored locally on the device. Defaults to On. Controls whether the real-time notification subsystem actively subscribes and publishes.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can locate the sync toggle in Settings and change its state in under 10 seconds.
- **SC-002**: After turning sync Off, 0% of subsequent local changes result in a notification being sent to other devices.
- **SC-003**: After turning sync back On, cross-device updates are reflected on the receiving device within 60 seconds (matching the existing sync performance target).
- **SC-004**: The toggle state is correctly restored on 100% of app restarts — no state is lost between sessions.

## Assumptions

- The toggle applies to all entity types equally (meals, workouts, weight, food list) — there is no per-entity-type granularity.
- The toggle only controls real-time (push notification) sync; manual push/pull operations remain available regardless of toggle state.
- No user-facing toast or dialog is shown when the toggle changes — the toggle position itself is sufficient feedback.
- The setting is per-device; disabling sync on device A does not affect device B's sync behaviour.
