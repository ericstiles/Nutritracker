# Contract: OnboardingStateChecker Interface

**Feature**: 011-onboarding-setup-screen
**Date**: 2026-03-21

## Purpose

Abstracts the two external state reads (Google sign-in, Sheet ID) that the setup screen depends on. Enables unit testing of setup screen logic without Android instrumentation.

## Interface

```java
package com.nutritrack.app.ui;

import android.content.Context;

public interface OnboardingStateChecker {
    boolean isSignedIn(Context context);
    boolean isSheetIdSaved(Context context);
}
```

## Contract Rules

- `isSignedIn(context)` — returns `true` if and only if `GoogleSignIn.getLastSignedInAccount(context)` returns a non-null account.
- `isSheetIdSaved(context)` — returns `true` if and only if `SettingsActivity.getSpreadsheetId(context)` returns a non-null, non-empty string.
- Both methods MUST be side-effect free (read-only; no state mutation).
- Both methods MUST be safe to call from the main thread.

## Implementations

| Class | Used In |
|-------|---------|
| `DefaultOnboardingStateChecker` | Production (`DashboardActivity`) |
| Mock via Mockito | Unit tests (`OnboardingSetupTest`) |

## Consumers

- `DashboardActivity.showSignInScreen()` — reads both to set initial button states
- `DashboardActivity.onResume()` — reads both to decide whether to auto-navigate to Dashboard
