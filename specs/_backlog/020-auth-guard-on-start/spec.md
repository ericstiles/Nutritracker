# Feature Specification: Auth Guard on App Start

**Feature Branch**: `020-auth-guard-on-start`
**Created**: 2026-03-29
**Status**: Backlog
**Input**: User description: "When the app starts check if I'm logged in and if not go to the main login page."

---

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Unauthenticated user is redirected to login on launch (Priority: P1)

When the app starts and no Google account is signed in, the user is taken directly to the login/sign-in screen rather than the dashboard. They are not shown any content that requires authentication.

**Why this priority**: Currently, on process death or first install, the app can reach `DashboardActivity` with a null credential, resulting in crashes or error toasts. Redirecting to login proactively is the correct fix.

**Independent Test**: Clear app data (or sign out), launch the app, and verify the login screen is shown — not the dashboard.

**Acceptance Scenarios**:

1. **Given** no Google account is signed in, **When** the app launches, **Then** the user is taken to the login screen immediately without seeing the dashboard.
2. **Given** the user is already signed in, **When** the app launches, **Then** the user goes directly to the dashboard as normal — no extra login step.
3. **Given** the user is on the login screen, **When** they successfully sign in, **Then** they are taken to the dashboard.
4. **Given** the app process was killed by Android and the user returns, **When** the app relaunches, **Then** the auth check runs again — if the session is still valid they go to the dashboard, if not they see login.
5. **Given** the user signs out from within the app, **When** sign-out completes, **Then** the user is returned to the login screen and the back stack is cleared (pressing back does not return to the dashboard).

---

## Implementation Notes

- The auth check should happen in a dedicated launch/splash `Activity` (or in `DashboardActivity.onStart()` before any UI is shown).
- Use `GoogleSignIn.getLastSignedInAccount(context)` to check for an existing valid sign-in.
- If null, `startActivity` to the login screen and call `finish()` so the user cannot navigate back to dashboard.
- Clear the back stack on sign-in success (`Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK`) so back-press after login does not return to the auth check screen.
- This is a prerequisite for or closely related to backlog spec `019-architectural-improvements` (Priority 1: eliminate static credential state).
