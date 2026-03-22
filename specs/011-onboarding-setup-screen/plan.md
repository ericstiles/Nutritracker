# Implementation Plan: Onboarding Setup Screen

**Branch**: `011-onboarding-setup-screen` | **Date**: 2026-03-21 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/011-onboarding-setup-screen/spec.md`

## Summary

Update the app's launch screen to show a two-step onboarding checklist: sign in with Google and set a Sheet ID. Each step's button disables (with an updated label) when its condition is already met. The app auto-navigates to the Dashboard the moment both conditions are satisfied. Returning users who are fully set up bypass the screen entirely.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Google Play Services Auth, Material Design Components, SharedPreferences
**Storage**: SharedPreferences (`nutritrack_settings` — read-only for this feature)
**Testing**: JUnit 4 (unit), Mockito (mocking), Espresso (UI)
**Target Platform**: Android (existing min SDK)
**Project Type**: Android mobile app
**Performance Goals**: Setup screen state check must complete synchronously on the main thread (both reads are in-memory/local — no network)
**Constraints**: No new Activities; all changes contained within `DashboardActivity` and its layout
**Scale/Scope**: Single screen, 2 buttons, 1 new interface, 1 new implementation class

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD: Given/When/Then scenarios | ✅ PASS | 4 user stories with acceptance scenarios in spec.md |
| Single Responsibility | ✅ PASS | State checks extracted to `OnboardingStateChecker`; UI wiring stays in Activity |
| Open/Closed | ✅ PASS | Interface introduced; existing Dashboard logic extended, not modified |
| Dependency Inversion | ✅ PASS | `DashboardActivity` depends on `OnboardingStateChecker` interface, not concrete impl |
| TDD | ✅ PASS | Unit tests for `OnboardingStateChecker` logic planned before implementation |
| No unjustified complexity | ✅ PASS | `OnboardingStateChecker` interface justified by testability requirement |

**Post-design re-check**: No violations introduced by Phase 1 design. `OnboardingStateChecker` is a minimal 2-method interface — justified by constitution's TDD requirement.

## Project Structure

### Documentation (this feature)

```text
specs/011-onboarding-setup-screen/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output (stub, fill after implement)
├── contracts/
│   └── OnboardingStateChecker-interface.md
└── tasks.md             # Phase 2 output (/speckit.tasks — NOT created here)
```

### Source Code Changes

```text
app/src/main/java/com/nutritrack/app/ui/
├── OnboardingStateChecker.java          # NEW — interface
├── DefaultOnboardingStateChecker.java   # NEW — production implementation
└── DashboardActivity.java               # MODIFIED — showSignInScreen(), onResume()

app/src/main/res/layout/
└── activity_sign_in.xml                 # MODIFIED — add "Set Sheet ID" button

app/src/main/res/values/
└── strings.xml                          # MODIFIED — add "Signed in", "Sheet ID saved" strings

app/src/test/java/com/nutritrack/app/ui/
└── OnboardingSetupTest.java             # NEW — unit tests for state logic
```

**Structure Decision**: Single-project Android app (Option 3). No new Activity. All UI changes in existing `DashboardActivity` and `activity_sign_in.xml` layout.

## Implementation Phases

### Phase A: Interface & Unit Tests (TDD — write tests first)

1. Create `OnboardingStateChecker` interface
2. Create `OnboardingSetupTest` with Mockito mocks — **must fail before step 3**
3. Create `DefaultOnboardingStateChecker` to make tests pass

### Phase B: Layout Update

4. Update `activity_sign_in.xml` — add "Set Sheet ID" button below "Sign In with Google"
5. Add string resources: `btn_signed_in`, `btn_sheet_id_saved`, `btn_set_sheet_id`

### Phase C: DashboardActivity Wiring

6. Inject `OnboardingStateChecker` into `showSignInScreen()`
7. Set initial button states based on current onboarding state
8. Wire "Sign In with Google" button (existing behavior — no change to sign-in flow)
9. Wire "Set Sheet ID" button → `startActivityForResult(SettingsActivity, RC_SETTINGS)`
10. Add `onResume()` override — re-check both conditions, update button states, auto-navigate if both true

### Phase D: Verify Returning User Path

11. Verify `DashboardActivity.onCreate()` still auto-skips setup screen when both conditions met on launch (existing behavior preserved)

## Complexity Tracking

No constitution violations to justify.
