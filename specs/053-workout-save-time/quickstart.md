# Quickstart / Integration Scenarios: Workout Save Time

## Scenario 1: New save records time and shows it in the list

**Setup**: Open the Add Workout screen for today.

**Steps**:
1. Select a workout type (e.g., Burpees) and enter a value (e.g., "20").
2. Tap Save.

**Expected**:
- The form clears and the history list refreshes.
- The new entry appears as: `Burpees: 20  [current time in 12-hour format]`
- The displayed time matches the device clock within one minute.

---

## Scenario 2: Two entries of the same type show different times

**Setup**: Add Workout screen for today, two workouts of the same type logged minutes apart.

**Steps**:
1. Log "Burpees: 10" (note the time, e.g., 9:14 AM).
2. Wait at least one minute.
3. Log "Burpees: 15".

**Expected**:
- Both entries appear in the history list.
- Entry 1 shows "9:14 AM" (or the time it was saved).
- Entry 2 shows the later time (e.g., "9:16 AM").
- The entries are distinguishable.

---

## Scenario 3: Existing entries (pre-V5) display without time

**Setup**: Install the app fresh on a device that has existing workout data (no `time` column in DB).
*(In tests: insert a row directly without the `time` column, then run the V5 migration.)*

**Steps**:
1. Apply the V5 migration to a DB that has existing `workout_entries` rows.
2. Open the Add Workout screen for the date with existing entries.

**Expected**:
- Existing entries display with type and value only — no time shown.
- No crash, no missing entries, no "null" text visible.

---

## Unit Test Integration Scenarios (WorkoutEntryDaoTest)

### `insert_setsTimeCorrectly`

1. Create an in-memory DB, run `MigrationRunner`.
2. Call `dao.insert(new WorkoutEntry("2026-06-07", BURPEES, "20", "09:14"))`.
   *(Note: insert currently uses the 3-arg constructor; to pass time through, the Activity passes it. Test the round-trip via getByDate.)*
3. Call `dao.getByDate("2026-06-07")`.
4. Assert the returned entry has `getTime()` == `"09:14"`.

### `getByDate_nullTimeForOldRows`

1. Create in-memory DB, run MigrationRunner through V5.
2. Insert a row directly via raw SQL without the `time` column: `INSERT INTO workout_entries (date, workout_type, value) VALUES (...)`.
3. Call `dao.getByDate(...)`.
4. Assert the returned entry has `getTime()` == `null`.

### `getByDate_displaysTimeCorrectly` (display helper test)

1. Given a `WorkoutEntry` with `time = "14:03"`, call the display helper.
2. Assert it returns `"2:03 PM"`.

1. Given a `WorkoutEntry` with `time = null`, call the display helper.
2. Assert it returns `""` (empty) or `null`.
