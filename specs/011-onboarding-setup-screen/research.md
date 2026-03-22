# Research: Onboarding Setup Screen

**Feature**: 011-onboarding-setup-screen
**Date**: 2026-03-21

## Findings

### 1. Current Sign-In Check Pattern

**Decision**: Reuse `GoogleSignIn.getLastSignedInAccount(context)` — returns non-null if a valid session exists.

**Rationale**: Already used in `DashboardActivity.onCreate()`. Non-null result means the user is signed in. This is the same check the app currently uses to skip the sign-in screen on launch.

**Alternatives considered**: Storing a local flag in SharedPreferences — rejected because it can get out of sync with the actual Google sign-in state.

---

### 2. Sheet ID "Saved" Check Pattern

**Decision**: Reuse `SettingsActivity.getSpreadsheetId(context)` — returns non-null, non-empty string if set.

**Rationale**: Already the canonical read path for the Sheet ID. Static method, easily callable from `DashboardActivity`.

**Alternatives considered**: None — this is the only storage location for Sheet ID.

---

### 3. "Set Sheet ID" Navigation

**Decision**: Launch `SettingsActivity` via `startActivityForResult` with a distinct request code so `DashboardActivity` can re-check state when control returns.

**Rationale**: `SettingsActivity` is the existing screen for Sheet ID entry. Using `startActivityForResult` allows `DashboardActivity` to detect the return and re-evaluate both setup conditions in `onActivityResult` or `onResume`.

**Alternatives considered**:
- Inline Sheet ID field on the setup screen: rejected (user confirmed they want to reuse SettingsActivity).
- Use `onResume()` instead of `onActivityResult`: `onResume()` is simpler and covers more cases (back button, home then return, etc.). Selected as primary re-check point.

---

### 4. Button State Management

**Decision**: Both buttons always visible. Disabled buttons show updated text labels ("Signed in" / "Sheet ID saved"). Enabled buttons show original labels ("Sign In with Google" / "Set Sheet ID").

**Rationale**: User confirmed Option C (visible + disabled, no checkmark). Disabled state is communicated through label change and Android's default disabled visual style (greyed appearance).

---

### 5. Auto-Navigate Trigger

**Decision**: Check both conditions in `onResume()` of the setup screen state. When both are satisfied, call `showDashboard()` immediately.

**Rationale**: `onResume()` is called when the Activity returns from `SettingsActivity` (after Sheet ID save) and also on initial load after sign-in completes. This covers all paths where both conditions might newly become true without requiring duplicate logic.

**Alternatives considered**: Checking only in `onActivityResult` — insufficient, because sign-in also sets up conditions and uses the same callback.

---

### 6. Testability: OnboardingStateChecker Extraction

**Decision**: Extract sign-in and Sheet ID checks into an `OnboardingStateChecker` interface with a default implementation, injected into the setup screen logic.

**Rationale**: `GoogleSignIn.getLastSignedInAccount()` and `SettingsActivity.getSpreadsheetId()` both require Android `Context` and cannot be called in JVM unit tests. Extracting to an interface enables Mockito mocking for unit tests, satisfying the constitution's TDD requirement.

**Alternatives considered**: Espresso-only testing — rejected because constitution requires unit tests to cover business logic in isolation. Pure static method calls in Activity — rejected for the same reason.

---

### 7. Files Affected

| File | Change |
|------|--------|
| `res/layout/activity_sign_in.xml` | Add "Set Sheet ID" button |
| `ui/DashboardActivity.java` | Update `showSignInScreen()`, add `onResume()` re-check, button state logic |
| `res/values/strings.xml` | Add string resources for new button labels |
| `ui/OnboardingStateChecker.java` | New interface (2 methods) |
| `ui/DefaultOnboardingStateChecker.java` | New implementation wrapping GoogleSignIn + SettingsActivity |
| `test/ui/OnboardingSetupTest.java` | New unit tests for setup screen logic |
