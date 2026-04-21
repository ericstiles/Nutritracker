# Feature Specification: Setup Guard — Require Sign-in and Sheets ID Before Dashboard

> **Status:** Rejected
> **Rejected:** 2026-04-20
> **Reason:** already implemented (019-sheets-setup-guard)
> **Created:** 2026-04-15
> **Priority:** medium

# Feature Specification: Setup Guard — Require Sign-in and Sheets ID Before Dashboard

**Feature Branch**: `022-setup-guard`
**Created**: 2026-03-30
**Status**: Backlog
**Input**: User description: "Only show the dashboard if the user is signed in and has the Google Sheets ID set."

---

## User Scenarios & Testing *(mandatory)*

### User Story 1 — First-time user is redirected to Settings before reaching the dashboard (Priority: P1)

When a user signs in for the first time (or clears app data), they have no Sheets ID configured. The app must detect this and send them to Settings to enter their spreadsheet ID before the dashboard is shown. The dashboard should never attempt to load data without a valid Sheets ID.

**Why this priority**: Without this guard, a signed-in user with no Sheets ID immediately hits the dashboard, triggers API calls with an empty ID, and sees error toasts. This is a broken first-run experience and a source of confusing failures.

**Independent Test**: Install fresh (clear app data), sign in, and verify the Settings screen appears instead of the dashboard. After entering a Sheets ID and saving, verify the dashboard appears.

**Acceptance Scenarios**:

1. **Given** the user is signed in but no Sheets ID is saved, **When** the app launches, **Then** the user is taken to Settings (not the dashboard), with a message explaining that a Sheets ID is required.
2. **Given** the user is signed in and a Sheets ID is saved, **When** the app launches, **Then** the user goes directly to the dashboard as normal.
3. **Given** the user is on the Settings screen (redirected due to missing Sheets ID), **When** they enter a valid Sheets ID and save, **Then** they are taken to the dashboard.
4. **Given** the user is on the Settings screen (redirected due to missing Sheets ID), **When** they press back without saving, **Then** they remain on the Settings screen (or are prompted to enter an ID) — they cannot reach the dashboard without one.
5. **Given** a Sheets ID is already saved and the user signs out then signs back in, **When** sign-in completes, **Then** they go directly to the dashboard (the saved Sheets ID is still present).

---

### Edge Cases

- What if the user clears the Sheets ID from Settings while already using the app — are they redirected away from the dashboard on next launch?
- What if the user enters an ID that is syntactically valid but doesn't correspond to a real sheet — is the guard only checking for presence, not validity?
- What happens if sign-in and Sheets ID check both fail — which screen is shown first?

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: After sign-in, the app MUST check whether a Sheets ID is saved before showing the dashboard.
- **FR-002**: If no Sheets ID is saved, the app MUST redirect the user to Settings and MUST NOT display the dashboard.
- **FR-003**: The Settings screen MUST display a message explaining why the user is there when redirected from the auth flow (i.e., "A Sheets spreadsheet ID is required to use the app").
- **FR-004**: After the user saves a Sheets ID in Settings, the app MUST navigate to the dashboard and clear the back stack so the user cannot navigate back to the forced-setup Settings screen.
- **FR-005**: If the user attempts to navigate back from Settings before saving an ID, the app MUST prevent them from reaching the dashboard (back press should exit the app or stay on Settings).
- **FR-006**: The Sheets ID check MUST use the same storage location already used by the app — no new storage mechanism is introduced.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% of first-time sign-ins (no saved Sheets ID) result in the Settings screen being shown — the dashboard is never displayed without a Sheets ID.
- **SC-002**: 100% of returning users (Sheets ID saved) proceed directly to the dashboard after sign-in — no extra step is required.
- **SC-003**: After entering a Sheets ID and saving, the user reaches the dashboard in one tap — no extra navigation steps required.
- **SC-004**: Pressing back from the forced-setup Settings screen never reaches the dashboard — verified on both physical device and emulator.

## Assumptions

- "Sheets ID saved" means a non-empty value is stored in SharedPreferences under the existing `spreadsheet_id` key.
- The guard checks only for presence of the ID, not validity — a syntactically present ID passes the check even if the sheet doesn't exist or isn't accessible.
- The existing Settings screen is reused — no new screen is created.
- The sign-in guard (spec 018) runs first; this guard runs only after the user is confirmed signed-in.
- This spec depends on spec 018 (auth guard) being implemented first.
