# Feature Specification: Onboarding Setup Screen

**Feature Branch**: `011-onboarding-setup-screen`
**Created**: 2026-03-21
**Status**: Draft
**Input**: User description: "Two-step onboarding screen showing Google Sign-In and Sheet ID setup. Each step disables when complete. Auto-navigate to dashboard once both are done."

## Clarifications

### Session 2026-03-21

- Q: Where should "Set Sheet ID" happen on the sign-in screen? → A: Button launches existing Settings page
- Q: What triggers the transition to the Dashboard? → A: Auto-navigate as soon as both conditions are met (signed in + Sheet ID saved)
- Q: How should a completed step look when "blocked out"? → A: Button stays visible but disabled; no checkmark; original layout preserved
- Q: What should the disabled buttons say when their step is complete? → A: Sign-in button → "Signed in" · Sheet ID button → "Sheet ID saved"
- Q: When the user returns fully set up (signed in + Sheet ID saved), what happens? → A: Skip sign-in screen entirely, go straight to Dashboard (preserve current behavior)

## User Scenarios & Testing *(mandatory)*

### User Story 1 — First-Time Setup: Neither Step Complete (Priority: P1)

A brand-new user opens the app. They have not signed in and have not set a Sheet ID. The setup screen shows both the "Sign In with Google" button and the "Set Sheet ID" button, both enabled. The user must complete both before the app proceeds.

**Why this priority**: This is the primary onboarding path every new user takes. Without it, new users cannot access the app at all.

**Independent Test**: Install a fresh app with no saved credentials or Sheet ID. Open app. Verify both buttons are enabled and tapping either one initiates the appropriate action.

**Acceptance Scenarios**:

1. **Given** the app is freshly installed with no sign-in and no Sheet ID, **When** the setup screen appears, **Then** both "Sign In with Google" and "Set Sheet ID" buttons are visible and enabled.
2. **Given** the user taps "Sign In with Google" and completes Google sign-in, **When** they return to the setup screen, **Then** the sign-in button is disabled and shows "Signed in", and "Set Sheet ID" is still enabled.
3. **Given** the user taps "Set Sheet ID" and saves a Sheet ID in Settings, **When** they return to the setup screen, **Then** the Sheet ID button is disabled and shows "Sheet ID saved", and "Sign In with Google" is still enabled.

---

### User Story 2 — First-Time Setup: Both Steps Complete (Priority: P1)

The user has completed both setup steps (signed in and Sheet ID saved). The app automatically navigates to the Dashboard without requiring any additional tap.

**Why this priority**: The transition to the Dashboard is the payoff of onboarding. If it doesn't happen automatically, the setup screen becomes a dead end.

**Independent Test**: Complete sign-in and set a Sheet ID. Verify the app navigates to the Dashboard automatically without the user tapping anything else.

**Acceptance Scenarios**:

1. **Given** the user just signed in and the Sheet ID was already saved, **When** sign-in completes, **Then** the app navigates to the Dashboard immediately.
2. **Given** the user is signed in and just saved their Sheet ID in Settings, **When** they return to the setup screen, **Then** the app navigates to the Dashboard immediately.

---

### User Story 3 — Returning User: Already Fully Set Up (Priority: P2)

A returning user opens the app. They are already signed in and their Sheet ID is saved. They should go directly to the Dashboard — the setup screen should never appear.

**Why this priority**: Returning users should not be interrupted by a setup screen they've already completed.

**Independent Test**: With a valid sign-in and Sheet ID saved, force-close and reopen the app. Verify the Dashboard loads directly.

**Acceptance Scenarios**:

1. **Given** the user has a valid Google sign-in and a saved Sheet ID, **When** the app launches, **Then** the Dashboard loads directly without showing the setup screen.

---

### User Story 4 — Sign Out and Return (Priority: P3)

A user signs out from the Dashboard (via the three-dot menu). When the setup screen appears, the sign-in button is re-enabled. If their Sheet ID is still saved, the Sheet ID button remains disabled.

**Why this priority**: Sign-out is an existing feature. The setup screen must correctly reflect the current state after sign-out.

**Independent Test**: Sign in, save a Sheet ID, navigate to Dashboard, sign out via menu. Verify the setup screen shows sign-in button enabled and Sheet ID button disabled.

**Acceptance Scenarios**:

1. **Given** the user signs out from the Dashboard, **When** the setup screen appears, **Then** the sign-in button is enabled and the Sheet ID button is disabled and shows "Sheet ID saved".
2. **Given** the user signs in again after sign-out and Sheet ID is still saved, **When** sign-in completes, **Then** the app auto-navigates to the Dashboard.

---

### Edge Cases

- What happens if the user opens Settings but saves an empty Sheet ID and returns? → Sheet ID button remains enabled (empty value is not treated as saved).
- What happens if Google sign-in is cancelled mid-flow? → User is returned to the setup screen with the sign-in button still enabled.
- What happens if the saved Sheet ID is cleared from Settings after a previous save? → On next return to the setup screen, the Sheet ID button re-enables.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The setup screen MUST display two setup steps: Google Sign-In and Sheet ID configuration.
- **FR-002**: The sign-in button MUST be disabled and display "Signed in" when the user has an active Google sign-in.
- **FR-003**: The Sheet ID button MUST be disabled and display "Sheet ID saved" when a non-empty Sheet ID is stored.
- **FR-004**: The sign-in button MUST launch the Google sign-in flow when tapped and enabled.
- **FR-005**: The Sheet ID button MUST launch the existing Settings screen when tapped and enabled.
- **FR-006**: The app MUST automatically navigate to the Dashboard as soon as both conditions are met: user is signed in AND a non-empty Sheet ID is saved.
- **FR-007**: When a user with both conditions already met launches the app, the setup screen MUST NOT appear — the Dashboard MUST load directly.
- **FR-008**: A disabled button MUST remain visible on screen (not hidden or collapsed).
- **FR-009**: Cancelling the Google sign-in flow MUST return the user to the setup screen with the sign-in button still enabled.
- **FR-010**: Returning from Settings without saving a Sheet ID MUST leave the Sheet ID button in its previous enabled state.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A first-time user can complete both setup steps and reach the Dashboard in under 2 minutes.
- **SC-002**: A returning fully-set-up user reaches the Dashboard within 2 seconds of launching the app with no setup screen shown.
- **SC-003**: After completing one setup step, the completed step's button shows its disabled label before the user initiates the second step.
- **SC-004**: 100% of returning users with both conditions met bypass the setup screen on launch.
- **SC-005**: Sign-out followed by sign-in returns the user to the Dashboard without requiring the Sheet ID to be re-entered.

## Assumptions

- The existing Settings screen (accessed via three-dot menu on Dashboard) is reused as-is for Sheet ID entry; no changes to that screen are in scope.
- "Sheet ID saved" means a non-empty string is persisted in local storage; no server-side validation of the Sheet ID is performed at the setup screen.
- Google sign-in state is determined by the same mechanism used today to detect an existing sign-in on app launch.
- Sign-out remains in the three-dot menu on the Dashboard; it is not in scope for this feature.
- No new Activity is required; the setup screen update is contained within the existing launch Activity.
