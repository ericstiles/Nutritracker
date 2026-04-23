# Tasks: Capture Workouts

**Input**: Design documents from `/specs/031-capture-workouts/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓, quickstart.md ✓

> **Scope**: New workout entry screen accessible from the meal detail screen. Appends rows to the pre-existing "Workouts" Google Sheet tab. Two user stories: P1 (log today), P2 (log a past date — covered by date propagation from dashboard).

---

## Phase 1: Setup

*n/a — existing Android project, no new project initialization needed. Skip to Phase 2.*

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Model layer and infrastructure that MUST exist before any UI or repository work begins. These classes are shared by both user stories.

- [x] T001 Create `WorkoutInputKind` enum in `app/src/main/java/com/nutritrack/app/model/WorkoutInputKind.java`: three constants `MILES`, `MINUTES`, `TEXT` — no fields needed beyond the constant names.

- [x] T002 Create `WorkoutType` enum in `app/src/main/java/com/nutritrack/app/model/WorkoutType.java`: four constants `WALKING` (label="Walking", kind=MILES), `ELLIPTICAL` (label="Elliptical", kind=MINUTES), `WORKOUT` (label="Workout", kind=TEXT), `PILATES` (label="Pilates", kind=MINUTES). Fields: `private final String displayLabel` and `private final WorkoutInputKind inputKind`. Constructor takes both. Getters: `getDisplayLabel()`, `getInputKind()`. Override `toString()` to return `displayLabel` (used by ArrayAdapter in the Spinner).

- [x] T003 Create `WorkoutEntry` value object in `app/src/main/java/com/nutritrack/app/model/WorkoutEntry.java`: fields `private final String date`, `private final WorkoutType workoutType`, `private final String value`. Constructor validates: date non-null/non-empty, workoutType non-null, value non-null/non-empty (trimmed). Getters only — immutable.

- [x] T004 Create `WorkoutRepository` interface in `app/src/main/java/com/nutritrack/app/repository/WorkoutRepository.java`: single method `void appendWorkout(WorkoutEntry entry) throws Exception;`

- [x] T005 [P] Add unit tests for `WorkoutType` in `app/src/test/java/com/nutritrack/app/model/WorkoutTypeTest.java`: verify each of the 4 types has the correct displayLabel and inputKind; verify `toString()` returns displayLabel; verify `values()` contains exactly 4 entries.

- [x] T006 [P] Add unit tests for `WorkoutEntry` in `app/src/test/java/com/nutritrack/app/model/WorkoutEntryTest.java`: verify constructor stores date/type/value; verify constructor throws `IllegalArgumentException` for null date, null workoutType, null value, empty (trimmed) value.

- [x] T007 [P] Add string resources to `app/src/main/res/values/strings.xml`: `add_workout_button` ("Add Workout"), `workout_save_button` ("Save"), `workout_label_miles` ("Miles"), `workout_label_minutes` ("Minutes"), `workout_label_notes` ("Notes"), `workout_error_empty_value` ("Please enter a value"), `workout_error_save_failed` ("Failed to save. Please try again."), `workout_saved_toast` ("Workout saved").

- [x] T008 [P] Register `AddWorkoutActivity` in `app/src/main/AndroidManifest.xml`: add `<activity android:name=".ui.AddWorkoutActivity" android:label="Add Workout" />` inside the `<application>` block.

**Checkpoint**: Models compile, unit tests pass for WorkoutType and WorkoutEntry, manifest and strings updated. US1 implementation can now begin.

---

## Phase 3: User Story 1 — Log a Workout for Today (Priority: P1) 🎯 MVP

**Goal**: A user taps "Add Workout" on the meal detail screen, selects a workout type, enters a value, saves, and a row appears in the Workouts sheet.

**Independent Test**: Open the meal detail screen → tap "Add Workout" → select "Walking" → enter "2.5" → tap "Save" → verify a row appears in the Workouts sheet with today's date, "Walking", "2.5".

- [x] T009 [US1] Implement `SheetsWorkoutRepository` in `app/src/main/java/com/nutritrack/app/repository/SheetsWorkoutRepository.java`:
  - Constructor: `SheetsWorkoutRepository(Context context, GoogleAccountCredential credential)`
  - Implement `WorkoutRepository`
  - `appendWorkout(WorkoutEntry entry)`: build Sheets service (`new Sheets.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance(), credential).setApplicationName("NutriTrack").build()`), get spreadsheetId from `SettingsActivity.getSpreadsheetId(context)`, build `ValueRange` with one row `[entry.getDate(), entry.getWorkoutType().getDisplayLabel(), entry.getValue()]`, call `sheetsService.spreadsheets().values().append(spreadsheetId, "Workouts!A:C", body).setValueInputOption("USER_ENTERED").setInsertDataOption("INSERT_ROWS").execute()`.

- [x] T010 [US1] Create `activity_add_workout.xml` layout in `app/src/main/res/layout/activity_add_workout.xml`:
  - Root: vertical `LinearLayout` with 16dp padding
  - Row 1: `TextView` (label "Date:") + `TextView` id=`textWorkoutDate` (shows selected date, not editable)
  - Row 2: `TextView` label "Workout Type:" + `Spinner` id=`spinnerWorkoutType`
  - Row 3: `com.google.android.material.textfield.TextInputLayout` containing `com.google.android.material.textfield.TextInputEditText` id=`editWorkoutValue`; hint will be set programmatically
  - Row 4: `Button` id=`btnSaveWorkout` text=`@string/workout_save_button` full width
  - Use `?android:attr/borderlessButtonStyle` pattern consistent with existing layouts is NOT used here — Save is primary action, use filled button.

- [x] T011 [US1] Implement `AddWorkoutActivity` in `app/src/main/java/com/nutritrack/app/ui/AddWorkoutActivity.java`:
  - `EXTRA_DATE = "extra_date"` constant
  - `onCreate`: read `EXTRA_DATE` from intent; if null finish() + return. Set action bar title "Add Workout" with back navigation. Bind views. Populate `spinnerWorkoutType` with `ArrayAdapter` from `WorkoutType.values()` (toString() returns displayLabel). Set `OnItemSelectedListener` to: update `editWorkoutValue` hint (Miles/Minutes/Notes), set `inputType` (`TYPE_CLASS_NUMBER|TYPE_NUMBER_FLAG_DECIMAL` for MILES/MINUTES; `TYPE_CLASS_TEXT` for TEXT), clear the field value. Display date on `textWorkoutDate`.
  - Save click: validate `editWorkoutValue.getText().toString().trim()` non-empty — if empty show error text ("Please enter a value") and return. Disable save button. On background thread: create `WorkoutEntry(date, selectedType, value.trim())`, call `new SheetsWorkoutRepository(this, MainActivity.sharedCredential).appendWorkout(entry)`. On success (run on UI thread): show "Workout saved" Toast, finish(). On failure (run on UI thread): show "Failed to save" Toast, re-enable save button.
  - `onSupportNavigateUp`: finish(); return true.

- [x] T012 [US1] Add "Add Workout" button to `app/src/main/res/layout/activity_meal_detail.xml`:
  - Add `<Button android:id="@+id/btnAddWorkout" android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_margin="8dp" android:text="@string/add_workout_button" />` directly below the existing `btnMealDetailAddFood` button.

- [x] T013 [US1] Wire "Add Workout" button in `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java`:
  - In `onCreate`, after the existing `btnAddFood` wiring, add: `Button btnAddWorkout = findViewById(R.id.btnAddWorkout); btnAddWorkout.setOnClickListener(v -> { Intent intent = new Intent(this, AddWorkoutActivity.class); intent.putExtra(AddWorkoutActivity.EXTRA_DATE, date); startActivity(intent); });`

**Checkpoint**: Full end-to-end flow works — tap "Add Workout" → enter workout → tap Save → row appears in Workouts sheet. All unit tests pass.

---

## Phase 4: User Story 2 — Log a Workout for a Different Date (Priority: P2)

**Goal**: When the user navigates to a past date on the dashboard before opening a meal detail screen, the "Add Workout" flow uses that past date — not today's date.

**Independent Test**: Navigate to yesterday on the dashboard → tap a meal → tap "Add Workout" → select type, enter value → Save → verify the Workouts sheet row has yesterday's date in column A.

*The core behavior is already delivered by T011 and T013 — `AddWorkoutActivity` uses the date from the intent, which originates from `DashboardActivity.getSelectedTabName()`. No new production code is required.*

- [x] T014 [US2] Add unit tests for `AddWorkoutActivity` date propagation and validation in `app/src/test/java/com/nutritrack/app/ui/AddWorkoutActivityTest.java`:
  - Test: `AddWorkoutActivity` reads `EXTRA_DATE` from intent and stores it (use Robolectric-style or plain unit test with intent simulation if the project supports it; otherwise document as a manual verification step referencing quickstart.md scenario 7).
  - Test: empty value string blocks save — `WorkoutEntry` constructor throws `IllegalArgumentException` for blank value (covered by T006, but reference here for traceability).
  - Note: Full Espresso/instrumented test for the end-to-end flow is documented in quickstart.md scenarios 1–10.

**Checkpoint**: Date propagation is verified. Both US1 and US2 independently testable.

---

## Phase 5: Polish & Verification

- [x] T015 Run `./gradlew test` and confirm all unit tests pass with zero failures (WorkoutTypeTest, WorkoutEntryTest, AddWorkoutActivityTest, and all pre-existing tests).

- [x] T016 Run `./gradlew assembleDebug` to confirm the production build is unaffected.

---

## Dependencies & Execution Order

- **T001 → T002**: WorkoutType imports WorkoutInputKind.
- **T002 → T003**: WorkoutEntry imports WorkoutType.
- **T003 → T004**: WorkoutRepository method signature uses WorkoutEntry.
- **T001–T004 → T005, T006**: Tests compile only after model classes exist.
- **T007, T008**: Independent of model layer — can run in parallel with T001–T006.
- **T001–T008 → T009–T013**: All US1 tasks require the foundational layer.
- **T009 ∥ T010**: Independent files — can run in parallel.
- **T010 → T011**: Activity needs the layout to compile (R.layout.activity_add_workout).
- **T011 → T012, T013**: MealDetailActivity wiring needs AddWorkoutActivity class to exist.
- **T009–T013 → T014**: US2 test references AddWorkoutActivity.
- **T014 → T015 → T016**: Verification runs last.

### Parallel Opportunities

- T005 and T006 (tests) can be written in parallel after T002 and T003 respectively.
- T007 and T008 (strings + manifest) can run in parallel with anything.
- T009 and T010 (repository + layout) can run in parallel.

---

## Implementation Strategy

### MVP (User Story 1 only)

1. T001–T004 — foundational models
2. T007, T008 — strings + manifest (parallel)
3. T009, T010 — repository + layout (parallel)
4. T011 — AddWorkoutActivity
5. T012, T013 — wire into MealDetailActivity
6. T015, T016 — verify build + tests

### Full Delivery (both stories)

All of the above, then T014 (US2 test), then T015–T016.

---

## Notes

- `MainActivity.sharedCredential` is the existing credential reference — same pattern as `MealDetailActivity` and `FoodDetailActivity`.
- `SettingsActivity.getSpreadsheetId(context)` is the existing SharedPreferences lookup — same pattern as `SheetsEntryRepository`.
- The "Workouts" tab is assumed pre-existing; `SheetsWorkoutRepository` makes no attempt to create it.
- `WorkoutType.toString()` returning `displayLabel` is required for `ArrayAdapter` to display the correct label in the Spinner without a custom adapter.
- Background threading pattern: use `new Thread(() -> { try { ... } catch (Exception e) { runOnUiThread(() -> { ... }); } }).start()` — same pattern as `FoodDetailActivity` and `AddFoodToListActivity`.
