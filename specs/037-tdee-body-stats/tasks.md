# Tasks: TDEE Body Stats Display (037-tdee-body-stats)

**Input**: Design documents from `/specs/037-tdee-body-stats/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓, contracts/ ✓

**TDD**: Tests are written FIRST. T001 (TdeeCalculatorTest) must be written and verified to fail before T002 (TdeeCalculator implementation).

**Organization**: Tasks grouped by dependency layer for independent delivery.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no shared dependencies)
- **[US#]**: Which user story this task belongs to
- All paths are relative to `app/src/`

---

## Phase 1: Foundational — TdeeCalculator Service (TDD)

**Purpose**: Pure Java TDEE calculation service. Both user stories depend on this. Independently verifiable — no UI required.

**⚠️ CRITICAL**: No user story work can begin until T001 and T002 are complete.

**Checkpoint**: `./gradlew test` passes — all 14 TdeeCalculator unit tests green.

- [x] T001 Write 14 failing unit tests for `TdeeCalculator.calculateTdee()` and `TdeeCalculator.isComplete()` covering: valid male, valid female, sentinel age/weight/height/sex/activity, out-of-range age low/high, out-of-range weight low/high, height too short, isComplete true/false — in `test/java/com/nutritrack/app/service/TdeeCalculatorTest.java`
- [x] T002 Implement `TdeeCalculator` with static `calculateTdee(String sex, int ageYears, int weightLbs, int heightFeet, int heightInches, String activityLevel)` returning TDEE kcal (0 if invalid) and `isComplete(...)` returning boolean — using Mifflin-St Jeor BMR × activity multiplier with unit conversions (lbs→kg ×0.453592, inches→cm ×2.54) in `main/java/com/nutritrack/app/service/TdeeCalculator.java`
- [x] T003 [P] Add string resources for Body Stats section header, field labels (Sex, Age, Weight, Height, Activity Level), activity level spinner entries (Sedentary/Lightly Active/Moderately Active/Very Active/Extra Active), validation error messages (age, weight, height out of range), and Daily Target label in `main/res/values/strings.xml`

---

## Phase 2: User Story 1 — Body Stats Settings Section (Priority: P1) 🎯 MVP

**Goal**: User can enter and save five body stats (sex, age, weight, height, activity level) in a new Settings section. Stats persist across app restarts.

**Independent Test**: Open Settings → scroll to Body Stats → enter valid values → Save → reopen Settings → values are pre-populated.

**Acceptance scenarios covered**: US1-1, US1-2, US1-3, US1-4

- [x] T004 [US1] Add Body Stats form section to `main/res/layout/activity_settings.xml`: section header TextView, RadioGroup for sex (Male/Female), EditText for age (numeric), EditText for weight in lbs (numeric), two EditTexts for height feet and inches (numeric), Spinner for activity level (5 items from string-array resource) — placed after the existing Fiber Goal field and before the Import button
- [x] T005 [US1] Add six SharedPreferences keys (`body_sex`, `body_age`, `body_weight_lbs`, `body_height_feet`, `body_height_inches`, `body_activity_level`) and 12 static get/save methods (getBodySex, saveBodySex, getBodyAge, saveBodyAge, getBodyWeightLbs, saveBodyWeightLbs, getBodyHeightFeet, saveBodyHeightFeet, getBodyHeightInches, saveBodyHeightInches, getBodyActivityLevel, saveBodyActivityLevel) to `main/java/com/nutritrack/app/ui/SettingsActivity.java` — same pattern as getProteinGoal/saveProteinGoal; sentinels: sex/activity "" when absent, age/weight 0, height feet/inches -1
- [x] T006 [US1] Wire Body Stats UI in `SettingsActivity.onCreate()` in `main/java/com/nutritrack/app/ui/SettingsActivity.java`: (a) populate all five fields from saved values on load, (b) on btnSave validate age 10–120, weight 50–700, combined height 36–107 inches — show Toast error and return on invalid value, (c) on valid save call all six save methods and continue existing save flow

**Checkpoint**: Body stats entered in Settings, saved, and re-populated on reopen. `./gradlew test` still passes.

---

## Phase 3: User Story 2 — Dashboard Daily Target Display (Priority: P2)

**Goal**: Dashboard shows a "Daily Target" row displaying the TDEE kcal when body stats are complete. The row is hidden when stats are absent. Not shown in weekly view.

**Independent Test**: With body stats saved, open dashboard → Daily Target row visible with correct kcal value. Switch to weekly view → row disappears. Clear body stats → row hidden.

**Acceptance scenarios covered**: US2-1, US2-2, US2-3

- [x] T007 [US2] Add a `textDashCalorieTarget` TextView row (initially `android:visibility="gone"`) to the calorie section of `main/res/layout/activity_dashboard.xml` — display format: "X kcal target" using the string resource added in T003; place it directly below `textDashCalories`
- [x] T008 [US2] In `main/java/com/nutritrack/app/ui/DashboardActivity.java`: (a) declare `TextView textDashCalorieTarget` field, (b) in `showDashboard()` bind it via `findViewById(R.id.textDashCalorieTarget)`, (c) in `displayTotals()` call `TdeeCalculator.calculateTdee()` using SettingsActivity body stat getters — if TDEE > 0 set text and show row, else hide row, (d) in `loadWeeklyTotals()` success callback force `textDashCalorieTarget.setVisibility(View.GONE)` — target is daily-only

**Checkpoint**: Dashboard shows target alongside consumed total. Weekly view hides target. Absent stats hides target.

---

## Final Phase: Polish & Verification

- [x] T009 Run `./gradlew test` and verify all tests pass including the 14 new TdeeCalculator tests — fix any regressions
- [x] T010 [P] Run `./gradlew lint` and resolve any new warnings introduced by the Body Stats fields or TdeeCalculator class
- [ ] T011 Manual verification per `quickstart.md`: enter Male/35/185lbs/5ft11in/Moderately Active → verify ~2,784 kcal target on dashboard → change to Sedentary → verify ~2,155 kcal → force-close and reopen → verify persistence → switch to weekly view → verify target hidden — document result in a comment on this task

---

## Dependencies

```
T001 → T002 (test before implement)
T001, T002, T003 → T004 → T005 → T006
T001, T002, T003 → T007 → T008
T006, T008 → T009, T010, T011
```

## Parallel Execution Opportunities

| Phase | Can run in parallel |
|-------|---------------------|
| Phase 1 (Foundational) | T003 alongside T001 (different files) |
| Phase 2 (US1) and Phase 3 (US2) | T004–T006 and T007–T008 can start simultaneously after Phase 1 |
| Final Phase | T009 and T010 simultaneously |

## Implementation Strategy (MVP First)

**MVP**: Phases 1 + 2 — user can enter body stats and the TDEE is calculated and stored. Dashboard shows the target once US2 (Phase 3) is also added.

**Full delivery**: All three phases — body stats entry (US1) + dashboard display (US2).

---

## Summary

| Phase | Tasks | Purpose |
|-------|-------|---------|
| Phase 1: Foundational (TDD) | T001–T003 | TdeeCalculator + strings |
| Phase 2: US1 Body Stats Settings | T004–T006 | Settings form + persistence |
| Phase 3: US2 Dashboard Display | T007–T008 | Target row on dashboard |
| Final: Polish | T009–T011 | Tests, lint, manual sign-off |
| **Total** | **11 tasks** | |
