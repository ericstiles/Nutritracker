# Tasks: Daily Workout List

**Input**: Design documents from `/specs/052-daily-workout-list/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, quickstart.md ✅

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to
- Include exact file paths in descriptions

---

## Phase 1: Setup

*(No infrastructure setup needed — all dependencies already present on classpath.)*

---

## Phase 2: Foundational — WorkoutEntry Model & DAO Extension

**Purpose**: The `id` field on `WorkoutEntry` and the new `deleteById` DAO method are required by BOTH user stories. These must be complete before any UI work.

- [X] T001 Add `long id` field and 4-arg constructor `WorkoutEntry(long id, String date, WorkoutType workoutType, String value)` to `app/src/main/java/com/nutritrack/app/model/WorkoutEntry.java`; add `getId()` getter; keep existing 3-arg constructor unchanged (sets `id = 0`)
- [X] T002 Update `WorkoutEntryDao.getByDate()` to SELECT the `id` column and use the 4-arg `WorkoutEntry` constructor when building the result list in `app/src/main/java/com/nutritrack/app/db/WorkoutEntryDao.java`
- [X] T003 [P] Add `deleteById(long id)` method (`DELETE FROM workout_entries WHERE id = ?`) to `WorkoutEntryDao` in `app/src/main/java/com/nutritrack/app/db/WorkoutEntryDao.java`
- [X] T004 [P] Write unit tests for the updated `WorkoutEntryDao` in `app/src/test/java/com/nutritrack/app/db/WorkoutEntryDaoTest.java`: `getByDate_returnsEntriesWithCorrectIds`, `deleteById_removesCorrectEntry`, `getByDate_emptyDate_returnsEmptyList` — use in-memory SQLite with `MigrationRunner`

---

## Phase 3: User Story 1 — View Logged Workouts on the Logging Screen (P1)

**Story goal**: When `AddWorkoutActivity` opens, the user sees all workouts already logged for the selected date above the add-workout form.

**Independent test criteria**: Open `AddWorkoutActivity` for a date with two pre-inserted workouts; confirm both appear above the form. Open for a date with no entries; confirm the "No workouts logged yet" placeholder appears.

- [X] T005 [US1] Add string resources to `app/src/main/res/values/strings.xml`: `workout_history_header` ("Already logged:"), `workout_no_entries` ("No workouts logged yet"), `workout_delete_confirm_title` ("Delete workout?"), `workout_delete_confirm_message` ("Remove this entry?"), `workout_deleted_toast` ("Workout removed")
- [X] T006 [US1] Rewrite `app/src/main/res/layout/activity_add_workout.xml`: change root to `androidx.core.widget.NestedScrollView`; single child is a vertical `LinearLayout`; at the top add a `TextView` for `workout_history_header` and a `LinearLayout` with `android:id="@+id/layoutWorkoutHistory"` (vertical, `wrap_content`); then a `TextView` with `android:id="@+id/textWorkoutNoEntries"` (initially `gone`); preserve all existing form elements (date row, spinner, value input, save button) below
- [X] T007 [US1] Add `loadWorkoutHistory()` method to `AddWorkoutActivity` in `app/src/main/java/com/nutritrack/app/ui/AddWorkoutActivity.java`: runs on background thread, calls `WorkoutEntryDao.getByDate(date)`, then `runOnUiThread(() -> buildHistoryRows(entries))`; call `loadWorkoutHistory()` from `onCreate()` after existing setup
- [X] T008 [US1] Add `buildHistoryRows(List<WorkoutEntry> entries)` method to `AddWorkoutActivity`: clears `layoutWorkoutHistory`; if `entries` is empty shows `textWorkoutNoEntries` visible; otherwise hides `textWorkoutNoEntries` and for each entry adds a horizontal `LinearLayout` row containing a `TextView` ("TypeLabel: value") and an `ImageButton` delete icon (`android.R.drawable.ic_menu_delete` or `@android:drawable/ic_menu_delete`) in `app/src/main/java/com/nutritrack/app/ui/AddWorkoutActivity.java`

---

## Phase 4: User Story 2 — Delete a Workout Entry From the Logging Screen (P2)

**Story goal**: The user taps a delete icon on any row in the history list; a confirmation dialog appears; on confirmation the entry is deleted and the list refreshes.

**Independent test criteria**: With two entries showing, tap delete on one, confirm; verify one entry remains and the other is gone. Tap delete, cancel; verify no change.

**Prerequisite**: Phase 3 complete (history rows with delete `ImageButton` must exist).

- [X] T009 [US2] Add `showDeleteConfirmation(WorkoutEntry entry)` method to `AddWorkoutActivity`: builds an `AlertDialog` with title `workout_delete_confirm_title`, message `workout_delete_confirm_message`; positive button ("Delete") runs a background thread calling `WorkoutEntryDao.deleteById(entry.getId())` then `runOnUiThread(this::loadWorkoutHistory)`; negative button ("Cancel") dismisses with no action in `app/src/main/java/com/nutritrack/app/ui/AddWorkoutActivity.java`
- [X] T010 [US2] Wire each delete `ImageButton` in `buildHistoryRows()` to call `showDeleteConfirmation(entry)` in `app/src/main/java/com/nutritrack/app/ui/AddWorkoutActivity.java`

---

## Phase 5: Amendments — Stay on Screen After Save + Edit Value

- [X] T013 [US1] Change `onSaveClicked()` in `AddWorkoutActivity`: after a successful save, instead of calling `finish()`, call `loadWorkoutHistory()` and reset the form (clear `editWorkoutValue`, reset spinner to position 0, re-enable `btnSave`) in `app/src/main/java/com/nutritrack/app/ui/AddWorkoutActivity.java`
- [X] T014 [US2] Add `updateValue(long id, String newValue)` method to `WorkoutEntryDao` (`UPDATE workout_entries SET value = ? WHERE id = ?`) in `app/src/main/java/com/nutritrack/app/db/WorkoutEntryDao.java`
- [X] T015 [US2] Add `showEditDialog(WorkoutEntry entry)` method to `AddWorkoutActivity`: `AlertDialog` with an `EditText` pre-filled with `entry.getValue()`; positive button ("Save") runs background thread calling `dao.updateValue(entry.getId(), newValue)` then `runOnUiThread(this::loadWorkoutHistory)`; add an edit `ImageButton` per history row in `buildHistoryRows()` wired to this method in `app/src/main/java/com/nutritrack/app/ui/AddWorkoutActivity.java`
- [X] T016 Add string resources `workout_edit_title` ("Edit value") and `workout_updated_toast` ("Workout updated") to `app/src/main/res/values/strings.xml`

---

## Phase 6: Polish & Cross-Cutting Concerns

- [X] T011 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew test` and fix any failures
- [X] T012 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew lint` and fix any new warnings
- [X] T017 Re-run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew test` and `./gradlew lint` after amendment tasks complete

---

## Dependencies

```
T001 → T002 → T007 → T008 → T010
T001 → T003 → T009
T004 (can run in parallel with T002/T003 after T001)
T005 → T006 → T007
T011 → T012 (after all implementation tasks)
```

## Parallel Execution

- T003 and T004 can run in parallel after T001 (different concerns in same file)
- T005 can run in parallel with T001 (different files)
- T009 and T010 can run together (both in `AddWorkoutActivity.java`, related methods)

## Implementation Strategy

**MVP (P1 only)**: T001 → T002 → T005 → T006 → T007 → T008 → T011 → T012

**Full (P1 + P2)**: all tasks in order above.

Suggested order: T001 → T002 + T003 + T004 (parallel) → T005 → T006 → T007 → T008 → T009 → T010 → T011 → T012
