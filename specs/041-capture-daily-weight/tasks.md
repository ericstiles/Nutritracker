# Tasks: Capture Daily Weight

**Input**: Design documents from `/specs/041-capture-daily-weight/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, contracts/ ✅, quickstart.md ✅

**TDD**: Required by project constitution — tests MUST be written and verified to FAIL before implementation for every task with business logic.

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Confirm branch prerequisites and data layer foundation are in place.

- [x] T001 Confirm `040-daily-stats-snapshot` is merged into `main` and `041-capture-daily-weight` is rebased on top — verify `MigrationRegistry.getMigrations()` returns 2 migrations and `daily_snapshots` table exists after migrations run. If not merged, merge `040-daily-stats-snapshot` → `main` then `git rebase main` on this branch.

> If T001 reveals the branch is missing feature 040, rebase before proceeding. All subsequent tasks require the `daily_snapshots` table.

---

## Phase 2: Foundational (Data Layer — Blocking Prerequisite for All Stories)

**Purpose**: Build `DailySnapshotDao` and `DailySnapshotRepository` with TDD. These are shared by US1, US2, and US3.

**⚠️ CRITICAL**: US1, US2, and US3 all depend on this phase. No UI work can begin until T005 is GREEN.

### DAO Tests + Implementation

- [x] T002 Write `DailySnapshotDaoTest.java` in `app/src/test/java/com/nutritrack/app/db/` with 6 test methods matching quickstart.md Scenarios 1–6: `getWeightReturnsNullWhenNoRow`, `getWeightReturnsNullWhenRowExistsButWeightNull`, `saveWeightInsertsNewRow`, `saveWeightUpdatesExistingRowWithoutTouchingOtherColumns`, `saveWeightWithNullClearsValue`, `differentDatesAreIndependent`. Use `SQLiteDatabase.create(null)` + `new MigrationRunner(MigrationRegistry.getMigrations()).runMigrations(db)`. Verify all 6 tests FAIL (RED) before T003.

- [x] T003 Create `DailySnapshotDao.java` in `app/src/main/java/com/nutritrack/app/db/` implementing: `getWeight(String date) → Double` (nullable), `saveWeight(String date, Double weightLbs)` using INSERT for new rows and UPDATE for existing rows (check with COUNT — never use INSERT OR REPLACE to avoid clobbering other columns). Verify all T002 tests pass (GREEN).

### Repository Tests + Implementation

- [x] T004 Write `DailySnapshotRepositoryTest.java` in `app/src/test/java/com/nutritrack/app/repository/` with test methods: `saveAndRetrieveWeight`, `clearWeightReturnsNull`. Use Robolectric in-memory DB matching quickstart.md Repository Tests section. Verify all tests FAIL (RED) before T005.

- [x] T005 Create `DailySnapshotRepository.java` in `app/src/main/java/com/nutritrack/app/repository/` implementing `getWeightForDate(String date) → Double` (nullable) and `saveWeightForDate(String date, Double weightLbs)` delegating to `DailySnapshotDao`. Verify all T004 tests pass (GREEN).

**Checkpoint**: Run `JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home ./gradlew testDebugUnitTest --tests "com.nutritrack.app.db.DailySnapshotDaoTest" --tests "com.nutritrack.app.repository.DailySnapshotRepositoryTest"` — all 8 tests GREEN.

---

## Phase 3: User Story 1 — Record Weight for Selected Date (Priority: P1) 🎯 MVP

**Goal**: User can enter and save their body weight for the currently selected date from the dashboard. Pre-fills on return. Validates input range 50–999 lbs.

**Independent Test**: Record a weight on the dashboard, close the app (or navigate away), return to the same date, verify the value is still displayed. Test navigation to a different date shows blank.

### Implementation for User Story 1

- [x] T006 [US1] Add weight label strings to `app/src/main/res/values/strings.xml`: `weight_row_label` ("Weight:"), `weight_hint` ("lbs"), `weight_save_button` ("Save"), `weight_error_invalid` ("Enter a valid number"), `weight_error_range` ("Weight must be between 150 and 250 lbs").

- [x] T007 [US1] Add weight input row to `app/src/main/res/layout/activity_dashboard.xml` inside the `MaterialCardView` (after `textDashFiber` row, before `</LinearLayout>` closing the card's inner layout): a horizontal `LinearLayout` containing `TextView` (label, `@string/weight_row_label`), `EditText` (id `editTextWeight`, `inputType="numberDecimal"`, hint `@string/weight_hint`, `imeOptions="actionDone"`, `layout_weight="1"`), and `Button` (id `btnSaveWeight`, text `@string/weight_save_button`, compact outlined style). Set `android:id="@+id/layoutWeightRow"` on the container `LinearLayout`.

- [x] T008 [US1] Declare weight UI fields in `DashboardActivity.java`: add `private EditText editTextWeight;`, `private Button btnSaveWeight;`, `private LinearLayout layoutWeightRow;` fields. In `showDashboard()`, bind them via `findViewById` after the existing `textDashCalorieTarget` binding. Hide `layoutWeightRow` (GONE) when `isWeeklyView = true` at dashboard init.

- [x] T009 [US1] Add `loadWeightForDate(String date)` method to `DashboardActivity.java`: runs on a background thread, calls `new DailySnapshotRepository(new DailySnapshotDao(DatabaseProvider.getDatabase(this))).getWeightForDate(date)`, then `runOnUiThread` to set `editTextWeight.setText(weight != null ? String.valueOf(weight) : "")` and clear any existing error. Call `loadWeightForDate(getSelectedTabName())` at the end of `loadDateIntoCache()` success path (inside the `runOnUiThread` block) and in `showDashboard()` after `loadDateIntoCache` is called.

- [x] T010 [US1] Add `saveWeightForDate(String date)` method to `DashboardActivity.java` with validation: parse `editTextWeight.getText().toString().trim()` — if empty call `saveWeightInBackground(date, null)` and return; if not parseable as double set `editTextWeight.setError(getString(R.string.weight_error_invalid))` and return; if value < 150 or value > 250 set `editTextWeight.setError(getString(R.string.weight_error_range))` and return; otherwise call `saveWeightInBackground(date, value)`.

- [x] T011 [US1] Add `saveWeightInBackground(String date, Double weightLbs)` method to `DashboardActivity.java`: runs save on background thread via `new Thread(() -> { new DailySnapshotRepository(...).saveWeightForDate(date, weightLbs); }).start()`. In `showDashboard()`, wire `btnSaveWeight.setOnClickListener(v -> saveWeightForDate(getSelectedTabName()))` and `editTextWeight.setOnEditorActionListener` for `EditorInfo.IME_ACTION_DONE` → same save call.

- [x] T012 [US1] Ensure `loadWeightForDate` is called on every date navigation in `DashboardActivity.java`: add call inside `navigateDate()`, `showDatePicker()` callback, and `btnToday` click listener — each after the existing `loadDateIntoCache(...)` call when not in weekly view.

**Checkpoint**: Install on emulator/device. Navigate dates, enter weights, verify per-date persistence and cross-date isolation. SC-001 (≤3 taps), SC-002 (persistence), SC-003 (validation), SC-004 (isolation).

---

## Phase 4: User Story 2 — Clear/Remove Weight for Selected Date (Priority: P2)

**Goal**: User can clear the recorded weight for the selected date by emptying the field and tapping Save, returning the day to an unset state.

**Independent Test**: Record weight, clear field, tap Save, navigate away, return — field is blank.

**Note**: The clear path is the empty-input branch of `saveWeightForDate()` already implemented in T010 (saves `null`). This phase verifies it is complete and adds a targeted DAO test.

### Implementation for User Story 2

- [x] T013 [US2] Add `saveWeightWithNullClearsExistingValue` test to `DailySnapshotDaoTest.java` if not already present (per T002 Scenario 5). Verify that after `saveWeight(date, 185.5)` then `saveWeight(date, null)`, `getWeight(date)` returns `null`. Verify GREEN. If the test was already included in T002, mark this task complete by confirmation.

- [x] T014 [US2] Verify the empty-field path in `saveWeightForDate()` (T010): manually trace the code path for empty string input → `saveWeightInBackground(date, null)` → repository `saveWeightForDate(date, null)` → DAO `saveWeight(date, null)` → UPDATE sets `weight_lbs = NULL`. No code changes required if T010 is complete; this is an audit + confirmation task.

**Checkpoint**: Enter a weight, then clear field and Save — field stays blank after navigating away and returning.

---

## Phase 5: User Story 3 — View Weekly Average Weight (Priority: P2)

**Goal**: In weekly view, replace the editable weight row with a read-only "Weekly avg: X lbs" label showing the mean of all recorded weights for the displayed 7-day period. Blank if no weights recorded.

**Independent Test**: Record weights on 3 days of a week. Switch to weekly view. Verify the label shows the arithmetic mean of those 3 values rounded to 1 decimal place.

### DAO + Repository — Average Method (TDD)

- [x] T015 [US3] Add average weight test methods to `DailySnapshotDaoTest.java`: `getAverageWeightReturnsNullWhenNoRowsInRange`, `getAverageWeightExcludesNullValues`, `getAverageWeightCalculatesCorrectMeanFromMultipleRows`, `getAverageWeightReturnsSingleValueWhenOnlyOneRow`. Use the date range `startDate = "2026-05-25"`, `endDate = "2026-05-31"` for clarity. Verify all 4 tests FAIL (RED) before T016. Run via `./gradlew testDebugUnitTest --tests "com.nutritrack.app.db.DailySnapshotDaoTest"`.

- [x] T016 [US3] Add `getAverageWeight(String startDate, String endDate) → Double` (nullable) to `DailySnapshotDao.java`: `SELECT ROUND(AVG(weight_lbs), 1) FROM daily_snapshots WHERE date >= ? AND date <= ? AND weight_lbs IS NOT NULL`. Returns null when no matching rows. Verify all T015 tests pass (GREEN).

- [x] T017 [US3] Add `getWeeklyAverageWeightReturnsNullWhenNoWeights` and `getWeeklyAverageWeightCalculatesCorrectMean` test methods to `DailySnapshotRepositoryTest.java`. The repository method receives the week-end date and computes start date (6 days back). Verify FAIL (RED) before T018.

- [x] T018 [US3] Add `getWeeklyAverageWeight(String endDate) → Double` (nullable) to `DailySnapshotRepository.java`: compute `startDate` as `endDate` minus 6 days using `Calendar`, then call `dao.getAverageWeight(startDate, endDate)`. Verify all T017 tests GREEN.

### Weekly View UI

- [x] T019 [US3] Add `textWeeklyAvgWeight` `TextView` to `app/src/main/res/layout/activity_dashboard.xml` in the same location as `layoutWeightRow` (adjacent to it, not inside the card — matches pattern of `textWeeklyInfo`): `android:id="@+id/textWeeklyAvgWeight"`, `android:visibility="gone"`, same text size as other weekly stat labels.

- [x] T020 [US3] Add `textWeeklyAvgWeight` field declaration and `findViewById` binding to `DashboardActivity.java` in `showDashboard()`.

- [x] T021 [US3] Add `loadWeeklyAverageWeight(String endDate)` method to `DashboardActivity.java`: background thread calls `new DailySnapshotRepository(...).getWeeklyAverageWeight(endDate)`, then `runOnUiThread` to set `textWeeklyAvgWeight.setText(avg != null ? getString(R.string.weekly_avg_weight_label, avg) : "")`. Add `weekly_avg_weight_label` string to `strings.xml`: `"Weekly avg: %.1f lbs"`. Call `loadWeeklyAverageWeight(getSelectedTabName())` from within `loadWeeklyTotals()` after the main weekly data loads.

- [x] T022 [US3] Wire view-mode toggling in `DashboardActivity.java`: in the toggle listener (weekly branch) add `layoutWeightRow.setVisibility(View.GONE)` and `textWeeklyAvgWeight.setVisibility(View.VISIBLE)`; in the daily branch add `layoutWeightRow.setVisibility(View.VISIBLE)` and `textWeeklyAvgWeight.setVisibility(View.GONE)`. Ensure both views start in correct state in `showDashboard()` initial setup (weight row VISIBLE, weekly avg GONE).

**Checkpoint**: Record weights on multiple days. View weekly summary — "Weekly avg: X lbs" appears. Switch back to daily — editable field returns. SC-005 (correct average excluding blank days).

---

## Phase 6: Polish & Cross-Cutting Concerns

- [x] T023 Run full unit test suite and confirm no regressions: `JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home ./gradlew testDebugUnitTest`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: Branch rebase prerequisite — must be confirmed first
- **Phase 2 (Foundational)**: T002 → T003 → T004 → T005 (sequential TDD pairs); BLOCKS all UI phases
- **Phase 3 (US1)**: T006–T012 sequential; depends on Phase 2 complete
- **Phase 4 (US2)**: T013–T014; depends on Phase 3 complete (reuses US1 save path)
- **Phase 5 (US3)**: T015–T022; DAO/repo tasks sequential TDD; UI tasks can follow; depends on Phase 2
- **Phase 6 (Polish)**: Depends on Phases 3, 4, 5 complete

### Within Each Phase

```
Phase 2:  T002 (RED) → T003 (GREEN) → T004 (RED) → T005 (GREEN)
Phase 3:  T006 [P] → T007 [P] → T008 → T009 → T010 → T011 → T012
Phase 4:  T013 → T014
Phase 5:  T015 (RED) → T016 (GREEN) → T017 (RED) → T018 (GREEN)
          → T019 [P] → T020 [P] → T021 → T022
Phase 6:  T023
```

T006 and T007 can run in parallel (strings.xml vs layout file, no conflict).
T019 and T020 can run in parallel (layout vs Activity fields, no conflict).

---

## Implementation Strategy

### MVP (User Story 1 Only — 12 tasks)

1. Confirm T001 (branch has 040 migrations)
2. Complete Phase 2 (T002–T005) — data layer with TDD
3. Complete Phase 3 (T006–T012) — weight entry UI
4. Run T023 — all tests GREEN
5. **STOP and VALIDATE**: Per-date weight entry works end-to-end

### Full Delivery

Complete Phase 4 (US2) — clear path (small, mostly verification)
Complete Phase 5 (US3) — weekly average display (8 tasks: 4 TDD + 4 UI)
Complete Phase 6 — final test run

Total tasks: 23 (1 setup + 4 foundational + 7 US1 + 2 US2 + 8 US3 + 1 polish)
