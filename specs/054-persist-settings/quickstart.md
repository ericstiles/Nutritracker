# Quickstart: Testing Persist Settings

This feature cannot be fully verified with unit tests alone — the Auto Backup restore cycle requires an actual device with a Google account. This document describes the manual test procedure.

## Prerequisites

- Physical Android device signed into a Google account (emulators may not reliably trigger Auto Backup)
- `adb` installed and device connected via USB
- App installed in debug mode

## Integration Scenario 1: Settings Survive Reinstall (acceptance scenarios 1–4)

**Goal**: Verify all settings are restored after uninstall/reinstall.

### Setup — Record current settings
```bash
adb shell run-as com.nutritrack.app cat /data/data/com.nutritrack.app/shared_prefs/nutritrack_settings.xml
```

### Step 1 — Configure all settings in the app
Open Settings and set:
- Age: 35
- Sex: Female
- Body weight: 150 lbs
- Height: 5'6" (5 feet, 6 inches)
- Activity level: Sedentary
- Weight loss goal: Lose 1 lb/wk
- Protein goal: 120g
- Fiber goal: 35g
- Spreadsheet ID: (any non-empty string, e.g., `abc123`)

### Step 2 — Force a backup
```bash
# Trigger Auto Backup manually
adb shell bmgr backupnow com.nutritrack.app
```

Wait for the output to show `Backup finished with result: Success`.

### Step 3 — Uninstall and reinstall
```bash
adb uninstall com.nutritrack.app
./gradlew installDebug  # or use Android Studio
adb shell am start -n com.nutritrack.app/.ui.DashboardActivity
```

### Step 4 — Verify restored settings
Open Settings in the app and verify each field matches the values set in Step 1.

**Expected**: All fields show the user-entered values (not defaults).

Also verify the "Settings restored" toast appeared on first launch.

---

## Integration Scenario 2: Fresh Install (acceptance scenario 5)

**Goal**: Verify fresh install shows defaults, no crash.

### Steps
1. Uninstall the app from a device that has NEVER had the app installed (or clear backup):
   ```bash
   adb shell bmgr wipe @pm@ com.nutritrack.app
   adb uninstall com.nutritrack.app
   ```
2. Reinstall and open:
   ```bash
   ./gradlew installDebug
   adb shell am start -n com.nutritrack.app/.ui.DashboardActivity
   ```

**Expected**: 
- App opens without crash
- Settings show default values
- NO "Settings restored" toast appears

---

## Integration Scenario 3: Toast Appears Once Only

**Goal**: Verify the toast shows exactly once per reinstall.

### Steps
1. Complete Scenario 1 (verify toast appears on first launch after restore)
2. Navigate away from DashboardActivity and return (press Home, reopen app)

**Expected**: Toast does NOT appear on second or subsequent launches.

---

## Unit Tests (automated)

Run without a device:
```bash
JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew test
```

Tests in `RestoreDetectorTest`:
- `freshInstall_noSettingsSet_doesNotShowToast` — all defaults, restore_ack absent → false
- `firstLaunchAfterRestore_settingsPresent_showsToast` — non-default settings, restore_ack absent → true
- `subsequentLaunch_restoreAckSet_doesNotShowToast` — restore_ack = true → false regardless of settings
- `restoreAck_setToTrue_afterFirstCheck` — verify sentinel is written after first detection run

---

## Inspecting SharedPreferences on Device

```bash
# View backed-up settings file
adb shell run-as com.nutritrack.app cat /data/data/com.nutritrack.app/shared_prefs/nutritrack_settings.xml

# View runtime sentinel
adb shell run-as com.nutritrack.app cat /data/data/com.nutritrack.app/shared_prefs/nutritrack_runtime.xml
```

After a restore, `nutritrack_runtime.xml` will not exist (it was not backed up), while `nutritrack_settings.xml` will contain the user's values.
