# Quickstart: Testing Push/Pull Workout Sync

## Prerequisites

- Physical Android device signed into a Google account, OR emulator with a mocked Sheets service
- `adb` installed and device connected
- A configured spreadsheet ID in the app's Settings
- App installed in debug mode

---

## Integration Scenario 1: Push Local Workouts to Sheets (US1)

**Goal**: Verify all local workout entries appear in the Workouts tab after pushing.

### Setup
```bash
# Confirm workout_entries table has data
adb shell run-as com.nutritrack.app sqlite3 /data/data/com.nutritrack.app/databases/nutritrack.db \
  "SELECT count(*) FROM workout_entries;"
```

### Steps
1. Log 3–5 workouts in the app (using Add Workout screen)
2. Open Dashboard — tap **"Push Workouts"** button
3. Wait for "Pushed to Sheets" toast
4. Open Google Sheets — navigate to Workouts tab
5. Verify each workout appears as a row (date, type, value, time)

**Expected**: All local workout entries appear as rows in Workouts tab.

### Idempotency Test
6. Tap **"Push Workouts"** again (without adding new workouts)
7. Verify the Workouts tab has the same number of rows — no duplicates

---

## Integration Scenario 2: Pull Workouts from Sheets (US2)

**Goal**: Verify workouts added directly in Sheets are imported into the app.

### Setup
Add a row directly in the Workouts tab of your spreadsheet:
- A: `6/9` (today's date in M/D format)
- B: `Burpees`
- C: `100`
- D: (leave empty)

### Steps
1. Open Dashboard — tap **"Pull Workouts"** button
2. Wait for "Pulled from Sheets" toast
3. Navigate to Add Workout → verify the manually-added entry appears in the workout history for that date

**Expected**: The hand-added Sheets row appears as a local entry.

### Idempotency Test
4. Tap **"Pull Workouts"** again
5. Verify no duplicate entry was created

---

## Integration Scenario 3: Empty Workouts Tab (Edge Case)

**Goal**: Verify pull on an empty/missing Workouts tab shows a graceful message.

### Steps
1. Delete or clear the Workouts tab in Google Sheets (or test on a spreadsheet with no Workouts tab)
2. Tap **"Pull Workouts"**

**Expected**: Toast shows "No workout data in Sheets" — no crash, no error dialog.

---

## Integration Scenario 4: Push Auto-Creates Workouts Tab (Edge Case)

**Goal**: Verify Workouts tab is created automatically if absent.

### Steps
1. Delete the Workouts tab from your spreadsheet
2. Tap **"Push Workouts"**

**Expected**: 
- Workouts tab is created in the spreadsheet
- All local entries appear in it
- "Pushed to Sheets" toast shown

---

## Unit Tests (automated)

Run without a device:
```bash
JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew test
```

### WorkoutEntryDaoTest — new tests
- `getAll_returnsAllEntries_orderedByDateThenId`
- `getAll_returnsEmpty_whenNoEntries`

### SheetsWorkoutRepositoryTest — new tests
- `pushAllWorkouts_appendsOnlyNewEntries` — local has 5 entries, Sheets already has 2; verifies 3 appended
- `pushAllWorkouts_noop_whenAllEntriesAlreadyInSheets` — all 5 local entries match Sheets; verifies no API write
- `pushAllWorkouts_createsWorkoutsTab_whenAbsent` — verifies AddSheetRequest is sent when Workouts tab missing
- `pullWorkoutsFromSheets_importsAllRows` — Sheets has 3 rows; all returned as WorkoutEntry
- `pullWorkoutsFromSheets_returnsEmpty_whenTabMissing` — no Workouts tab → returns empty list
- `pullWorkoutsFromSheets_handlesThreeColumnRows` — rows without column D → time = null

### WorkoutSyncIntegrationTest (in DashboardActivity tests)
- `pushButton_disabled_duringSyncOperation` — button is not clickable while push is running
- `pullButton_disabled_duringSyncOperation` — button is not clickable while pull is running

---

## Inspecting Local Data

```bash
# View all local workout entries
adb shell run-as com.nutritrack.app sqlite3 /data/data/com.nutritrack.app/databases/nutritrack.db \
  "SELECT id, date, workout_type, value, time FROM workout_entries ORDER BY date, id;"
```
