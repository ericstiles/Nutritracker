# Research: Persist Settings Across App Reinstalls

## Decision 1: Backup Mechanism — Android Auto Backup

**Decision**: Use Android Auto Backup (declarative XML rules, no custom `BackupAgent` class)

**Rationale**: Auto Backup requires zero user action and restores automatically on first post-reinstall launch — exactly what FR-005 requires. `android:allowBackup="true"` is already set in the manifest. Adding `android:fullBackupContent` (API 26–30) and `android:dataExtractionRules` (API 31+) with explicit rules for `nutritrack_settings.xml` is the minimal, standard approach. A custom `BackupAgentHelper` subclass would give more control (e.g., `onRestoreFinished()`) but adds unnecessary complexity given the simpler sentinel approach for toast detection (see Decision 3).

**Alternatives considered**:
- Custom `BackupAgentHelper` — would allow `onRestoreFinished()` callback for guaranteed restore detection, but requires writing a new class, registering it in the manifest, and managing the backup agent lifecycle. The sentinel pattern is simpler and equally reliable for this use case.
- Manual export/import (e.g., to a file the user shares) — requires user action, violates FR-005.
- Firebase Remote Config or cloud sync — external service dependency, requires auth beyond what's already in the app, overkill.

---

## Decision 2: Backup Rules XML Format

**Decision**: Provide BOTH `res/xml/backup_rules.xml` (old format, API 23–30) AND `res/xml/data_extraction_rules.xml` (new format, API 31+); reference both in the manifest

**Rationale**: `minSdk 26` means all devices are API 26+. However, API 31 introduced a new `<data-extraction-rules>` XML format with separate `<cloud-backup>` and `<device-transfer>` sections. On API 31+ devices the new format is used; on API 26–30 the old `<full-backup-content>` format applies. To ensure correct behavior across all supported devices, both must be provided.

**Old format** (`backup_rules.xml`, used on API 26–30):
```xml
<full-backup-content>
    <include domain="sharedpref" path="nutritrack_settings.xml" />
</full-backup-content>
```
With `<include>`, all other sharedpref files are automatically excluded. Explicit exclusions of `nutritrack_cache.xml` and `nutritrack_runtime.xml` are documented for clarity but not strictly required.

**New format** (`data_extraction_rules.xml`, used on API 31+):
```xml
<data-extraction-rules>
    <cloud-backup>
        <include domain="sharedpref" path="nutritrack_settings.xml" />
    </cloud-backup>
    <device-transfer>
        <include domain="sharedpref" path="nutritrack_settings.xml" />
    </device-transfer>
</data-extraction-rules>
```

**Manifest references**:
```xml
android:fullBackupContent="@xml/backup_rules"
android:dataExtractionRules="@xml/data_extraction_rules"
```

**Alternatives considered**:
- Single format only — old format is silently ignored on API 31+ if the new attribute is also present; new format doesn't exist below API 31. Providing only one format leaves a gap.
- Exclude-only rules — starting with exclude is error-prone (new SharedPreferences files added later are included by default). Include-only rules for `nutritrack_settings.xml` are safer.

---

## Decision 3: Restore Detection and Toast Mechanism

**Decision**: Sentinel key `restore_ack` in a non-backed-up `nutritrack_runtime` SharedPreferences file; check on `DashboardActivity.onCreate()` via a dedicated `RestoreDetector` utility class

**Rationale**: When Auto Backup restores data, it writes the backed-up SharedPreferences files before the app process starts. There is no runtime callback in the standard Auto Backup flow that fires in the app's main process on restore. The sentinel pattern exploits the asymmetry:
- `nutritrack_settings.xml` IS backed up → restored on reinstall (non-default values present)
- `nutritrack_runtime.xml` is NOT backed up → absent after reinstall (`restore_ack` defaults to `false`)

On first launch after reinstall: if `restore_ack == false` AND any meaningful setting is non-default, the app shows the toast and sets `restore_ack = true`. Subsequent launches see `restore_ack = true` and skip the toast.

**"Meaningful setting non-default" check**: `spreadsheet_id != null && !empty` OR `body_weight_lbs > 0`. Both are user-entered values with zero/null defaults that are absent on a genuine fresh install.

**Fresh-install behavior (FR-006)**: `restore_ack == false`, all settings at default → no toast shown → `restore_ack` set to `true` to suppress future checks. Correct.

**`RestoreDetector` class (SRP)**: Isolates sensing logic from `DashboardActivity`. Accepts `Context`. The single public method `shouldShowRestoreToast(Context)` reads the runtime sentinel, writes it back, and returns `true` only if a restore is detected. This makes the logic independently unit-testable.

**Alternatives considered**:
- Custom `BackupAgentHelper.onRestoreFinished()` — guaranteed callback but adds class + manifest entry; overkill for a simple toast.
- Check settings on every launch without a sentinel — would show the toast on every launch after user configures settings, not just after a reinstall.
- A dedicated `settings_configured` boolean key in the backed-up prefs — requires proactively writing it when the user first saves settings; more coupling than the sentinel approach.

---

## Decision 4: SharedPreferences File Inventory

**Files confirmed by code inspection:**

| File | Backed Up? | Notes |
|------|-----------|-------|
| `nutritrack_settings.xml` | YES | All 10 user settings keys |
| `nutritrack_cache.xml` | NO | Food list JSON cache — ephemeral, re-importable |
| `nutritrack_runtime.xml` | NO | New sentinel file for restore detection |

**All keys in `nutritrack_settings` to be backed up:**
- `spreadsheet_id` (String)
- `protein_goal_grams` (int)
- `fiber_goal_grams` (int)
- `body_sex` (String)
- `body_age` (int)
- `body_weight_lbs` (int)
- `body_height_feet` (int)
- `body_height_inches` (int)
- `body_activity_level` (String)
- `body_weight_goal` (String)

**Calorie goal is excluded** (by design — it is derived from backed-up body stats; no separate key exists for it in SharedPreferences).

---

## Decision 5: Toast Display Point

**Decision**: Show toast in `DashboardActivity.onCreate()` — the launcher activity

**Rationale**: `DashboardActivity` is the launcher and is guaranteed to run on every cold start. Showing the toast here ensures the user sees it immediately on first open after reinstall, matching acceptance scenario 6. Showing it in a non-launcher activity (e.g., `SettingsActivity`) risks the user never seeing it if they don't navigate there first.

**Alternatives considered**:
- Show in `SettingsActivity` — user might not open Settings immediately; toast would be delayed or missed.
- Show in a custom `Application` subclass — no UI context, `Toast` requires an Activity context for reliable display.
