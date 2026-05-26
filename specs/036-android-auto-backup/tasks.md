# Tasks: Android Auto Backup (036-android-auto-backup)

**Input**: Design documents from `/specs/036-android-auto-backup/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓, contracts/ ✓

**TDD**: Tests are written FIRST. Every RestoreDetector and credential-isolation task pair begins with a failing test before the implementation task.

**Organization**: Tasks grouped by user story for independent delivery.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no shared dependencies)
- **[US#]**: Which user story this task belongs to
- All paths are relative to `app/src/`

---

## Phase 1: Setup — Backup Rules XML + Manifest

**Purpose**: Create the declarative backup exclusion infrastructure that both user stories depend on. These are pure configuration files — no Java changes.

**⚠️ CRITICAL**: Both user stories depend on this phase.

- [x] T001 [P] Create `main/res/xml/backup_rules.xml` with pre-API 31 `<full-backup-content>` rules excluding `nutritrack_credentials.xml` from `sharedpref` domain
- [x] T002 [P] Create `main/res/xml/data_extraction_rules.xml` with API 31+ `<data-extraction-rules>` excluding `nutritrack_credentials.xml` from both `cloud-backup` and `device-transfer`
- [x] T003 Update `main/AndroidManifest.xml` `<application>` element: add `android:fullBackupContent="@xml/backup_rules"` and `android:dataExtractionRules="@xml/data_extraction_rules"` (keep existing `android:allowBackup="true"`)

**Checkpoint**: `./gradlew lint` passes — backup rule XML attributes are valid.

---

## Phase 2: User Story 1 — Data Survives Reinstall (Priority: P1) 🎯 MVP

**Goal**: The platform backs up the SQLite database automatically. A `RestoreDetector` detects the first launch after a restore and shows a one-time informational Toast.

**Independent Test**: Force backup via `adb shell bmgr backupnow com.nutritrack.app`, uninstall, reinstall. On first launch, a Toast appears noting entries from the last 24 hours may not appear. Dashboard shows all previously backed-up entries.

**Acceptance scenarios covered**: US1-1, US1-2, US1-3, US1-4

- [x] T004 [US1] Write failing unit tests for `RestoreDetector.checkAndNotify()` covering: fresh install writes matching UUIDs to both prefs (no Toast), normal launch with matching UUIDs (no Toast), restore detected with backed-up UUID present and credentials UUID absent (UUID synced), restore detected with mismatched UUIDs (UUID synced), subsequent launch after restore (no Toast) in `test/java/com/nutritrack/app/util/RestoreDetectorTest.java`
- [x] T005 [US1] Implement `RestoreDetector` — reads `install_uuid` from `nutritrack_settings` (backed-up) and `nutritrack_credentials` (excluded); on mismatch shows `Toast.LENGTH_LONG` with "Your data was restored from a recent backup — entries from the last 24 hours may not appear"; syncs UUID into excluded prefs so notice never repeats in `main/java/com/nutritrack/app/util/RestoreDetector.java`
- [x] T006 [US1] Add `RestoreDetector.checkAndNotify(this)` call at the top of `DashboardActivity.onResume()` in `main/java/com/nutritrack/app/ui/DashboardActivity.java`

**Checkpoint**: `./gradlew test` passes. Manual backup/restore cycle shows Toast on first launch only. Dashboard entries correct.

---

## Phase 3: User Story 2 — Sensitive Data Excluded (Priority: P2)

**Goal**: The `spreadsheet_id` credential lives in a separate SharedPreferences file (`nutritrack_credentials`) that is excluded from backup by the rules in Phase 1. After restore, Settings shows a blank spreadsheet ID.

**Independent Test**: After backup restore, navigate to Settings — the spreadsheet ID field is blank. All other settings (protein goal, fiber goal) retain their backed-up values.

**Acceptance scenarios covered**: US2-1, US2-2

- [x] T007 [US2] Write failing unit test verifying that `SettingsActivity.getSpreadsheetId(context)` reads from SharedPreferences named `"nutritrack_credentials"` (not `"nutritrack_settings"`) and that `SettingsActivity.saveSpreadsheetId(context, id)` writes to `"nutritrack_credentials"` in `test/java/com/nutritrack/app/ui/SettingsActivityCredentialTest.java`
- [x] T008 [US2] In `main/java/com/nutritrack/app/ui/SettingsActivity.java`: add `private static final String CREDENTIALS_PREFS_NAME = "nutritrack_credentials"` constant; update `saveSpreadsheetId` and `getSpreadsheetId` to open `CREDENTIALS_PREFS_NAME` instead of `PREFS_NAME`. All other static methods (`saveProteinGoal`, `getProteinGoal`, `saveFiberGoal`, `getFiberGoal`) remain on `PREFS_NAME` — no change.
- [x] T009 [US2] Run `./gradlew test` and verify all unit tests pass (including pre-existing tests that call `getSpreadsheetId`). Fix any regressions caused by the prefs file rename — target: zero new failures.

**Checkpoint**: US2 complete. `./gradlew test` green. Manual verify: after reinstall, Settings shows blank spreadsheet ID; protein/fiber goals are restored.

---

## Final Phase: Polish & Cross-Cutting Concerns

**Purpose**: Instrumented verification, lint, and manual backup/restore sign-off.

- [x] T010 [P] Write instrumented integration test `BackupExclusionTest`: create a SharedPreferences value in `nutritrack_credentials`, read `nutritrack_settings` prefs and assert it contains no `spreadsheet_id` key, assert `nutritrack_credentials` contains `spreadsheet_id` — verifies the file split is correct on a real Android device in `androidTest/java/com/nutritrack/app/backup/BackupExclusionTest.java` ⚠️ Requires connected device: `./gradlew connectedAndroidTest`
- [x] T011 [P] Run `./gradlew lint` and resolve any warnings introduced by the new XML files or `RestoreDetector` class
- [ ] T012 Manual backup/restore sign-off per `quickstart.md`: force backup via `adb shell bmgr backupnow com.nutritrack.app`, uninstall, reinstall, verify: (a) Toast appears once, (b) entries present, (c) spreadsheet ID blank, (d) protein/fiber goals restored — document result in a comment on this task

---

## Dependencies

```
T001, T002 → T003
T003 → T004 → T005 → T006
T003 → T007 → T008 → T009
T006, T009 → T010, T011, T012
```

## Parallel Execution Opportunities

| Phase | Can run in parallel |
|-------|---------------------|
| Phase 1 (Setup) | T001 and T002 simultaneously |
| Phase 2 (US1) and Phase 3 (US2) | Can start simultaneously after Phase 1; T004/T007 can run in parallel |
| Final Phase | T010 and T011 simultaneously |

## Implementation Strategy (MVP First)

**MVP**: Phases 1 + 2 — delivers US1 (database backed up and restored; one-time Toast notice). App data survives reinstall after Phase 2.

**Full delivery**: Add Phase 3 (US2 credential isolation) before any release, so restore does not carry over the spreadsheet ID.

---

## Summary

| Phase | Tasks | User Story |
|-------|-------|-----------|
| Phase 1: Setup (XML + Manifest) | T001–T003 | — |
| Phase 2: US1 Restore Detection | T004–T006 | US1 (P1) |
| Phase 3: US2 Credential Isolation | T007–T009 | US2 (P2) |
| Final: Polish | T010–T012 | — |
| **Total** | **12 tasks** | |
