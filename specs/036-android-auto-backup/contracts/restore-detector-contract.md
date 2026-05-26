# Contract: RestoreDetector

**Branch**: `036-android-auto-backup` | **Date**: 2026-05-25

---

## Purpose

`RestoreDetector` is the single class responsible for (a) detecting that the app data was restored from an Android Auto Backup, and (b) displaying the one-time informational notice to the user.

---

## Interface

```java
package com.nutritrack.app.util;

/**
 * Detects Android Auto Backup restores and displays a one-time notice.
 *
 * Call checkAndNotify() from DashboardActivity.onResume() on every launch.
 * The class is stateless from the caller's perspective — all state is persisted
 * in SharedPreferences.
 */
public class RestoreDetector {

    /**
     * Checks whether app data was restored from a backup on this launch.
     *
     * Algorithm:
     *   1. Read install_uuid from nutritrack_settings (backed-up prefs).
     *   2. Read install_uuid from nutritrack_credentials (excluded prefs).
     *   3a. If both are absent → fresh install: write matching UUIDs to both files. No notice.
     *   3b. If both present and equal → normal launch. No notice.
     *   3c. If backed-up UUID present but credentials UUID absent or differs → restore detected:
     *       show Toast notice, write backed-up UUID to credentials prefs, no further action.
     *
     * This method must be called on the main thread (Toast requires it).
     *
     * @param context  Application or Activity context.
     */
    public static void checkAndNotify(Context context) { ... }
}
```

---

## Behavioral Contract

### Preconditions
- Called from the main (UI) thread.
- `context` is non-null.

### Postconditions

| Scenario | Notice shown | UUID state after call |
|----------|-------------|----------------------|
| Fresh install (no UUIDs anywhere) | No | Matching UUIDs written to both prefs files |
| Normal launch (UUIDs match) | No | Unchanged |
| Restore detected (UUID mismatch or credentials UUID absent) | Yes — Toast, long duration | Credentials UUID updated to match backed-up UUID |
| Called again on subsequent launch after restore | No | Unchanged (UUIDs match) |

### Idempotence
Calling `checkAndNotify` multiple times during the same process lifecycle is safe — the UUID sync on the first call ensures subsequent calls take the "UUIDs match → no action" path.

---

## Contract: Credential Storage

The access pattern for `spreadsheet_id` changes from `nutritrack_settings` to `nutritrack_credentials`. This is enforced entirely within `SettingsActivity`; all callers use the existing static methods `getSpreadsheetId(Context)` and `saveSpreadsheetId(Context, String)` with no signature changes.

### Before (current)
```java
// SettingsActivity
private static final String PREFS_NAME = "nutritrack_settings";

public static String getSpreadsheetId(Context context) {
    return context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                  .getString(KEY_SPREADSHEET_ID, null);
}
```

### After
```java
// SettingsActivity
private static final String PREFS_NAME = "nutritrack_settings";           // unchanged
private static final String CREDENTIALS_PREFS_NAME = "nutritrack_credentials";  // new

public static String getSpreadsheetId(Context context) {
    return context.getSharedPreferences(CREDENTIALS_PREFS_NAME, MODE_PRIVATE)
                  .getString(KEY_SPREADSHEET_ID, null);
}
```

All other `PREFS_NAME` usages (protein goal, fiber goal) remain on `nutritrack_settings`.

---

## Test Requirements

Unit tests for `RestoreDetector.checkAndNotify` MUST cover:

| Test | Input state | Expected outcome |
|------|-------------|-----------------|
| `freshInstall_writesMatchingUuids` | Both UUID keys absent | Both prefs contain the same non-null UUID; no Toast |
| `normalLaunch_noNotice` | UUIDs match in both prefs | No Toast; prefs unchanged |
| `restoreDetected_showsNotice` | Backed-up UUID present; credentials UUID absent | Toast shown; credentials UUID set to backed-up UUID |
| `restoreDetected_uuidMismatch_showsNotice` | UUIDs differ between backed-up and credentials prefs | Toast shown; credentials UUID updated to match |
| `afterRestore_subsequentLaunch_noNotice` | UUIDs now match (post-restore state) | No Toast |

Tests use `Robolectric` (already available via JUnit test sourceSet with Android stubs) or plain `SharedPreferences` backed by in-memory maps via Mockito. Toast display is verified by asserting the UUID sync (side effect), since `Toast` itself cannot be asserted in unit tests without Robolectric.
