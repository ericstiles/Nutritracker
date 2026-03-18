# Tasks: Nutrient Goals & Display Polish

**Input**: Design documents from `/specs/006-nutrient-goals/`
**Prerequisites**: plan.md (required), spec.md (required), research.md, data-model.md, quickstart.md

**Tests**: Included — constitution requires TDD (Red-Green-Refactor cycle).

**Organization**: Tasks grouped by user story for independent implementation and testing.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

---

## Phase 1: Foundational (Blocking Prerequisite for US1)

**Purpose**: Add the new calculation method that US1's dashboard display depends on. Written test-first.

**⚠️ CRITICAL**: US1's goal-based percentage display cannot be implemented until this method exists.

### Test (Red)

- [X] T001 Write failing tests for `calculatePercentageOfGoal(int actual, int goal)` — cover: 75/100→75, 10/30→33 (rounds), 120/100→120 (over goal), 0/100→0, any/0→0 (guard) in `app/src/test/java/com/nutritrack/app/service/NutritionCalculatorTest.java`

### Implementation (Green)

- [X] T002 Add `public static long calculatePercentageOfGoal(int actual, int goal)` to `app/src/main/java/com/nutritrack/app/service/NutritionCalculator.java` — formula: `Math.round((actual * 100.0) / goal)`, guard: return 0 if `goal <= 0`
- [X] T003 Verify all T001 tests pass

**Checkpoint**: `calculatePercentageOfGoal` is tested and working. US1 implementation can begin.

---

## Phase 2: User Story 1 — Configure Daily Protein and Fiber Goals (Priority: P1) 🎯 MVP

**Goal**: Users can set personal daily protein and fiber targets in Settings; the dashboard shows goal-based percentages for those two nutrients.

**Independent Test**: Set protein goal to 150g in Settings, log 75g protein for the day, open dashboard — should show "75g (50%)". Set fiber goal to 30g, log 10g — should show "10g (33%)".

### Settings — SharedPreferences helpers

- [X] T004 [P] [US1] Add two preference keys and four static helper methods to `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java`:
  - `KEY_PROTEIN_GOAL = "protein_goal_grams"`, `DEFAULT_PROTEIN_GOAL = 100`
  - `KEY_FIBER_GOAL = "fiber_goal_grams"`, `DEFAULT_FIBER_GOAL = 30`
  - `public static int getProteinGoal(Context context)` — reads from `"nutritrack_settings"`, returns DEFAULT_PROTEIN_GOAL if not set
  - `public static void saveProteinGoal(Context context, int grams)` — writes to `"nutritrack_settings"`
  - `public static int getFiberGoal(Context context)` — reads from `"nutritrack_settings"`, returns DEFAULT_FIBER_GOAL if not set
  - `public static void saveFiberGoal(Context context, int grams)` — writes to `"nutritrack_settings"`

### Settings — UI fields

- [X] T005 [P] [US1] Add two numeric input fields to `app/src/main/res/layout/activity_settings.xml`:
  - `editProteinGoal` (TextInputEditText, inputType=number) with hint "Protein goal (g)"
  - `editFiberGoal` (TextInputEditText, inputType=number) with hint "Fiber goal (g)"
  - Place below the existing `editRetentionDays` field, above `btnSave`

- [X] T006 [US1] Wire the new fields in `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java`:
  - In `onCreate`: find both EditTexts, populate with current saved values via `getProteinGoal()` / `getFiberGoal()`
  - In the `btnSave` click handler: parse both fields; if value < 1, show a Toast error and return without saving; otherwise call `saveProteinGoal()` / `saveFiberGoal()`

### Dashboard — use goal-based percentages

