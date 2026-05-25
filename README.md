# NutriTrack

Android nutrition tracking app that integrates with Google Sheets. Users search for foods, adjust servings, categorize meals, and log entries to a personal spreadsheet.

## Next Steps

### 002 - Daily & Weekly Nutrition Totals
Expand the dashboard to show daily and weekly nutrition summaries. Daily totals already exist (row 3 of the daily tab); this feature would add a weekly view that aggregates the last 7 daily tabs into a combined summary.

### 003 - Date Navigation
Add date navigation controls to the main page alongside the existing calendar button. A back arrow (previous day) and forward arrow (next day) will wrap the displayed date, allowing quick day-by-day browsing. A "Today" button next to the calendar provides a one-tap reset to the current date.

### 004 - Protein & Fiber Percentage on Daily Total
Display protein and fiber as percentages of total daily calories in the daily totals view. Helps users quickly gauge macronutrient balance at a glance.

### 005 - Sheet Cleanup
Automated housekeeping to delete daily tabs older than a configurable retention period (default 90 days). Helps keep the spreadsheet manageable as tabs accumulate over time. Includes a confirmation step before deletion.

## Development Notes

### Testing on the Emulator

#### Prerequisites

AVDs available: `NutriTrack_API34` (recommended), `Medium_Phone_API_36.1`

`adb` and `emulator` are on PATH via `.zshrc`. JAVA_HOME must be JDK 17:
```bash
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.19/libexec/openjdk.jdk/Contents/Home
```

#### Start the emulator

```bash
emulator -avd NutriTrack_API34 -no-snapshot-load &
adb wait-for-device
```

#### Install and launch the app

```bash
./gradlew installDebug
adb shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER com.nutritrack.app/.ui.DashboardActivity
```

#### Run unit tests (no device required)

```bash
./gradlew test
```

Results: `app/build/reports/tests/testDebugUnitTest/index.html`

#### Run instrumented tests (emulator required)

```bash
./gradlew connectedAndroidTest
```

Run a single test class:
```bash
./gradlew connectedAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.nutritrack.app.db.SqliteRepositoryIntegrationTest
```

Results: `app/build/reports/androidTests/connected/debug/index.html`

```bash
open app/build/reports/androidTests/connected/debug/index.html
```

#### View logs

**Live logcat during a test run** (run in a separate terminal):
```bash
adb logcat | grep -E "nutritrack|FoodEntryDao|SheetsImportService|AndroidRuntime|TestRunner"
```

**Dump current log buffer and exit:**
```bash
adb logcat -d | grep -E "nutritrack|FAILURE|Error"
```

**Filter by severity (errors only):**
```bash
adb logcat "*:E"
```

### Managing the Local Database

The SQLite database lives in the app's private data sandbox on the device:

```
/data/data/com.nutritrack.app/databases/nutritrack.db
```

**Data lifecycle:**
- Survives app updates and reinstalls — Android preserves app data by default
- Wiped when the user uninstalls the app or clears app data in Settings
- Also wiped when `connectedAndroidTest` does a full uninstall/reinstall cycle during testing

**Back up the database before running instrumented tests:**
```bash
adb pull /data/data/com.nutritrack.app/databases/nutritrack.db ~/Desktop/nutritrack-backup.db
```

**Restore it after reinstalling:**
```bash
adb push ~/Desktop/nutritrack-backup.db /data/data/com.nutritrack.app/databases/nutritrack.db
```

**Inspect the database directly** (requires Android Studio or SQLite CLI):
```bash
adb pull /data/data/com.nutritrack.app/databases/nutritrack.db /tmp/nutritrack.db
sqlite3 /tmp/nutritrack.db ".tables"
sqlite3 /tmp/nutritrack.db "SELECT * FROM food_entries ORDER BY date DESC LIMIT 10;"
```
