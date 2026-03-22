# Tasks: Onboarding Setup Screen

**Input**: Design documents from `/specs/011-onboarding-setup-screen/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, contracts/ ✅

**Organization**: Tasks grouped by user story for independent implementation and testing.
**TDD**: Constitution requires Red-Green-Refactor. Tests MUST be written and verified to FAIL before implementation.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story ([US1]–[US4])

---

## Phase 1: Setup

**Purpose**: New files and string resources needed before any story work begins.

- [x] T001 Create `app/src/main/java/com/nutritrack/app/ui/OnboardingStateChecker.java` — empty interface stub (2 method signatures, no body)
- [x] T002 [P] Add string resources to `app/src/main/res/values/strings.xml`: `btn_set_sheet_id`, `btn_signed_in`, `btn_sheet_id_saved`

---

## Phase 2: Foundational (Blocking — TDD Red Phase)

**Purpose**: Write all unit tests FIRST and verify they FAIL before writing any implementation.

**⚠️ CRITICAL**: No user story implementation can begin until tests are written and confirmed failing.

- [x] T003 Create `app/src/test/java/com/nutritrack/app/ui/OnboardingSetupTest.java` — write all unit tests using Mockito mock of `OnboardingStateChecker`:
  - `shouldEnableSignInButtonWhenNotSignedIn()`
  - `shouldDisableSignInButtonAndShowSignedInLabelWhenSignedIn()`
  - `shouldEnableSheetIdButtonWhenSheetIdNotSaved()`
  - `shouldDisableSheetIdButtonAndShowSavedLabelWhenSheetIdSaved()`
  - `shouldAutoNavigateWhenBothConditionsMet()`
  - `shouldNotAutoNavigateWhenOnlySignedIn()`
  - `shouldNotAutoNavigateWhenOnlySheetIdSaved()`
- [x] T004 Run `./gradlew test` — confirm T003 tests FAIL (RED). Do not proceed until confirmed failing.

**Checkpoint**: Tests written, confirmed failing. Implementation may now begin.

---

## Phase 3: User Story 1 — First-Time Setup, Neither Step Complete (Priority: P1) 🎯 MVP

**Goal**: Setup screen shows both buttons enabled for fresh installs; each button disables with updated label when its condition becomes true.

**Independent Test**: Fresh install (no sign-in, no Sheet ID) → both buttons enabled. Complete sign-in → sign-in button disabled, shows "Signed in". Open Settings, save Sheet ID → Sheet ID button disabled, shows "Sheet ID saved".

### Implementation

- [x] T005 [US1] Implement `DefaultOnboardingStateChecker` in `app/src/main/java/com/nutritrack/app/ui/DefaultOnboardingStateChecker.java`:
  - `isSignedIn(context)` → `GoogleSignIn.getLastSignedInAccount(context) != null`
  - `isSheetIdSaved(context)` → `SettingsActivity.getSpreadsheetId(context)` is non-null and non-empty
- [x] T006 [US1] Update `app/src/main/res/layout/activity_sign_in.xml` — add "Set Sheet ID" `Button` below the existing sign-in button (id: `btnSetSheetId`)
- [x] T007 [US1] Update `DashboardActivity.showSignInScreen()` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`:
  - Instantiate `DefaultOnboardingStateChecker`
  - Read `isSignedIn` and `isSheetIdSaved` from checker
  - Set sign-in button: enabled/disabled + label (`Sign In with Google` or `Signed in`)
  - Set Sheet ID button: enabled/disabled + label (`Set Sheet ID` or `Sheet ID saved`)
  - Wire Sheet ID button → `startActivityForResult(new Intent(this, SettingsActivity.class), RC_SETTINGS)` (add `RC_SETTINGS = 1003` constant)
  - Wire sign-in button (existing `googleSignInClient.getSignInIntent()` — no change to sign-in flow)
- [x] T008 [US1] Run `./gradlew test` — confirm T003 tests now PASS (GREEN) with `DefaultOnboardingStateChecker` in place.

**Checkpoint**: User Story 1 fully functional. Fresh-install flow works end-to-end.

---

## Phase 4: User Story 2 — Both Steps Complete, Auto-Navigate (Priority: P1)

**Goal**: App navigates to Dashboard automatically the moment both sign-in and Sheet ID conditions are satisfied — no extra tap required.

**Independent Test**: Complete sign-in while Sheet ID is already saved → Dashboard loads immediately. Save Sheet ID while already signed in → Dashboard loads immediately on return from Settings.

### Implementation

- [x] T009 [US2] Add `onResume()` override to `DashboardActivity` — called when returning from SettingsActivity or after sign-in:
  - Only execute when currently showing the sign-in layout (guard: check if `btnSignIn` view exists)
  - Re-read `isSignedIn` and `isSheetIdSaved` via `OnboardingStateChecker`
  - Update button enabled state and labels to reflect current state
  - If both conditions met: call `onSignedIn(GoogleSignIn.getLastSignedInAccount(this))` to navigate to Dashboard
