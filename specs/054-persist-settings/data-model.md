# Data Model: Persist Settings Across App Reinstalls

## Overview

This feature introduces no new database tables or schema changes. It operates entirely within the Android SharedPreferences layer. Two SharedPreferences files are relevant: the existing `nutritrack_settings` (backed up) and the new `nutritrack_runtime` (not backed up).

---

## Entity: UserSettings (existing — `nutritrack_settings`)

Stored in `SharedPreferences` file: `nutritrack_settings`

**Backup status**: INCLUDED in Auto Backup

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| `spreadsheet_id` | String | null | Google Sheets ID for food list import |
| `protein_goal_grams` | int | 120 | Daily protein target in grams |
| `fiber_goal_grams` | int | 25 | Daily fiber target in grams |
| `body_sex` | String | "" | User sex (used in TDEE calculation) |
| `body_age` | int | 0 | User age in years |
| `body_weight_lbs` | int | 0 | User body weight in pounds |
| `body_height_feet` | int | -1 | Height — feet component |
| `body_height_inches` | int | 0 | Height — inches component |
| `body_activity_level` | String | "" | Activity level key (e.g., "Sedentary") |
| `body_weight_goal` | String | "" | Weight loss goal key (e.g., "lose_1_lb_week") |

**Validation rules**:
- All keys are optional — missing/default values are valid (FR-006: fresh install)
- Invalid `body_activity_level` or `body_weight_goal` values (e.g., from an old version) are ignored; the default is used for that field only (edge case in spec)

---

## Entity: RestoreState (new — `nutritrack_runtime`)

Stored in `SharedPreferences` file: `nutritrack_runtime`

**Backup status**: EXCLUDED from Auto Backup

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| `restore_ack` | boolean | false | True once the restore toast has been shown (or skipped on fresh install) |

**Lifecycle**:
1. **Fresh install**: `restore_ack` is absent (defaults to `false`) → `RestoreDetector` checks settings → all default → sets `restore_ack = true` without showing toast
2. **User configures settings**: `restore_ack = true` in runtime (already set) → no further checks
3. **Reinstall**: Auto Backup restores `nutritrack_settings`; `nutritrack_runtime` is NOT restored → `restore_ack` returns to `false`
4. **First launch after reinstall**: `restore_ack = false`, settings non-default → toast shown → `restore_ack = true`
5. **Subsequent launches after reinstall**: `restore_ack = true` → no toast

---

## Relationships

```
nutritrack_settings (backed up)
  └── read by: RestoreDetector.hasRestoredSettings()
        └── checks: spreadsheet_id != null || body_weight_lbs > 0

nutritrack_runtime (not backed up)
  └── read/written by: RestoreDetector.shouldShowRestoreToast()
        └── key: restore_ack (boolean sentinel)

DashboardActivity.onCreate()
  └── calls: RestoreDetector.shouldShowRestoreToast(context)
        └── if true: shows Toast(R.string.settings_restored)
```

---

## What is NOT Backed Up

| Resource | Reason |
|----------|--------|
| `nutritrack_cache.xml` | Food list cache — ephemeral, re-imported from Sheets on demand |
| `nutritrack_runtime.xml` | Restore sentinel — must NOT be backed up for detection to work |
| SQLite database (`nutritrack.db`) | Food entries, workout entries, food list — explicitly out of scope (FR-007) |
