# Quickstart: Android Auto Backup

**Branch**: `036-android-auto-backup` | **Date**: 2026-05-25

---

## How to Verify Backup Works (Manual Test)

### Prerequisites
- Physical Android device or emulator with a Google account signed in.
- Device has Google Drive available with storage remaining.
- App installed and data logged (food entries, workout entries, food list).

### Step 1: Trigger a backup manually

Android Auto Backup runs automatically but can be forced for testing:

```bash
# On a connected device/emulator with adb:
adb shell bmgr backupnow com.nutritrack.app
```

Expect output like:
```
Running incremental backup for 1 package...
Package com.nutritrack.app with result: Success
Backup finished with result: Success
```

### Step 2: Verify backup data in logcat

```bash
adb logcat | grep -E "BackupManagerService|FullBackup|nutritrack"
```

### Step 3: Uninstall and reinstall

```bash
adb uninstall com.nutritrack.app
./gradlew installDebug
adb shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER com.nutritrack.app/.ui.DashboardActivity
```

### Step 4: Verify restore

On first launch after reinstall:
1. A Toast message appears: *"Your data was restored from a recent backup — entries from the last 24 hours may not appear"*
2. Dashboard shows previously logged food entries.
3. Settings → Spreadsheet ID field is **blank** (must be re-entered).
4. Protein goal and fiber goal in Settings are restored to their previous values.
5. Launch the app a second time — Toast does **not** appear again.

---

## How to Verify Credentials Are Excluded

```bash
# Pull the backed-up SharedPreferences files and inspect
adb pull /data/data/com.nutritrack.app/shared_prefs/ /tmp/nutritrack-prefs/
ls /tmp/nutritrack-prefs/
# Should show: nutritrack_settings.xml  nutritrack_credentials.xml

cat /tmp/nutritrack-prefs/nutritrack_settings.xml
# Should NOT contain spreadsheet_id

cat /tmp/nutritrack-prefs/nutritrack_credentials.xml
# SHOULD contain spreadsheet_id (but this file is excluded from backup)
```

---

## Restore Detection: How It Works

`RestoreDetector.checkAndNotify(context)` runs from `DashboardActivity.onResume()` every launch.

```
Fresh install:
  nutritrack_settings.install_uuid  → absent → generate UUID → write to both files
  nutritrack_credentials.install_uuid → absent

Normal launch:
  nutritrack_settings.install_uuid  = "abc-123"
  nutritrack_credentials.install_uuid = "abc-123"
  → match → no notice

After restore:
  nutritrack_settings.install_uuid  = "abc-123"  ← came from backup
  nutritrack_credentials.install_uuid → absent     ← fresh install, not restored
  → mismatch → show Toast → write "abc-123" to credentials prefs

Subsequent launch:
  nutritrack_settings.install_uuid  = "abc-123"
  nutritrack_credentials.install_uuid = "abc-123"
  → match → no notice
```

---

## Backup Rules Files

Two XML files are required to cover all supported API levels:

### `res/xml/backup_rules.xml` (API 24–30)
```xml
<?xml version="1.0" encoding="utf-8"?>
<full-backup-content>
    <exclude domain="sharedpref" path="nutritrack_credentials.xml" />
</full-backup-content>
```

### `res/xml/data_extraction_rules.xml` (API 31+)
```xml
<?xml version="1.0" encoding="utf-8"?>
<data-extraction-rules>
    <cloud-backup>
        <exclude domain="sharedpref" path="nutritrack_credentials.xml" />
    </cloud-backup>
    <device-transfer>
        <exclude domain="sharedpref" path="nutritrack_credentials.xml" />
    </device-transfer>
</data-extraction-rules>
```

Both files are referenced in `AndroidManifest.xml`:
```xml
<application
    android:allowBackup="true"
    android:fullBackupContent="@xml/backup_rules"
    android:dataExtractionRules="@xml/data_extraction_rules"
    ...>
```

---

## Existing Install Migration

Users upgrading from a version without this feature will have their `spreadsheet_id` in `nutritrack_settings`. After upgrading:
- `getSpreadsheetId()` now reads from `nutritrack_credentials` → returns `null`.
- The user will see the spreadsheet ID field as blank in Settings.
- This is expected and acceptable — the same experience as after a reinstall.
- The user re-enters their spreadsheet ID once; it is saved to `nutritrack_credentials`.
