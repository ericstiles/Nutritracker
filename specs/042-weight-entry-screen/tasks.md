# Tasks: Weight Entry Screen

**Input**: Design documents from `/specs/042-weight-entry-screen/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, contracts/ ✅, quickstart.md ✅

**TDD**: Required by project constitution — tests MUST be written and verified to FAIL before implementation for every task with business logic.

---

## Phase 1: Setup

**Purpose**: Register the new Activity before any code references it.

- [x] T001 Register `WeightEntryActivity` in `app/src/main/AndroidManifest.xml` inside the `<application>` block: `<activity android:name=".ui.WeightEntryActivity" />`

---

## Phase 2: Foundational (Data Layer — Blocking Prerequisite for All Stories)

**Purpose**: Build `WeightEntry` model and two new data-layer methods with TDD. These are shared by US1, US2, US3, and US4.

**⚠️ CRITICAL**: All user story UI work depends on this phase. No WeightEntryActivity implementation can begin until T006 is GREEN.

### Model

- [x] T002 Create `WeightEntry.java` in `app/src/main/java/com/nutritrack/app/model/` as a plain Java class with `public final String date` and `public final Double weightLbs` (nullable) fields and a two-arg constructor.

### DAO Tests + Implementation

- [x] T003 Add 4 test methods for `getWeightsForDateRange` to `app/src/test/java/com/nutritrack/app/db/DailySnapshotDaoTest.java` using Scenarios 1–4 from quickstart.md: `getWeightsForDateRangeReturnsEmptyMapWhenNoRows`, `getWeightsForDateRangeExcludesNullWeightRows`, `getWeightsForDateRangeReturnsOnlyRowsInRange`, `getWeightsForDateRangeReturnsAllMatchingRows`. Verify all 4 FAIL (RED) before T004.

- [x] T004 Add `getWeightsForDateRange(String startDate, String endDate)` returning `Map<String, Double>` to `app/src/main/java/com/nutritrack/app/db/DailySnapshotDao.java`: `SELECT date, weight_lbs FROM daily_snapshots WHERE date >= ? AND date <= ? AND weight_lbs IS NOT NULL`. Returns an empty `HashMap` (never null) when no rows match. Verify all T003 tests pass (GREEN).

### Repository Tests + Implementation

- [x] T005 Add 4 test methods for `getWeightHistory` to `app/src/test/java/com/nutritrack/app/repository/DailySnapshotRepositoryTest.java` using Scenarios 5–8 from quickstart.md: `getWeightHistoryReturnsExactlySevenItems`, `getWeightHistoryIsOrderedMostRecentFirst`, `getWeightHistoryNullFillsDatesWithNoEntry`, `getWeightHistoryAllNullWhenNoEntriesExist`. Verify all 4 FAIL (RED) before T006.

- [x] T006 Add `getWeightHistory(String endDate)` returning `List<WeightEntry>` (exactly 7 items, most-recent-first) to `app/src/main/java/com/nutritrack/app/repository/DailySnapshotRepository.java`. Use `subtractDays(endDate, 6)` for the start date (reuse existing helper). Call `dao.getWeightsForDateRange(startDate, endDate)`, iterate 7 dates from endDate down, null-fill missing dates. Verify all T005 tests pass (GREEN).

**Checkpoint**: Run `JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home ./gradlew testDebugUnitTest --tests "com.nutritrack.app.db.DailySnapshotDaoTest" --tests "com.nutritrack.app.repository.DailySnapshotRepositoryTest"` — all tests GREEN.

---

## Phase 3: User Stories 1 & 4 — Dashboard Redesign + Basic Weight Entry (Priority: P1) 🎯 MVP

**Goal**: Replace the inline weight row with a read-only label + Weight chip on the dashboard. The chip opens a new WeightEntryActivity where the user can enter and save their weight for the selected date.

**Independent Test**: Navigate to any date, tap the Weight chip, enter `185`, tap Save — dashboard shows "Weight: 185.0 lbs". Navigate to another date — label is blank. Tap chip for that date — field is empty. SC-A, SC-B, SC-C, SC-D, SC-F, SC-G (quickstart.md).

### Implementation for US4 — Dashboard Weight Label

- [x] T007 [P] [US4] Add weight entry strings to `app/src/main/res/values/strings.xml`: `weight_chip_label` ("Weight"), `weight_entry_title` ("Weight"), `weight_avg_label` ("7-Day Average: %.1f lbs"), `weight_avg_no_data` ("7-Day Average: No data"), `weight_entry_today_label` ("Today's Weight"). Keep all existing weight strings — they are reused in WeightEntryActivity.

- [x] T008 [P] [US4] Update `app/src/main/res/layout/activity_dashboard.xml`:
  (a) Inside the `MaterialCardView`, replace `layoutWeightRow` (the horizontal LinearLayout containing the EditText and Save button) with a new horizontal LinearLayout containing two TextViews: label (`@string/weight_row_label`, 15sp) on the left and `textDashWeight` (id, 15sp, bold, empty text) on the right — styled identically to the calories/fiber rows.
  (b) Add a new `LinearLayout` row directly below the existing 3×2 meal chip grid: full-width, containing a single `com.google.android.material.chip.Chip` with id `chipWeight`, text `@string/weight_chip_label`, `layout_width="match_parent"`, same style as the meal chips.

- [x] T009 [US4] Update `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`:
  (a) Remove fields and code: `editTextWeight`, `btnSaveWeight`, `layoutWeightRow`, `saveWeightForDate()`, `saveWeightInBackground()`.
  (b) Add field declarations: `private TextView textDashWeight;` and `private Chip chipWeight;`.
  (c) In `showDashboard()`, bind both via `findViewById`; set `chipWeight.setOnClickListener(v -> launchWeightEntry())`.
  (d) Update `loadWeightForDate(date)` to call `runOnUiThread(() -> textDashWeight.setText(weight != null ? String.format(Locale.US, "%.1f lbs", weight) : ""))` — remove any EditText interaction.
  (e) Add `private void launchWeightEntry()`: creates `Intent` for `WeightEntryActivity`, puts `EXTRA_DATE = getSelectedTabName()`, calls `startActivityForResult(intent, REQUEST_WEIGHT_ENTRY)` where `REQUEST_WEIGHT_ENTRY = 1001` is a private static final int.
  (f) Override `onActivityResult`: if `requestCode == REQUEST_WEIGHT_ENTRY && resultCode == RESULT_OK`, call `loadWeightForDate(getSelectedTabName())`.
  (g) Update weekly view toggle: hide `chipWeight` (`View.GONE`) in weekly branch; show (`View.VISIBLE`) in daily branch. `textDashWeight` follows the same hide/show pattern as `textDashCalorieTarget`.

### Implementation for US1 — Weight Entry Activity (Basic)

- [x] T010 [US1] Create `app/src/main/res/layout/activity_weight_entry.xml`: vertical LinearLayout root; a `Toolbar`/title TextView showing the date; a "Today's Weight" label (`@string/weight_entry_today_label`); an `EditText` (id `editTextWeightEntry`, `inputType="numberDecimal"`, hint `@string/weight_hint`, `imeOptions="actionDone"`); a spacer; a `Button` (id `btnSaveWeightEntry`, text `@string/weight_save_button`, full-width, outlined style) pinned near the bottom. Leave room for the average label and RecyclerView to be added in Phase 4.

- [x] T011 [US1] Create `app/src/main/java/com/nutritrack/app/ui/WeightEntryActivity.java`:
  (a) Constant: `public static final String EXTRA_DATE = "extra_date"`.
  (b) `onCreate`: read `EXTRA_DATE` from Intent (finish with error if missing); store as `selectedDate`; bind views; set title/date label; load existing weight in background thread: call `buildSnapshotRepository().getWeightForDate(selectedDate)`, then `runOnUiThread` to pre-fill `editTextWeightEntry`.
  (c) Save logic (extracted method `saveAndReturn()`): parse `editTextWeightEntry` text — empty → save null; non-numeric → `setError("Enter a valid number")` return; `< 150 || > 250` → `setError("Weight must be between 150 and 250 lbs")` return; valid → background thread: `buildSnapshotRepository().saveWeightForDate(selectedDate, value)`, then `runOnUiThread(() -> { setResult(RESULT_OK); finish(); })`.
  (d) Wire `btnSaveWeightEntry.setOnClickListener` and IME done action to `saveAndReturn()`.
  (e) Default back-button behavior results in `RESULT_CANCELED` (Android default — no override needed).
  (f) Add `private DailySnapshotRepository buildSnapshotRepository()` delegating to `DatabaseProvider.getDatabase(this)`.

**Checkpoint**: Install on device/emulator. Tap Weight chip → screen opens → enter 185 → Save → dashboard shows "Weight: 185.0 lbs". Clear field and Save → label blank. Validation errors display correctly. Back button leaves label unchanged.

---

## Phase 4: User Stories 2 & 3 — History Table + 7-Day Average (Priority: P2)

**Goal**: Add the 7-day weight history table and the 7-day average label to `WeightEntryActivity`.

**Independent Test**: Record weights on 3 of the last 7 days. Open WeightEntryActivity. Verify the average shows the correct mean and the table shows 7 rows (3 with weights, 4 blank). SC-E, SC-H (quickstart.md).

### Implementation for US2 — Weight History Table

- [x] T012 [P] [US2] Create `app/src/main/res/layout/item_weight_history.xml`: horizontal `LinearLayout` with `textWeightHistoryDate` (`TextView`, `layout_width="0dp"`, `layout_weight="1"`, 15sp) on the left and `textWeightHistoryValue` (`TextView`, `layout_width="wrap_content"`, 15sp, `textAlignment="textEnd"`) on the right.

- [x] T013 [P] [US2] Create `app/src/main/java/com/nutritrack/app/ui/WeightHistoryAdapter.java` extending `RecyclerView.Adapter<WeightHistoryAdapter.ViewHolder>`. Constructor takes `List<WeightEntry>`. In `onBindViewHolder`: format `entry.date` using `new SimpleDateFormat("EEE, MMM d", Locale.getDefault())` parsed from `"yyyy-MM-dd"`; set `textWeightHistoryDate`; set `textWeightHistoryValue` to `String.format(Locale.US, "%.1f lbs", entry.weightLbs)` if non-null, else `""`.

- [x] T014 [US2] Update `app/src/main/res/layout/activity_weight_entry.xml`: add `RecyclerView` (id `recyclerWeightHistory`, `layout_width="match_parent"`, `layout_height="0dp"`, `layout_weight="1"`) below the average label section (which will be added in T015 as a placeholder `TextView`). Keep `btnSaveWeightEntry` at the bottom outside the scrollable area.

- [x] T015 [US2] Update `app/src/main/java/com/nutritrack/app/ui/WeightEntryActivity.java`: in `onCreate`, after the basic view bindings, initialize `RecyclerView recyclerWeightHistory = findViewById(R.id.recyclerWeightHistory)` with `LinearLayoutManager`; start a background thread to call `buildSnapshotRepository().getWeightHistory(selectedDate)`, then `runOnUiThread` to set a new `WeightHistoryAdapter(history)` on the RecyclerView.

### Implementation for US3 — 7-Day Average

- [x] T016 [US3] Update `app/src/main/res/layout/activity_weight_entry.xml`: add `textWeightAvg` (`TextView`, `layout_width="match_parent"`, 14sp, `layout_marginBottom="8dp"`) between the weight input section and the RecyclerView.

- [x] T017 [US3] Update `app/src/main/java/com/nutritrack/app/ui/WeightEntryActivity.java`: bind `textWeightAvg = findViewById(R.id.textWeightAvg)`; start a background thread to call `buildSnapshotRepository().getWeeklyAverageWeight(selectedDate)`, then `runOnUiThread` to set `textWeightAvg.setText(avg != null ? getString(R.string.weight_avg_label, avg) : getString(R.string.weight_avg_no_data))`.

**Checkpoint**: Record weights on 3 days, open WeightEntryActivity — 7-row table appears with correct values and blanks; average label shows correct mean. SC-E (quickstart.md).

---

## Phase 5: Polish & Cross-Cutting Concerns

- [x] T018 Run full unit test suite and confirm no regressions: `JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home ./gradlew testDebugUnitTest`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: Must complete first — WeightEntryActivity must be registered before any code references it
- **Phase 2 (Foundational)**: T002 → T003 → T004 → T005 → T006 (sequential TDD pairs); BLOCKS all UI phases
- **Phase 3 (US1 + US4)**: T007/T008 [P] → T009 → T010 → T011; depends on Phase 2
- **Phase 4 (US2 + US3)**: T012/T013 [P] → T014 → T015 → T016 → T017; depends on Phase 3 (T010/T011)
- **Phase 5 (Polish)**: Depends on Phases 3 and 4 complete

### Within Each Phase

```
Phase 2:   T002 → T003 (RED) → T004 (GREEN) → T005 (RED) → T006 (GREEN)
Phase 3:   T007 [P] ┐
                    ├── T009 → T010 → T011
           T008 [P] ┘
Phase 4:   T012 [P] ┐
                    ├── T014 → T015 → T016 → T017
           T013 [P] ┘
```

T007 and T008 can run in parallel (strings.xml vs layout file).
T012 and T013 can run in parallel (layout item vs adapter, no conflict).

---

## Implementation Strategy

### MVP (US1 + US4 — 11 tasks)

1. Complete Phase 1 (T001)
2. Complete Phase 2 (T002–T006) — data layer with TDD
3. Complete Phase 3 (T007–T011) — dashboard label + chip + basic weight entry screen
4. Run T018 (partial)
5. **STOP and VALIDATE**: Weight entry chip → screen → save → label updates end-to-end

### Full Delivery

Complete Phase 4 (US2 + US3) — history table + average (T012–T017)
Complete Phase 5 — final test run (T018)

Total tasks: 18 (1 setup + 5 foundational + 5 US1/US4 + 6 US2/US3 + 1 polish)
