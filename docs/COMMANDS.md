# NutriTrack Development Commands

## Build and Install

Build the debug APK and install on a connected emulator or device:

```bash
JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home ./gradlew installDebug
```

## Run Unit Tests

```bash
JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home ./gradlew test
```

## View Logs

### Recommended Workflow

Clear old logs, reproduce the issue on the emulator, then dump the filtered results:

```bash
# Step 1: Clear the log buffer
/Users/wilder/Library/Android/sdk/platform-tools/adb logcat -c

# Step 2: Reproduce the issue on the emulator

# Step 3: Dump filtered logs with timestamps
/Users/wilder/Library/Android/sdk/platform-tools/adb logcat -d -s "MainActivity" "SheetsFoodRepo" "SheetsEntryRepo" "FoodDetailActivity" "AndroidRuntime" --format=threadtime
```

### Live Log Stream

Stream logs in real-time while interacting with the app (Ctrl+C to stop):

```bash
/Users/wilder/Library/Android/sdk/platform-tools/adb logcat -s "MainActivity" "SheetsFoodRepo" "SheetsEntryRepo" "FoodDetailActivity" "AndroidRuntime" --format=threadtime
```

### Log Formats

`--format=threadtime` includes date, time, PID, TID, priority, and tag:

```
03-13 14:22:05.123  15871  15871 E MainActivity: Sign-in failed
```

`--format=brief` is compact but has no timestamps:

```
E/MainActivity(15871): Sign-in failed
```

### Dump Mode vs Live Mode

- **`-d` flag (dump)**: Prints buffered logs and exits immediately. Good for reviewing what already happened.
- **No `-d` flag (live)**: Streams logs continuously as they occur. Good for watching behavior in real-time.

### Filtering by Tag

The `-s` flag silences all tags except those listed. Add more tags as needed:

```bash
# MainActivity only
/Users/wilder/Library/Android/sdk/platform-tools/adb logcat -d -s "MainActivity" "AndroidRuntime" --format=threadtime

# All app tags
/Users/wilder/Library/Android/sdk/platform-tools/adb logcat -d -s "MainActivity" "SheetsFoodRepo" "SheetsEntryRepo" "FoodDetailActivity" "AndroidRuntime" --format=threadtime
```

### App Log Tags Reference

The app uses these log tags across its source files:

| Tag | Source File | What It Logs |
|-----|------------|--------------|
| `MainActivity` | `ui/MainActivity.java` | Sign-in flow (button tap, success/failure with email and error code), sign-out, food list loading (start, success with count, failure), token re-auth |
| `SheetsFoodRepo` | `repository/SheetsFoodRepository.java` | Cache load count, Sheets API `values.get` calls (spreadsheet ID, range), API response (row count, first row columns and values), parse results, validation errors |
| `SheetsEntryRepo` | `repository/SheetsEntryRepository.java` | Tab existence check, tab list count, `base` tab duplication (sheet IDs), tab repositioning, entry insertion (food name, servings, meal category, target range, write data) |
| `FoodDetailActivity` | `ui/FoodDetailActivity.java` | Food JSON received, food display, insert button tap (meal, food, servings), background thread start, insert success/failure |
| `AndroidRuntime` | Android system | Uncaught exceptions and crashes |

### Log Levels

- **`D` (Debug)**: Normal flow — sign-in success, API calls, data counts
- **`W` (Warning)**: Recoverable issues — token expiry triggering re-auth
- **`E` (Error)**: Failures — sign-in errors (with status code), API failures, missing config

### View All Recent Logs (Unfiltered)

Dump all logs, showing the last 50 lines:

```bash
/Users/wilder/Library/Android/sdk/platform-tools/adb logcat -d | tail -50
```

### Clear Log Buffer

Remove all buffered logs (useful before reproducing an issue):

```bash
/Users/wilder/Library/Android/sdk/platform-tools/adb logcat -c
```

## Keystore

View debug keystore SHA-1 fingerprint:

```bash
keytool -keystore ~/.android/debug.keystore -list -v -storepass android
```

## Emulator

List available emulators:

```bash
/Users/wilder/Library/Android/sdk/emulator/emulator -list-avds
```

Launch an emulator:

```bash
/Users/wilder/Library/Android/sdk/emulator/emulator -avd <AVD_NAME>
```

Check connected devices:

```bash
/Users/wilder/Library/Android/sdk/platform-tools/adb devices
```

## Deploy to Specific Device

When multiple devices are connected (phone + emulator), target a specific one:

```bash
./gradlew installDebug && ~/Library/Android/sdk/platform-tools/adb -s <DEVICE_SERIAL> shell am start -n com.nutritrack.app/.ui.DashboardActivity
```

Get the device serial from `adb devices`. Example for Galaxy S21:

```bash
./gradlew installDebug && ~/Library/Android/sdk/platform-tools/adb -s R5CR10DB43E shell am start -n com.nutritrack.app/.ui.DashboardActivity
```

## View Logs from Specific Device

When multiple devices are connected, target a specific one with `-s`:

```bash
~/Library/Android/sdk/platform-tools/adb -s R5CR10DB43E logcat -d -s "DashboardActivity" "FoodDetailActivity" "MainActivity" "SheetsEntryRepo" --format=brief | tail -80
```

## App Management

Force-stop the app:

```bash
/Users/wilder/Library/Android/sdk/platform-tools/adb shell am force-stop com.nutritrack.app
```

Relaunch the app:

```bash
/Users/wilder/Library/Android/sdk/platform-tools/adb shell am start -n com.nutritrack.app/.ui.DashboardActivity
```

Force-stop and relaunch in one command:

```bash
/Users/wilder/Library/Android/sdk/platform-tools/adb shell am force-stop com.nutritrack.app && /Users/wilder/Library/Android/sdk/platform-tools/adb shell am start -n com.nutritrack.app/.ui.DashboardActivity
```
