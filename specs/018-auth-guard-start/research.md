# Research: Auth Guard on App Start

**Branch**: `018-auth-guard-start`

## Finding 1: Auth Guard Already Partially Implemented

`DashboardActivity.onCreate()` (lines 81–88) already contains the core auth guard:

```java
GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
if (account != null) {
    onSignedIn(account);
} else {
    showSignInScreen();
}
```

`GoogleSignIn.getLastSignedInAccount()` returns the cached sign-in state from the device — no network call required. This satisfies FR-001, FR-002, FR-003, and FR-006.

## Finding 2: Sign-out Does Not Clear the Back Stack (FR-005 Gap)

`signOut()` (DashboardActivity line 411) calls `showSignInScreen()` after completion, which only swaps the content view:

```java
private void signOut() {
    googleSignInClient.signOut().addOnCompleteListener(this, task -> {
        MainActivity.sharedCredential = null;
        credential.setSelectedAccount(null);
        showSignInScreen();
    });
}
```

This leaves DashboardActivity alive on the task stack. Any secondary Activity (e.g., SettingsActivity) opened before sign-out may still be in the back stack. Using `Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK` to restart DashboardActivity after sign-out would definitively clear the stack and let `onCreate()` run the auth check cleanly.

## Finding 3: Secondary Activities Have a Weak Fallback, Not a Redirect

`MainActivity.onCreate()` (line 57–62) checks `sharedCredential` and calls `finish()` + shows a toast if null, rather than navigating the user to the sign-in screen. This is defensive but provides poor UX — the user sees an error and ends up wherever they came from rather than the sign-in screen.

## Decision: Minimal Changes to Satisfy All Acceptance Scenarios

**Decision**: Two targeted changes only — no architectural refactor.

1. **Fix sign-out back stack** (FR-005): In `DashboardActivity.signOut()`, after `googleSignInClient.signOut()` completes, restart `DashboardActivity` with `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK` instead of calling `showSignInScreen()`. This clears the entire back stack and triggers `onCreate()`, which routes to sign-in since the session is cleared.

2. **Fix secondary-Activity null credential** (defensive): In `MainActivity.onCreate()`, when `sharedCredential` is null, start `DashboardActivity` with `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK` instead of just calling `finish()` + toast.

**Rationale**: The current architecture (single launcher Activity with content-view swap) is sound for a small app. A full refactor to separate sign-in/dashboard Activities is out of scope (that is spec 019). The minimal changes satisfy all 5 acceptance scenarios and FR-004/FR-005 without introducing new complexity.

**Alternatives considered**:
- Dedicated `AuthGuardActivity` / splash screen: Adds a new Activity just to redirect. Unnecessary given the single-activity pattern already in place.
- `FLAG_ACTIVITY_CLEAR_TOP`: Clears to the top of the existing stack but doesn't restart the Activity — less reliable for ensuring `onCreate()` re-runs.

## Finding 4: Process Death Handling Already Correct

On process death, the static `MainActivity.sharedCredential` is lost. However, since `DashboardActivity` is the launcher, its `onCreate()` will run again and call `GoogleSignIn.getLastSignedInAccount()` to rebuild the credential if the user is still signed in. Scenario 4 from the spec is already handled correctly.

## Files to Change

| File | Change |
|------|--------|
| `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` | Fix `signOut()` to restart with `FLAG_ACTIVITY_NEW_TASK \| FLAG_ACTIVITY_CLEAR_TASK` |
| `app/src/main/java/com/nutritrack/app/ui/MainActivity.java` | Fix null credential check to start DashboardActivity instead of finish+toast |

## Tests Required (TDD)

- `DashboardActivityTest`: `showsSignInScreenWhenNoAccountPresent` — verify sign-in layout shown on cold start without a session
- `DashboardActivityTest`: `proceedsDirectlyToDashboardWhenAccountPresent` — verify dashboard layout shown when account exists
- `DashboardActivityTest`: `signOutClearsCredentialAndShowsSignIn` — verify that after sign-out the credential is null and sign-in is displayed
