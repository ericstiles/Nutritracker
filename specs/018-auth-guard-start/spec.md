# Feature Specification: Auth Guard on App Start

**Feature Branch**: `018-auth-guard-start`
**Created**: 2026-03-29
**Status**: Draft
**Input**: User description: "When the app starts check if I'm logged in and if not go to the main login page."

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Unauthenticated user is redirected to sign-in on launch (Priority: P1)

When the app starts and no account session exists, the user is taken directly to the sign-in screen rather than the dashboard. No content requiring a signed-in user is shown until login completes.

**Why this priority**: Without this guard, launching the app without a valid session leads to crashes or error states on the dashboard. This is a safety and correctness requirement — users must never see authenticated content they cannot access.

**Independent Test**: Clear app data (or sign out), launch the app, and verify the sign-in screen appears immediately — the dashboard is never shown.

**Acceptance Scenarios**:

1. **Given** no account session exists, **When** the app launches, **Then** the user is taken to the sign-in screen immediately and the dashboard is not shown.
2. **Given** a valid account session exists, **When** the app launches, **Then** the user goes directly to the dashboard — no sign-in step is required.
3. **Given** the user is on the sign-in screen, **When** they successfully sign in, **Then** they are taken to the dashboard.
4. **Given** the app was killed by the OS and the user returns, **When** the app relaunches, **Then** the session check runs again — if still valid the dashboard is shown, if not the sign-in screen is shown.
5. **Given** the user signs out from within the app, **When** sign-out completes, **Then** the user is taken to the sign-in screen and pressing back does not return them to the dashboard.

---

### Edge Cases

- What if the user cancels the sign-in prompt — are they returned to the sign-in screen rather than left on a blank screen?
- What if the device is offline when the app launches — is the locally-cached session state trusted?
- What if sign-out fails partway through — is the user still redirected to the sign-in screen?

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The app MUST check for an active user session before displaying any content that requires authentication.
- **FR-002**: If no valid session exists at launch, the app MUST display the sign-in screen immediately.
- **FR-003**: If a valid session exists at launch, the app MUST proceed directly to the dashboard without prompting the user to sign in.
- **FR-004**: After successful sign-in, the app MUST navigate to the dashboard and clear the back stack so the user cannot return to the sign-in screen via the back button.
- **FR-005**: After sign-out completes, the app MUST navigate to the sign-in screen and clear the back stack so the user cannot navigate back to the dashboard.
- **FR-006**: The session check MUST complete before any dashboard content is loaded or displayed.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% of app launches without a valid session result in the sign-in screen being shown — the dashboard is never reached without authentication.
- **SC-002**: 100% of app launches with a valid session proceed directly to the dashboard — no unnecessary sign-in prompt is shown.
- **SC-003**: After sign-out, pressing back never returns the user to the dashboard — verified across all navigation paths.
- **SC-004**: The sign-in redirect occurs before any dashboard content is visible to the user — no partial or blank dashboard is shown before the redirect.

## Assumptions

- The existing sign-in mechanism is unchanged — this feature only adds a guard at launch and on sign-out, not a new authentication system.
- Session validity is determined by locally-cached sign-in state — no network call is required to check session at launch.
- Offline behavior: the locally-cached session state is trusted when the device is offline, consistent with current app behavior.
- A dedicated splash or loading screen is not required — the session check is fast enough to be imperceptible.
- The sign-in screen already exists in the app — this feature routes to it, not creates it.