- [x] T010 [US2] Handle `RC_SETTINGS` in `DashboardActivity.onActivityResult()` — no action needed (onResume handles re-check), but add log entry for debugging: `Log.d(TAG, "onActivityResult: returned from Settings")`

**Checkpoint**: Both P1 user stories complete. Auto-navigate works in all paths.

---

## Phase 5: User Story 3 — Returning User Bypass (Priority: P2)

**Goal**: Users with both conditions already met on launch go directly to Dashboard — setup screen never appears.

**Independent Test**: With valid sign-in and Sheet ID saved, force-close and reopen → Dashboard loads directly, no setup screen shown.

### Implementation

- [x] T011 [US3] Verify `DashboardActivity.onCreate()` preserves existing skip-to-dashboard path — no code change expected. Confirm by code review that `GoogleSignIn.getLastSignedInAccount()` check at line ~83 still calls `onSignedIn()` directly when account is non-null AND Sheet ID is saved. If Sheet ID is not checked there today, add check: if signed in but no Sheet ID, fall through to `showSignInScreen()`.

**Checkpoint**: Returning users bypass setup screen. All three paths work correctly on launch.

---

## Phase 6: User Story 4 — Sign Out and Return (Priority: P3)

**Goal**: After sign-out, setup screen re-enables the sign-in button while preserving the disabled Sheet ID button if Sheet ID is still saved.

**Independent Test**: Sign in → save Sheet ID → Dashboard loads → sign out via three-dot menu → setup screen shows: sign-in button enabled, Sheet ID button disabled ("Sheet ID saved").

### Implementation

- [x] T012 [US4] Verify `DashboardActivity.signOut()` calls `showSignInScreen()` (or equivalent) after sign-out completes — `onResume()` will handle button state re-evaluation. Confirm by code review; no code change expected if `showSignInScreen()` is called post-sign-out.

**Checkpoint**: All four user stories complete.

---

## Phase 7: Polish & Cross-Cutting Concerns

- [x] T013 [P] Add `RC_SETTINGS = 1003` constant to `DashboardActivity` alongside existing `RC_SIGN_IN` and `RC_REAUTH` — verify no constant collisions
- [x] T014 Run `./gradlew test` — full test suite green
- [ ] T015 Manual verification per `specs/011-onboarding-setup-screen/quickstart.md` — all 8 scenarios
- [x] T016 Update `specs/011-onboarding-setup-screen/quickstart.md` — fill in "What Was Built" section with actual files changed and any deviations from plan

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: No dependencies — start immediately
- **Phase 2 (Foundational)**: Depends on Phase 1 — BLOCKS all user story phases
- **Phase 3 (US1)**: Depends on Phase 2 completion
- **Phase 4 (US2)**: Depends on Phase 3 (uses `OnboardingStateChecker` from T005)
- **Phase 5 (US3)**: Depends on Phase 2; independent of Phase 3/4 (different code path)
- **Phase 6 (US4)**: Depends on Phase 3/4 (sign-out path uses same setup screen)
- **Phase 7 (Polish)**: Depends on all story phases

### Within Each Phase

- Tests written and FAIL before implementation (TDD Red-Green)
- `OnboardingStateChecker` interface (T001) before `DefaultOnboardingStateChecker` (T005)
- Layout change (T006) before `DashboardActivity` wiring (T007)

### Parallel Opportunities

- T001 and T002 can run in parallel (different files)
- T013 can run in parallel with T014/T015

---

## Parallel Example: Phase 1

```
Task: T001 — Create OnboardingStateChecker.java
Task: T002 — Add string resources to strings.xml
(Both are independent files, no dependencies)
```

---

## Implementation Strategy

### MVP (P1 Stories Only)

1. Complete Phase 1: Setup (T001–T002)
2. Complete Phase 2: Foundational TDD — write tests, confirm RED (T003–T004)
3. Complete Phase 3: User Story 1 — button states (T005–T008)
4. Complete Phase 4: User Story 2 — auto-navigate (T009–T010)
5. **STOP and VALIDATE**: Both P1 stories work — this is a shippable increment

### Full Delivery

6. Complete Phase 5: US3 — returning user bypass
7. Complete Phase 6: US4 — sign-out and return
8. Complete Phase 7: Polish and verify

---

## Notes

- All 6 new/modified files are small and focused — no file exceeds ~50 lines of new code
- `OnboardingStateChecker` interface is the key testability seam — mock it in all unit tests
- `onResume()` is the single re-check point — keeps logic in one place
- `RC_SETTINGS = 1003` must not collide with `RC_SIGN_IN = 1001` or `RC_REAUTH = 1002`
- Sign-in flow itself (Google OAuth) is unchanged — only the button wiring and post-sign-in state check are new
