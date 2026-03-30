# Tasks: Setup Guard — Sheets ID Check

**Input**: Design documents from `/specs/019-sheets-setup-guard/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, quickstart.md ✓

**Note**: Two targeted code changes + 1 layout change. No new screens. TDD: tests must be written and confirmed to fail before implementation.

## Format: `[ID] [P?] [Story] Description`

---

## Phase 1: Setup

- [X] T001 Read `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` and `SettingsActivity.java` in full to confirm current `onSignedIn()` structure, `EXTRA_FROM_SETUP` absence, and `btnSave` behavior match research.md findings

---

## Phase 2: User Story 1 — Sheets ID Guard (Priority: P1) 🎯

**Goal**: After sign-in, redirect to SettingsActivity if no Sheets ID is saved; SettingsActivity in setup mode shows a message, blocks back-press, and navigates to dashboard after save.

**Independent Test**: Clear app data, sign in, verify Settings screen appears. Enter a Sheets ID, tap Save, verify dashboard appears. Press back — app exits (not Settings). Returning launch goes directly to dashboard.

### Tests for User Story 1 (TDD — write first, must FAIL before implementation)

- [X] T002 [P] [US1] Write Espresso test `setupMode_showsSetupMessage` in `app/src/androidTest/java/com/nutritrack/app/ui/SettingsActivityTest.java` — launch SettingsActivity with `EXTRA_FROM_SETUP=true`, verify `R.id.textSetupMessage` is displayed
- [X] T003 [P] [US1] Write Espresso test `setupMode_sheetsIdSaved_navigatesToDashboard` in `app/src/androidTest/java/com/nutritrack/app/ui/SettingsActivityTest.java` — launch with `EXTRA_FROM_SETUP=true`, enter a non-empty spreadsheet ID, click Save, verify `DashboardActivity` is the foreground activity (or sign-in button visible)
- [X] T004 [P] [US1] Write Espresso test `normalMode_saveNavigatesBack` in `app/src/androidTest/java/com/nutritrack/app/ui/SettingsActivityTest.java` — launch SettingsActivity normally (no extra), enter ID, click Save, verify `isFinishing()` is true

### Implementation for User Story 1

- [X] T005 [US1] Add `EXTRA_FROM_SETUP` constant and `fromSetup` boolean field to `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java`
- [X] T006 [US1] Add `textSetupMessage` TextView (initially `visibility="gone"`) to `app/src/main/res/layout/activity_settings.xml`
- [X] T007 [US1] In `SettingsActivity.onCreate()`: read `EXTRA_FROM_SETUP` extra; if true, set `fromSetup=true` and show `textSetupMessage` with text from strings.xml in `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java`
- [X] T008 [US1] Override `onBackPressed()` and update `onSupportNavigateUp()` in `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java`: if `fromSetup`, call `moveTaskToBack(true)` instead of `finish()`
- [X] T009 [US1] Update `btnSave` listener in `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java`: if `fromSetup` and ID is non-empty, navigate to `DashboardActivity` with `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK` + `finish()`; otherwise keep existing `finish()`
- [X] T010 [US1] Add setup guard to `DashboardActivity.onSignedIn()` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: after setting `MainActivity.sharedCredential`, call `SettingsActivity.getSpreadsheetId(this)`; if null or empty, launch `SettingsActivity` with `EXTRA_FROM_SETUP=true` + `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK` + `finish()` and return
- [X] T011 [US1] Add `setup_required_message` string to `app/src/main/res/values/strings.xml` with value "A Sheets spreadsheet ID is required to use the app"

---

## Phase 3: Polish & Validation

- [X] T012 Build test APK to confirm tests compile: `./gradlew assembleDebugAndroidTest`
- [X] T013 Build and run unit tests: `./gradlew test` — confirm no regressions
- [X] T014 Commit: `feat: add setup guard requiring Sheets ID before dashboard`
- [ ] T015 Manual verification per quickstart.md: build, install, run all 6 verification steps

---

## Dependencies & Execution Order

- T001 first (read source)
- T002–T004 in parallel (same file, different methods — create file on T002, add methods on T003–T004)
- T005–T011 can run in order (T005 before T007–T009; T006 before T007; T011 independent)
- T012 after T002–T011
- T013–T015 after T012

---

## Notes

- Total tasks: 15
- Code changes: 3 files (DashboardActivity, SettingsActivity, activity_settings.xml) + 1 new test file + strings.xml
- Tests must FAIL before T005–T010 are implemented (TDD red phase)
- `EXTRA_FROM_SETUP` is a public constant on SettingsActivity — used in tests and DashboardActivity
- The `textSetupMessage` ID must be defined in layout before tests can reference it (T006 must precede running T002–T004)
