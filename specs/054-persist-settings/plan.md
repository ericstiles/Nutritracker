# Implementation Plan: Persist Settings Across App Reinstalls

**Branch**: `054-persist-settings` | **Date**: 2026-06-08 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/054-persist-settings/spec.md`

## Summary

Enable Android Auto Backup for the `nutritrack_settings` SharedPreferences file so all user settings (body stats, weight-loss goal, nutrition goals, spreadsheet ID) survive an uninstall/reinstall automatically. On first launch after a restore, show a brief "Settings restored" toast. No user action is required; no SQLite data is included in the backup.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK (SharedPreferences, BackupManager, Toast) — no new third-party libraries
**Storage**: SharedPreferences — `nutritrack_settings` (backed up), `nutritrack_cache` (excluded), `nutritrack_runtime` (excluded — new sentinel file)
**Testing**: JUnit 4 (unit), Espresso (instrumented — manual backup/restore test only)
**Target Platform**: Android API 26–34 (minSdk 26, targetSdk 34)
**Project Type**: Android mobile app
**Performance Goals**: No meaningful runtime overhead — restore detection is a single SharedPreferences read on app launch
**Constraints**: Must not back up the SQLite database; `nutritrack_cache.xml` must remain excluded; toast appears exactly once per reinstall
**Scale/Scope**: Single user, single device; backup keyed to Google account

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| **BDD** | PASS | Spec has 6 Given/When/Then acceptance scenarios covering all backup paths |
| **SRP** | PASS | `RestoreDetector` class isolates restore-sensing logic from `DashboardActivity` UI |
| **Open/Closed** | PASS | Backup rules are declarative XML — adding future keys to the backup requires no code change |
| **Dependency Inversion** | PASS | `RestoreDetector` receives `Context`; testable with Robolectric if needed |
| **TDD** | PASS | `RestoreDetectorTest` (unit) covers all three logical branches before implementation |

No violations requiring justification.

## Project Structure

### Documentation (this feature)

```text
specs/054-persist-settings/
├── plan.md              ← this file
├── research.md          ← Phase 0 output
├── data-model.md        ← Phase 1 output
├── quickstart.md        ← Phase 1 output
└── tasks.md             ← Phase 2 output (/speckit.tasks)
```

### Source Code Changes

```text
app/src/main/
├── AndroidManifest.xml                            ← add fullBackupContent + dataExtractionRules
├── res/xml/
│   ├── backup_rules.xml                           ← new: API 26–30 backup rules
│   └── data_extraction_rules.xml                  ← new: API 31+ backup rules
└── java/com/nutritrack/app/
    ├── ui/
    │   └── DashboardActivity.java                 ← add restore toast on onCreate
    └── util/
        └── RestoreDetector.java                   ← new: restore detection logic

app/src/main/res/values/strings.xml               ← add settings_restored string
app/src/test/java/com/nutritrack/app/util/
    └── RestoreDetectorTest.java                   ← new: unit tests
```

**Structure Decision**: Single-project Android app; all changes within the existing `app/` module. No new modules or build targets required.

## Complexity Tracking

No constitution violations. No complexity justification required.
