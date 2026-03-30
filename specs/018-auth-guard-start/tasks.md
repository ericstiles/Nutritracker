# Tasks: Auth Guard on App Start

**Input**: Design documents from `/specs/018-auth-guard-start/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, quickstart.md ✓

**Note**: Two targeted code changes only. No new Activities, no data model, no contracts. TDD: tests must be written and confirmed to fail before implementation.

## Format: `[ID] [P?] [Story] Description`

---

## Phase 1: Setup

- [X] T001 Read `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` and `MainActivity.java` in full to confirm current auth guard and sign-out implementation match research.md findings

---

## Phase 2: User Story 1 — Auth Guard on Launch & Sign-out (Priority: P1) 🎯

**Goal**: Sign-out clears the back stack; secondary activities redirect to sign-in when credential is missing; launch behavior is verified by tests.

**Independent Test**: Run `DashboardActivityTest` suite — all tests pass. Manual: clear app data, launch, see sign-in screen; sign out, press back, app exits (dashboard never shown again).

### Tests for User Story 1 (TDD — write first, must FAIL before implementation)

- [X] T002 [P] [US1] Write Espresso test `showsSignInScreenOnLaunchWhenNoAccountPresent` in `app/src/androidTest/java/com/nutritrack/app/ui/DashboardActivityTest.java` — launch Activity, verify sign-in button (`R.id.btnSignIn`) is displayed
- [X] T003 [P] [US1] Write Espresso test `signOutClearsCredentialAndShowsSignIn` in `app/src/androidTest/java/com/nutritrack/app/ui/DashboardActivityTest.java` — call signOut() via onActivity, verify `MainActivity.sharedCredential` is null

### Implementation for User Story 1

- [X] T004 [US1] Fix `signOut()` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` — replace `showSignInScreen()` call with `startActivity(new Intent(this, DashboardActivity.class).setFlags(FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK))` + `finish()`
- [X] T005 [US1] Fix null credential check in `app/src/main/java/com/nutritrack/app/ui/MainActivity.java` — replace `Toast + finish()` with `startActivity(new Intent(this, DashboardActivity.class).setFlags(FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK))` + `finish()`
- [X] T006 [US1] Build test APK and confirm tests compile — `./gradlew assembleDebugAndroidTest`

---

## Phase 3: Polish & Validation

- [X] T007 Build and run unit tests: `./gradlew test` — confirm no regressions
- [ ] T008 Manual verification per quickstart.md: build, install, run all 7 verification steps
- [X] T009 Commit: `feat: add auth guard back-stack clearing on sign-out`

---

## Dependencies & Execution Order

- T001 first (read source)
- T002–T003 in parallel (different test methods; create the file on T002, add method on T003)
- T004–T005 in parallel (different files, no dependency on each other)
- T006 after T002–T005
- T007–T009 after T006

---

## Notes

- Total tasks: 9
- Code changes: 2 files (DashboardActivity, MainActivity) + 1 new test file
- Tests must FAIL before T004–T005 are implemented (TDD red phase)
- Back-stack clearing is verified manually per quickstart.md step 3 (pressing back after sign-out)
