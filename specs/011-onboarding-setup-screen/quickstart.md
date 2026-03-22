# Quickstart: Onboarding Setup Screen

**Feature**: 011-onboarding-setup-screen
**Status**: Not yet implemented — fill in after `/speckit.implement`

---

## What Was Built

Two-step onboarding setup screen integrated into `DashboardActivity`. The app now checks both Google sign-in state and Sheet ID on launch — skipping to the Dashboard only when both are satisfied. On the setup screen each step shows as disabled (with updated label) once completed, and the app auto-navigates to the Dashboard the moment both steps are done.

Key design decisions:
- `OnboardingStateChecker` interface + `DefaultOnboardingStateChecker` implementation for testability
- `refreshSetupScreenState()` is the single re-check point, called from `onResume()` to handle all return paths (sign-in completion, Settings return, sign-out)
- `isShowingSetupScreen` flag guards the re-check so it's a no-op on the Dashboard

Deviation from plan: `onResume()` was merged into the existing one (which already existed for dashboard refresh) rather than added as a new override.

## Files Changed

| File | Change |
|------|--------|
| `app/src/main/res/layout/activity_sign_in.xml` | Added "Set Sheet ID" button |
| `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` | Updated `showSignInScreen()`, added `onResume()` re-check, button state management |
| `app/src/main/res/values/strings.xml` | Added string resources for new labels |
| `app/src/main/java/com/nutritrack/app/ui/OnboardingStateChecker.java` | New interface |
| `app/src/main/java/com/nutritrack/app/ui/DefaultOnboardingStateChecker.java` | New implementation |
| `app/src/test/java/com/nutritrack/app/ui/OnboardingSetupTest.java` | New unit tests |

## How to Run Tests

```bash
./gradlew test
```

## Manual Verification

1. **Fresh install (both missing)**: Launch app → see both buttons enabled.
2. **Sign in only**: Tap "Sign In with Google", complete → sign-in button disabled ("Signed in"), Sheet ID button enabled.
3. **Set Sheet ID only**: Tap "Set Sheet ID", save → Sheet ID button disabled ("Sheet ID saved"), sign-in button enabled.
4. **Both complete**: Complete both steps → app auto-navigates to Dashboard.
5. **Returning user**: Force-close, reopen with both set → Dashboard loads directly (no setup screen).
6. **Sign out**: From Dashboard three-dot menu, sign out → setup screen shows sign-in enabled, Sheet ID disabled.
7. **Cancel sign-in**: Tap "Sign In with Google", cancel → return to setup screen with sign-in button still enabled.
8. **Empty Sheet ID**: Open Settings, clear Sheet ID, save → Sheet ID button re-enables on return.
