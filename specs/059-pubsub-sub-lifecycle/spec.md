# Feature Specification: Pub/Sub Subscription Lifecycle Management

**Feature Branch**: `059-pubsub-sub-lifecycle`
**Created**: 2026-06-12
**Status**: Draft
**Input**: User description: "When the user signs out of the app, delete the device's Pub/Sub subscription from GCP. Also implement auto-create of the per-device subscription on sign-in, so each device manages its own subscription lifecycle without manual GCP Console setup. If subscription creation fails, log a warning but still start the app normally. If subscription deletion fails on sign-out, log a warning but complete sign-out normally."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Automatic Subscription Creation on Sign-In (Priority: P1)

When a user signs into the app, the device automatically creates its own dedicated change notification channel in the cloud without any manual setup required. A new device or fresh install works immediately without the user or an administrator having to configure anything in the cloud console.

**Why this priority**: This is the foundation of the feature. Without auto-create, every new device or fresh install requires manual cloud admin work, which is impractical.

**Independent Test**: Sign in to a fresh install on a device that has no pre-existing subscription. Verify the device begins receiving change events without any manual GCP setup.

**Acceptance Scenarios**:

1. **Given** a user installs the app on a new device and enters their GCP project ID in Settings, **When** they sign in, **Then** a unique subscription for that device is automatically created in GCP before the app starts listening for changes.
2. **Given** a subscription for this device already exists (e.g. reinstall), **When** the user signs in, **Then** the app re-uses the existing subscription and starts normally without error.
3. **Given** the cloud service is temporarily unavailable during sign-in, **When** subscription creation fails, **Then** the user is still signed in and the app works normally — only change notifications are unavailable until the next successful sign-in.

---

### User Story 2 - Automatic Subscription Deletion on Sign-Out (Priority: P2)

When a user signs out of the app, the device's dedicated channel is automatically removed from the cloud, keeping the cloud account clean and preventing stale subscriptions from accumulating.

**Why this priority**: Without cleanup, every device and reinstall leaves behind orphaned subscriptions that accumulate indefinitely in GCP. Auto-delete on sign-out prevents this.

**Independent Test**: Sign out of the app and verify in GCP that the device's subscription no longer exists.

**Acceptance Scenarios**:

1. **Given** a signed-in user with an active subscription, **When** the user signs out, **Then** the device's subscription is deleted from GCP and sign-out completes normally.
2. **Given** a signed-in user whose subscription was already manually deleted from GCP, **When** the user signs out, **Then** sign-out still completes normally (deletion failure is non-blocking).
3. **Given** the cloud service is unavailable during sign-out, **When** the deletion attempt fails, **Then** sign-out still completes — the user is signed out of the app regardless.

---

### Edge Cases

- What happens if the device loses internet connectivity between subscription creation and first poll?
- What happens if sign-out is triggered while a poll is in progress?
- What if the user's account loses Pub/Sub permission between sign-in and sign-out?
- What if the same device reinstalls and generates the same installation ID — does the pre-existing subscription conflict?

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The app MUST automatically create a per-device subscription in GCP immediately after sign-in, before starting change notification polling.
- **FR-002**: Each device's subscription name MUST be unique to that device so multiple devices can each receive all change events independently.
- **FR-003**: If a subscription already exists when the app attempts to create it, the app MUST treat this as success and proceed normally (idempotent create).
- **FR-004**: If subscription creation fails for any reason, the app MUST still complete sign-in and continue operating — change notifications are optional, not critical.
- **FR-005**: The app MUST attempt to delete the device's subscription from GCP when the user signs out.
- **FR-006**: If subscription deletion fails for any reason, sign-out MUST still complete — the user MUST be fully signed out regardless.
- **FR-007**: No manual GCP Console setup of subscriptions MUST be required for any device after this feature is implemented.

### Key Entities

- **Device Subscription**: A per-device cloud channel with a name derived from a stable device identifier. Created on sign-in, deleted on sign-out. Tied to the same topic all devices publish to.
- **Device Identifier**: A stable, unique ID generated once per install and persisted locally. Used to name the subscription so it survives app restarts.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A new device is ready to receive change notifications within 10 seconds of sign-in completing, with no manual cloud setup.
- **SC-002**: After sign-out, the device's subscription no longer appears in GCP within 30 seconds.
- **SC-003**: Sign-in and sign-out complete in the same time as before (subscription operations do not noticeably delay the user experience).
- **SC-004**: Zero orphaned subscriptions accumulate in GCP over a 30-day period of normal sign-in/sign-out usage.

## Assumptions

- The signed-in Google account already has permission to create and delete Pub/Sub subscriptions in the GCP project (Pub/Sub Editor role or equivalent).
- The device identifier used for the subscription name is already generated and persisted by the existing installation ID mechanism.
- The GCP project ID is already configured in the app's Settings before sign-in (existing requirement from feature 058).
- Subscription creation and deletion are performed as background operations and do not block the UI.

## Out of Scope

- Creating subscriptions for other devices or managing subscriptions on behalf of other users.
- Automatically retrying failed subscription creation in the background after sign-in.
- Notifying the user when subscription creation or deletion fails.
- Managing the topic itself (topic creation/deletion remains a manual admin operation).
- Cleaning up subscriptions orphaned by uninstall without sign-out — GCP automatically expires inactive subscriptions after 31 days, which is sufficient for a personal app.

## Clarifications

### Session 2026-06-12

- Q: What should happen to the device's subscription when the app is uninstalled without the user signing out first? → A: Accept orphaned subscriptions — GCP auto-expires inactive subscriptions after 31 days (default expiration policy). No additional cleanup mechanism needed.
