# Tasks: Daily Activity Streak Counter

**Input**: Design documents from `/specs/050-daily-streak/`
**Prerequisites**: plan.md ✅ spec.md ✅ research.md ✅ data-model.md ✅ quickstart.md ✅

> **Key finding**: No new database schema or migrations required — three independent streaks are calculated by querying existing tables (`food_entries`, `workout_entries`, `daily_snapshots`). New classes: `StreakDao` (SQL queries), `StreakCalculator` (pure-Java algorithm), `StreakCounts` (value object). UI change: one new `TextView` in `activity_dashboard.xml` + wiring in `DashboardActivity`. Total diff: ~150 lines across 5 files.

---

## Phase 1: Setup

*No new project initialization required — existing Android + SQLite + Gradle structure is reused. No schema migration needed.*

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Create `StreakCalculator` and `StreakCounts` (pure-Java, no Android deps) — foundation for both user stories. Unit-testable without Robolectric.

- [x] T001 Create `StreakCounts` value object in `app/src/main/java/com/nutritrack/app/streak/StreakCounts.java` — immutable holder with `int food`, `int exercise`, `int weight` fields and constructor `StreakCounts(int food, int exercise, int weight)` with getters `getFood()`, `getExercise()`, `getWeight()`
- [x] T002 Create `StreakCalculator` in `app/src/main/java/com/nutritrack/app/streak/StreakCalculator.java` — single static method `calculate(List<String> sortedDatesDesc, String today)` returning `int`; implement grace period (anchor = today if present, else yesterday if present, else return 0); walk backward counting consecutive days using `SimpleDateFormat("yyyy-MM-dd", Locale.US)` and `Calendar.add(DAY_OF_YEAR, -1)` — no Android imports
- [x] T003 Add unit test for `StreakCalculator` in `app/src/test/java/com/nutritrack/app/streak/StreakCalculatorTest.java` — cover: empty list → 0; today anchor, 3 consecutive → 3; yesterday anchor (grace period), 5 consecutive → 5; gap in run → only recent consecutive days count; streak of 5 → no fire (caller responsibility); streak of 6 → count = 6; future date entries excluded (today = anchor, future date in list ignored)

---

## Phase 3: User Story 1 — View Three Independent Streaks in Dashboard Header (Priority: P1) 🎯 MVP

**Goal**: The main dashboard header shows `<food> / <exercise> / <weight>` streak counts, each computed independently from its table, refreshed every time the dashboard loads or returns to foreground.

**Independent Test**: Insert food for 3 days, exercise for 1 day, no weight entries; open dashboard; header shows `3 / 1 / 0`.

