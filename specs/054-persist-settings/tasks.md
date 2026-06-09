# Tasks: Persist Settings Across App Reinstalls

**Input**: Design documents from `/specs/054-persist-settings/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, quickstart.md ✅

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to
- Include exact file paths in descriptions

---

## Phase 1: Setup

*(No new project structure needed — `app/src/main/res/xml/` already exists; all infrastructure is in place.)*

---

## Phase 2: Foundational — No Blocking Prerequisites

*(All required infrastructure already exists. No foundational tasks needed before User Story 1.)*

---

## Phase 3: User Story 1 — Settings Survive an App Reinstall (Priority: P1)

**Story goal**: All user settings (body stats, weight-loss goal, nutrition goals, spreadsheet ID) are automatically backed up and restored across app reinstalls. On first launch after restore, a brief "Settings restored" toast confirms the recovery.

**Independent test criteria**: Configure all settings. Run `adb shell bmgr backupnow com.nutritrack.app`. Uninstall. Reinstall. Open app — verify all settings are pre-filled and the toast appears once.

- [X] T001 [P] [US1] Write unit tests in `app/src/test/java/com/nutritrack/app/util/RestoreDetectorTest.java`: `freshInstall_noSettingsSet_doesNotShowToast` (restore_ack absent + all-default settings → false), `firstLaunchAfterRestore_settingsPresent_showsToast` (restore_ack absent + body_weight_lbs > 0 → true), `subsequentLaunch_restoreAckAlreadySet_doesNotShowToast` (restore_ack = true + non-default settings → false), `restoreAck_isWrittenAfterFirstCheck` (verify `restore_ack` key is set to true in `nutritrack_runtime` prefs after shouldShowRestoreToast runs)
- [X] T002 [US1] Create `app/src/main/java/com/nutritrack/app/util/RestoreDetector.java`: single public static method `shouldShowRestoreToast(Context context)` — reads `restore_ack` boolean (default false) from `getSharedPreferences("nutritrack_runtime", MODE_PRIVATE)`; immediately writes `restore_ack = true`; returns `SettingsActivity.getSpreadsheetId(context) != null && !empty` OR `SettingsActivity.getBodyWeightLbs(context) > 0`; returns false if `restore_ack` was already true
- [X] T003 [P] [US1] Create `app/src/main/res/xml/backup_rules.xml` (API 26–30 format): `<full-backup-content>` with `<include domain="sharedpref" path="nutritrack_settings.xml" />`
- [X] T004 [P] [US1] Create `app/src/main/res/xml/data_extraction_rules.xml` (API 31+ format): `<data-extraction-rules>` containing both `<cloud-backup>` and `<device-transfer>` sections, each with `<include domain="sharedpref" path="nutritrack_settings.xml" />`
- [X] T005 [P] [US1] Add `<string name="settings_restored">Settings restored</string>` to `app/src/main/res/values/strings.xml`
- [X] T006 [US1] Update `app/src/main/AndroidManifest.xml`: add `android:fullBackupContent="@xml/backup_rules"` and `android:dataExtractionRules="@xml/data_extraction_rules"` to the `<application>` element (alongside the existing `android:allowBackup="true"`)
- [X] T007 [US1] Update `DashboardActivity.onCreate()` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: after `super.onCreate()` and `setContentView()`, add `if (RestoreDetector.shouldShowRestoreToast(this)) { Toast.makeText(this, R.string.settings_restored, Toast.LENGTH_SHORT).show(); }`

---

## Phase 4: Polish & Cross-Cutting Concerns

- [X] T008 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew test` and fix any failures
- [X] T009 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew lint` and fix any new warnings

---

## Dependencies

```
T001 (write tests) can run in parallel with T003, T004, T005 (different files, no shared state)
T002 (RestoreDetector impl) → depends on T001 (TDD: tests written first)
T006 (manifest) → depends on T003 and T004 (xml resources must exist before referencing)
T007 (DashboardActivity) → depends on T002 and T005 (class + string must exist)
T008 (unit tests) → depends on T002
T009 (lint) → depends on T008
```

## Parallel Opportunities

- T001, T003, T004, T005 can all run simultaneously (different files, no dependencies)
- T002 must wait for T001; T006 must wait for T003+T004; T007 must wait for T002+T005

## Implementation Strategy

**MVP (single story)**: T001 → T002 → T003+T004+T005 (parallel) → T006 → T007 → T008 → T009

This feature has one user story, so all tasks are the MVP.
