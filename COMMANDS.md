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
/Users/wilder/Library/Android/sdk/platform-tools/adb logcat -d -s "MainActivity" "AndroidRuntime" --format=threadtime
```

### Live Log Stream

Stream logs in real-time while interacting with the app (Ctrl+C to stop):

```bash
/Users/wilder/Library/Android/sdk/platform-tools/adb logcat -s "MainActivity" "AndroidRuntime" --format=threadtime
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
# App tags only
/Users/wilder/Library/Android/sdk/platform-tools/adb logcat -d -s "MainActivity" "AndroidRuntime" --format=threadtime

# Include additional tags (e.g., Sheets repository)
/Users/wilder/Library/Android/sdk/platform-tools/adb logcat -d -s "MainActivity" "SheetsFoodRepository" "SheetsEntryRepository" "AndroidRuntime" --format=threadtime
```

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

## App Management

Force-stop the app:

```bash
/Users/wilder/Library/Android/sdk/platform-tools/adb shell am force-stop com.nutritrack.app
```

Relaunch the app:

```bash
/Users/wilder/Library/Android/sdk/platform-tools/adb shell am start -n com.nutritrack.app/.ui.MainActivity
```

Force-stop and relaunch in one command:

```bash
/Users/wilder/Library/Android/sdk/platform-tools/adb shell am force-stop com.nutritrack.app && /Users/wilder/Library/Android/sdk/platform-tools/adb shell am start -n com.nutritrack.app/.ui.MainActivity
```