- [X] T007 [US1] Update `loadDailyTotals()` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` to use goal-based percentages for protein and fiber:
  - Read `proteinGoal = SettingsActivity.getProteinGoal(this)` and `fiberGoal = SettingsActivity.getFiberGoal(this)`
  - Replace the calorie-based percentage calls for protein and fiber with `NutritionCalculator.calculatePercentageOfGoal(totals.getProtein(), proteinGoal)` and `NutritionCalculator.calculatePercentageOfGoal(totals.getFiber(), fiberGoal)`
  - Display format unchanged: `"Xg (Y%)"` — only the denominator changes

### String resources

- [X] T008 [P] [US1] Add string resources to `app/src/main/res/values/strings.xml`:
  - `protein_goal_hint` = "Protein goal (g)"
  - `fiber_goal_hint` = "Fiber goal (g)"
  - `goal_invalid` = "Goal must be at least 1g"

**Checkpoint**: Users can configure protein/fiber goals in Settings and see goal-based percentages on the daily dashboard. MVP is deliverable.

---

## Phase 3: User Story 2 — Dashboard Layout: Nutrition Card at Top (Priority: P2)

**Goal**: The nutrition card sits immediately below the title; free space falls between the date selector and the action buttons; buttons remain at the bottom.

**Independent Test**: Visual check — on a standard phone screen, the nutrition card is flush below the title, the three action buttons are visible at the bottom, and blank space appears in the middle.

### Implementation

- [X] T009 [US2] Move the `<View android:layout_weight="1" />` spacer in `app/src/main/res/layout/activity_dashboard.xml`:
  - Remove it from its current position between the `MaterialCardView` (line ~174) and the date selector `LinearLayout`
  - Insert it between the date selector `LinearLayout` closing tag and the `btnAddFood` Button
  - No Java changes required

**Checkpoint**: Layout correct — card at top, spacer in middle, buttons at bottom.

---

## Phase 4: User Story 3 — Integer Averages on Weekly Totals (Priority: P3)

**Goal**: All average values in the weekly view display as whole numbers with no decimal points.

**Independent Test**: Switch to Weekly view with a week of data — all `/day` average values in parentheses are whole numbers (e.g., "2021/day" not "2021.43/day").

### Implementation

- [X] T010 [US3] In `loadWeeklyTotals()` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`, wrap each average accessor in `Math.round()` before passing to `formatValue()`:
  - `Math.round(summary.getAvgCalories())` for the calories average
  - `Math.round(summary.getAvgFatCalories())` for fat calories average
  - `Math.round(summary.getAvgProtein())` for protein average
  - `Math.round(summary.getAvgFiber())` for fiber average
  - Cast result to `long` (or `int`) so `formatValue(double)` receives a whole number

**Checkpoint**: Weekly averages show as integers.

---

## Phase 5: Polish & Cross-Cutting Concerns

- [X] T011 Verify edge case: protein/fiber goal of 0 is impossible at save time (blocked by T006 validation), but confirm `calculatePercentageOfGoal` returns 0 gracefully if called with goal=0 — confirm by inspecting tests from T001
- [X] T012 Verify no regression: existing calorie-based percentage calls in the codebase are unaffected — `calculatePercentageOfCalories` must still exist and pass its existing tests in `app/src/test/java/com/nutritrack/app/service/NutritionCalculatorTest.java`
- [X] T013 Verify weekly view edge case: 0 days of data — averages show "0/day" without errors (existing `WeeklySummary.zero()` path handles this; confirm by tracing through `loadWeeklyTotals()`)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Foundational (Phase 1)**: No dependencies — can start immediately
- **US1 (Phase 2)**: T004–T008 can start after T003 (new calculation method ready); T004/T005/T008 can run in parallel; T006 requires T004 (helpers must exist); T007 requires T002 (method) and T004 (helpers)
- **US2 (Phase 3)**: Independent of all other phases — pure XML change
- **US3 (Phase 4)**: Independent of Phases 2 and 3 — only depends on existing WeeklySummary averages
- **Polish (Phase 5)**: After all user stories complete

### Parallel Opportunities

```
# Foundational:
T001 (write failing tests) → can be written even before T002

# US1:
T004 (SharedPreferences helpers) ─┐
T005 (XML fields)                 ├─ all parallel (different files)
T008 (string resources)           ─┘
T006 (wire fields in Java) → after T004
T007 (dashboard %) → after T002 + T004

# US2 and US3:
T009 (spacer move) ─┐
T010 (round averages)─┘  both parallel (different concerns, same file — serialize if editing DashboardActivity)
```

---

## Implementation Strategy

### MVP First (User Story 1)

1. Phase 1: Write failing test → implement `calculatePercentageOfGoal` → tests pass
2. Phase 2: Add SharedPreferences helpers + UI fields + wire up dashboard
3. **STOP and VALIDATE**: Settings saves goals, dashboard shows correct percentages
4. Deploy if ready — layout fix and integer averages follow

### Incremental Delivery

1. Foundational → new method tested ✓
2. Add US1 → goal configuration works, percentages correct → Deploy (MVP!)
3. Add US2 → layout polished → Deploy
4. Add US3 → weekly averages clean → Deploy
5. Polish → edge case verification → Final

---

## Notes

- Total: 13 tasks (3 foundational, 7 US1, 1 US2, 1 US3, 3 polish)
- US2 and US3 are independent of US1 and of each other
- No new Java classes or files — all changes to existing files
- The `calculatePercentageOfCalories` method is kept unchanged; the new method is additive
