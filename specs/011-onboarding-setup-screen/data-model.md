# Data Model: Onboarding Setup Screen

**Feature**: 011-onboarding-setup-screen
**Date**: 2026-03-21

## Overview

This feature introduces no new persisted data. It reads two existing pieces of state to determine setup completion:

1. **Google Sign-In Session** — managed by Google Play Services, read via the existing sign-in check
2. **Sheet ID** — a string stored in `SharedPreferences` under key `spreadsheet_id` in the `nutritrack_settings` preference store (managed by `SettingsActivity`)

---

## Onboarding State

This is a transient, in-memory state computed each time the setup screen is shown. It is not persisted.

| Field | Type | Source | Meaning |
|-------|------|--------|---------|
| `isSignedIn` | boolean | Google Play Services sign-in session | True if a valid Google account session exists |
| `isSheetIdSaved` | boolean | SharedPreferences `spreadsheet_id` | True if a non-null, non-empty Sheet ID is stored |
| `isBothComplete` | boolean | Derived: `isSignedIn && isSheetIdSaved` | True when the user may proceed to Dashboard |

---

## Interface: OnboardingStateChecker

A new interface to encapsulate the two state reads, enabling unit testing via Mockito.

```
OnboardingStateChecker
  + isSignedIn(context): boolean
  + isSheetIdSaved(context): boolean
```

**DefaultOnboardingStateChecker** implements this interface by delegating to:
- `GoogleSignIn.getLastSignedInAccount(context) != null` for sign-in
- `SettingsActivity.getSpreadsheetId(context) != null && !isEmpty()` for Sheet ID

---

## State Transitions

```
App Launch
  ├── isSignedIn=false, isSheetIdSaved=false → Show setup screen, both buttons enabled
  ├── isSignedIn=true,  isSheetIdSaved=false → Show setup screen, sign-in disabled, Sheet ID enabled
  ├── isSignedIn=false, isSheetIdSaved=true  → Show setup screen, sign-in enabled, Sheet ID disabled
  └── isSignedIn=true,  isSheetIdSaved=true  → Skip setup screen, navigate to Dashboard

Setup Screen (onResume)
  └── Check both conditions → if both true: navigate to Dashboard
```

---

## No Schema Changes

- No new database tables, content providers, or SharedPreferences keys are introduced.
- No existing SharedPreferences keys are modified.
- The `spreadsheet_id` key in `nutritrack_settings` prefs is read-only from this feature's perspective.