- [x] T004 [US1] Create `StreakDao` in `app/src/main/java/com/nutritrack/app/db/StreakDao.java` — constructor `StreakDao(SQLiteDatabase db)`; three methods returning `List<String>` (dates as `YYYY-MM-DD` strings sorted newest-first): `getFoodDates()` → `SELECT DISTINCT date FROM food_entries ORDER BY date DESC`; `getExerciseDates()` → `SELECT DISTINCT date FROM workout_entries ORDER BY date DESC`; `getWeightDates()` → `SELECT date FROM daily_snapshots WHERE weight_lbs IS NOT NULL ORDER BY date DESC`
- [x] T005 [US1] Add integration test for `StreakDao` in `app/src/test/java/com/nutritrack/app/db/StreakDaoTest.java` — use in-memory SQLite (`SQLiteDatabase.create(null)`) with `V1InitialSchema` and `V2DailySnapshot` migrations applied; verify `getFoodDates()` returns distinct dates sorted descending; verify `getWeightDates()` excludes rows where `weight_lbs IS NULL`; verify empty tables return empty lists
- [x] T006 [US1] Add `TextView` for streak display to `app/src/main/res/layout/activity_dashboard.xml` — insert as first child of the root `LinearLayout` (before the `MaterialButtonToggleGroup`): `android:id="@+id/textStreak"`, `android:layout_width="match_parent"`, `android:layout_height="wrap_content"`, `android:textSize="18sp"`, `android:textAlignment="center"`, `android:paddingTop="8dp"`, `android:paddingBottom="4dp"`, `android:contentDescription="@string/streak_content_description"`
- [x] T007 [US1] Add string resource to `app/src/main/res/values/strings.xml` — add `<string name="streak_content_description">Activity streaks: food, exercise, weight</string>`
- [x] T008 [US1] Wire streak loading in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` — (1) add field `private TextView textStreak;` near other view fields; (2) in `showDashboard()` after existing `findViewById` calls, add `textStreak = findViewById(R.id.textStreak);` and call `loadStreaks();`; (3) in `onResume()` after the existing `if (textDashCalories != null)` guard, add `if (textStreak != null) loadStreaks();`; (4) add private method `loadStreaks()` that runs a background thread querying `StreakDao` via `DatabaseProvider.getDatabase(this)`, calls `StreakCalculator.calculate()` three times with today's date from `getSelectedTabName()` — wait, today should always be device local date, not the selected tab date — use `new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date())`, then calls `runOnUiThread(() -> textStreak.setText(buildStreakText(counts)));`; (5) add private method `buildStreakText(StreakCounts counts)` that builds the display string: food count + (food > 5 ? "🔥" : "") + " / " + exercise count + (exercise > 5 ? "🔥" : "") + " / " + weight count + (weight > 5 ? "🔥" : "")

**Checkpoint**: At this point, all three streaks display in the dashboard header and refresh on every load/return.

---

## Phase 4: User Story 2 — Fire Indicator for Streaks Greater Than 5 (Priority: P2)

**Goal**: When any individual streak exceeds 5, 🔥 appears immediately after that streak's number. Each is evaluated independently.

**Independent Test**: Set food streak to 6, exercise to 3, weight to 5; header shows `6🔥 / 3 / 5` (only food has fire).

> **Note**: The fire indicator logic is entirely contained in `buildStreakText()` implemented in T008 (`count > 5` check). US2 has no additional implementation tasks — the display logic from US1 already satisfies all of US2's acceptance criteria. Verify the behavior with the tests below.

- [x] T009 [US2] Add edge-case unit tests for fire threshold in `app/src/test/java/com/nutritrack/app/streak/StreakCalculatorTest.java` — add test: streak count of exactly 5 returns 5 (caller must confirm no fire at 5); streak count of 6 returns 6 (caller applies fire at > 5); streak count of 0 returns 0

**Checkpoint**: Fire emoji appears exactly when streak strictly exceeds 5; US1 and US2 both fully functional.

---

## Phase 5: Polish

- [x] T010 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew test` — all unit tests including `StreakCalculatorTest` and `StreakDaoTest` must pass with no failures
- [x] T011 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew lint` — no new lint errors or warnings introduced by this feature; parse `app/build/reports/lint-results-debug.xml` with Python to confirm

---

## Dependencies

```
T001 → T002 (StreakCounts needed by StreakCalculator return type)
T002 → T003 (calculator must exist before testing it)
T002 → T008 (DashboardActivity calls StreakCalculator)
T004 → T005 (StreakDao must exist before testing it)
T004 → T008 (DashboardActivity instantiates StreakDao)
T006 → T008 (layout must exist before wiring view ID)
T007 → T006 (string resource needed by layout)
T001, T002, T003, T004, T005, T006, T007, T008 → T009 (all impl done before fire threshold test)
T010, T011 (final quality gates, after all implementation tasks)
```

**Story dependency order**: US1 depends on Foundational (T001–T003). US2 depends on US1 (T008 must exist to verify fire logic). Polish depends on everything.

---

## Parallel Opportunities

**T004 and T006/T007 are parallel** — `StreakDao` (T004) and the layout change (T006+T007) touch different files and have no shared dependency.

**T003 and T005 are parallel** — `StreakCalculatorTest` and `StreakDaoTest` can be written simultaneously.

---

## Implementation Strategy

**MVP (single pass)**: T001 → T002 → T003 → T004 → T005 → T006 → T007 → T008 → T009 → T010 → T011

The feature is small enough to implement in one pass. Fire emoji support (US2) is embedded in `buildStreakText()` with no additional implementation tasks beyond the US2 verification test.

**Recommended order**: T001 (value object) → T002 (calculator) → T003 (calculator tests, confirm passing) → T004 (StreakDao) → T005 (StreakDao tests) → T006+T007 (layout + string) → T008 (DashboardActivity wiring) → T009 (fire threshold tests) → T010 → T011
