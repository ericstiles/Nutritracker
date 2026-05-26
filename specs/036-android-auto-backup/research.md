# Research: Android Auto Backup

**Branch**: `036-android-auto-backup` | **Date**: 2026-05-25

---

## Decision 1: Backup Rules XML Format

**Decision**: Provide both `android:fullBackupContent` (pre-API 31) and `android:dataExtractionRules` (API 31+) attributes in the manifest, each pointing to a separate XML rules file.

**Rationale**: `minSdk` is 24 (Android 7.0). Devices running API 24–30 use the `fullBackupContent` XML format; API 31+ uses `dataExtractionRules`. Omitting either means backup exclusions are silently ignored on the corresponding range of devices. Both files are small and the duplication cost is negligible.

**Alternatives considered**:
- Single `dataExtractionRules` only — ignored on pre-API 31 devices; `spreadsheet_id` would be backed up on older Android.
- Custom `BackupAgent` subclass — can exclude individual SharedPreferences keys without file isolation, but requires significant boilerplate, lifecycle wiring, and ongoing maintenance. Disproportionate for a two-file exclusion.

**Backup rules files**:
- `res/xml/backup_rules.xml` — used by API 24–30 via `android:fullBackupContent`
- `res/xml/data_extraction_rules.xml` — used by API 31+ via `android:dataExtractionRules`

Both files exclude the `nutritrack_credentials` SharedPreferences file by name and include everything else (including `nutritrack.db`).

---

## Decision 2: Credential Isolation (SharedPreferences File Split)

**Decision**: Move `spreadsheet_id` from `nutritrack_settings` to a new `nutritrack_credentials` SharedPreferences file. All other settings (protein goal, fiber goal, retention period, display preferences) remain in `nutritrack_settings` and are backed up.

**Rationale**: Android's pre-API 31 backup rules format supports only file-level and domain-level exclusions — not individual key exclusions within a SharedPreferences file. Splitting credentials into their own file is the idiomatic solution: exclude the credentials file, back up the settings file. This satisfies FR-003 (exclude spreadsheet_id) and the spec assumption ("all other settings can be restored") on all supported API levels without a custom BackupAgent.

**Alternatives considered**:
- Exclude the entire `nutritrack_settings` file — simpler implementation, but forces users to re-enter protein goal, fiber goal, and other preferences after reinstall; contradicts spec assumption.
- Keep everything in `nutritrack_settings` and use `dataExtractionRules` key-level exclusion only — breaks on API 24–30 (key-level exclusion not supported in `fullBackupContent` format).

**Impact on `SettingsActivity`**:
- Add `CREDENTIALS_PREFS_NAME = "nutritrack_credentials"` constant.
- `saveSpreadsheetId` / `getSpreadsheetId` open `nutritrack_credentials` instead of `nutritrack_settings`.
- `saveProteinGoal`, `getProteinGoal`, `saveFiberGoal`, `getFiberGoal` remain on `nutritrack_settings` — no change.
- All callers of `getSpreadsheetId(context)` require no change (static method signature unchanged).

---

## Decision 3: Restore Detection Pattern

**Decision**: Compare a UUID stored in the backed-up `nutritrack_settings` file against the same UUID stored in the excluded `nutritrack_credentials` file. A mismatch (or absent credentials-side UUID) indicates that backed-up data was restored from a prior install.

**Rationale**: Android has no public API that tells an app "you were just restored from backup." The UUID comparison technique exploits the asymmetry between backed-up and excluded storage: after a restore, the backed-up UUID reflects the previous install while the excluded UUID is absent (new install) or differs. This is reliable, requires no permissions, and adds negligible overhead on every launch.

**Mechanism**:
1. On every fresh install, generate a UUID and write it to both `nutritrack_settings` (key `install_uuid`, backed up) and `nutritrack_credentials` (key `install_uuid`, excluded).
2. On every app launch, compare the two values.
3. If they differ (or credentials-side is absent), a restore occurred: show the one-time notice, then write the backed-up UUID into `nutritrack_credentials` so future launches do not trigger again.

**Alternatives considered**:
- Checking database row count on first launch — unreliable; a fresh install with no data and a restore of an empty database are indistinguishable.
- Android Backup `onRestoreFinished` callback in a custom `BackupAgent` — would require the custom BackupAgent we already rejected in Decision 1.
- A flag file in the non-backed-up cache directory — more fragile (cache can be cleared independently); SharedPreferences is the standard mechanism.

---

## Decision 4: One-Time Restore Notice Delivery

**Decision**: Show the notice as a `Toast` (long duration) from `DashboardActivity.onResume()` on the first launch after restore detection. Mark the notice as shown by syncing the `install_uuid` in `nutritrack_credentials`.

**Rationale**: `DashboardActivity` is the launcher activity and always the first screen the user sees. `onResume()` ensures the notice fires even on task resumption after a restore. A `Toast` is non-blocking, requires no new UI layout, and is consistent with the spec requirement for transparency (FR-005). Syncing the UUID immediately after the Toast prevents double-display even if the activity is recreated.

**Alternatives considered**:
- `AlertDialog` — modal, requires user to dismiss; higher friction than warranted for an informational message.
- `Snackbar` — better than AlertDialog, but requires a `CoordinatorLayout` ancestor that may not be present in all screens.
- Dedicated "Restore Complete" screen — excessive for a simple notice.

---

## Summary of New Files

| File | Purpose |
|------|---------|
| `app/src/main/res/xml/backup_rules.xml` | Pre-API 31 exclusion rules (fullBackupContent) |
| `app/src/main/res/xml/data_extraction_rules.xml` | API 31+ exclusion rules (dataExtractionRules) |
| `app/src/main/java/com/nutritrack/app/util/RestoreDetector.java` | Restore detection and notice logic |
| `app/src/test/java/com/nutritrack/app/util/RestoreDetectorTest.java` | Unit tests for RestoreDetector |

## Summary of Modified Files

| File | Change |
|------|--------|
| `app/src/main/AndroidManifest.xml` | Add `fullBackupContent` and `dataExtractionRules` attributes to `<application>` |
| `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java` | Add `CREDENTIALS_PREFS_NAME`; route `spreadsheet_id` reads/writes to `nutritrack_credentials` |
| `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` | Call `RestoreDetector.checkAndNotify()` in `onResume()` |
