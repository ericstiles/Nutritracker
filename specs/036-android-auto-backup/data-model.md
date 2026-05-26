# Data Model: Android Auto Backup

**Branch**: `036-android-auto-backup` | **Date**: 2026-05-25

---

## Overview

This feature introduces no new database tables. It reorganizes existing SharedPreferences storage and adds a restore-detection UUID. The SQLite database (`nutritrack.db`) is backed up unchanged.

---

## SharedPreferences Schema

### `nutritrack_settings` (backed up)

Existing file. All keys are backed up to Google Drive. No changes to key names or types.

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| `protein_goal` | `int` | 150 | Daily protein goal in grams |
| `fiber_goal` | `int` | 30 | Daily fiber goal in grams |
| `install_uuid` | `String` | (generated) | UUID written on first install; backed up; used for restore detection |

> **Note**: `spreadsheet_id` is **removed** from this file and moved to `nutritrack_credentials`.

### `nutritrack_credentials` (excluded from backup)

New file. Excluded from Android Auto Backup via both `backup_rules.xml` and `data_extraction_rules.xml`. Cleared on every fresh install (not restored from backup).

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| `spreadsheet_id` | `String` | null | Google Sheets spreadsheet ID configured by the user |
| `install_uuid` | `String` | (generated) | UUID written on first install; excluded from backup; compared against `nutritrack_settings.install_uuid` to detect restores |

---

## Restore Detection State Machine

```
State: UNINITIALIZED
  → On first launch (both UUIDs absent):
      Write matching UUIDs to both prefs files
      → State: NORMAL

State: NORMAL
  → On every launch (UUIDs match):
      No action
      → State: NORMAL

State: RESTORED
  → On first launch after restore (backed-up UUID present, credentials UUID absent or differs):
      Show one-time Toast notice
      Write backed-up UUID to credentials prefs (sync)
      → State: NORMAL
```

**Transition trigger**: `RestoreDetector.checkAndNotify(Context)` called from `DashboardActivity.onResume()`.

---

## Backup Coverage Matrix

| Data | Stored In | Backed Up? | Rationale |
|------|-----------|-----------|-----------|
| Food entries | `nutritrack.db` | Yes | Core user data |
| Workout entries | `nutritrack.db` | Yes | Core user data |
| Food list | `nutritrack.db` | Yes | Core user data |
| Protein goal | `nutritrack_settings` | Yes | User preference |
| Fiber goal | `nutritrack_settings` | Yes | User preference |
| Spreadsheet ID | `nutritrack_credentials` | **No** | Credential — security exclusion |
| Install UUID (backed-up copy) | `nutritrack_settings` | Yes | Restore detection anchor |
| Install UUID (excluded copy) | `nutritrack_credentials` | **No** | Restore detection comparator |

---

## Migration Notes

- Existing installs that have a `spreadsheet_id` stored in `nutritrack_settings` will lose access to it after update (the key no longer exists there). `SettingsActivity` must handle `null` return from `nutritrack_credentials` gracefully (existing null-check already present; user is prompted to re-enter ID on the next Sheets action).
- No database migration needed (`onUpgrade` in `NutriTrackDatabase` is not triggered by this change).
- No existing SharedPreferences keys are renamed — only the file for `spreadsheet_id` changes.
