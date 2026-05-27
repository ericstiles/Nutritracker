# Tasks: Weekly Weight Loss Goal (038-weight-loss-goal)

**Input**: Design documents from `/specs/038-weight-loss-goal/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓, contracts/ ✓

**TDD**: Per project constitution, tests are written FIRST. T002 (tests) must be written and verified to fail before T004 (SettingsActivity implementation).

**Organization**: Tasks grouped by dependency layer for independent delivery.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no shared dependencies)
- **[US#]**: Which user story this task belongs to
- All paths are relative to `app/src/`

---

## Phase 1: Foundational — Shared String Resources

**Purpose**: String resources are required by the Settings layout (US1). Must complete before US1 layout work.

**⚠️ CRITICAL**: No user story work can begin until T001 is complete.

**Checkpoint**: `./gradlew assembleDebug` passes — no missing resource references.

- [x] T001 Add string resources for Weight Goal: section label (`weight_goal_label`), two string-arrays (`weight_goal_entries` with 5 display labels and `weight_goal_values` with 5 stored constants: MAINTAIN / LOSE_HALF / LOSE_ONE / LOSE_ONE_HALF / LOSE_TWO) in `main/res/values/strings.xml`

---

## Phase 2: User Story 1 — Weight Goal Setting (Priority: P1) 🎯 MVP

**Goal**: User can open Settings, select a weekly weight loss goal from five options, save, and have the selection persist across app restarts.

**Independent Test**: Open Settings → scroll to Body Stats → tap Weight Goal spinner → select "Lose 1 lb/wk" → tap Save → force-close → reopen Settings → confirm "Lose 1 lb/wk" is selected.

**Acceptance scenarios covered**: US1-1 through US1-5

- [x] T002 [US1] Write 7 failing unit tests for `getWeightGoalDeficit()` covering: MAINTAIN→0, LOSE_HALF→250, LOSE_ONE→500, LOSE_ONE_HALF→750, LOSE_TWO→1000, empty-string-sentinel→0, unrecognized-value→0 — in `test/java/com/nutritrack/app/ui/WeightGoalDeficitTest.java` (test the static helper method directly, loading only the switch logic)
- [x] T003 [P] [US1] Add Weight Goal label TextView and Spinner (`spinnerWeightGoal`) directly below the Activity Level Spinner in `main/res/layout/activity_settings.xml` — use `@array/weight_goal_entries` for entries; place above the divider View that precedes the cleanup section
- [x] T004 [US1] In `main/java/com/nutritrack/app/ui/SettingsActivity.java`: (a) add constant `KEY_BODY_WEIGHT_GOAL = "body_weight_goal"`, (b) declare `Spinner spinnerWeightGoal` field, (c) add static `saveBodyWeightGoal(Context, String)` and `getBodyWeightGoal(Context)` → String (returns "" when absent), (d) add static `getWeightGoalDeficit(Context)` → int using switch on `getBodyWeightGoal()` returning 0/250/500/750/1000, (e) in `populateBodyStatsFields()` bind the spinner via `findViewById` and set its selection from saved value, (f) in `validateAndSaveBodyStats()` call `saveBodyWeightGoal()` with the string from `weight_goal_values` at the spinner's selected index

**Checkpoint**: Body Stats settings show Weight Goal spinner, selection saves and restores. `./gradlew test` passes — all 7 new deficit tests green.

---

## Phase 3: User Story 2 — Dashboard Adjusted Target (Priority: P2)

**Goal**: Dashboard "X kcal target" row shows TDEE minus the daily deficit corresponding to the saved weight loss goal. Existing hide logic (body stats absent, weekly view) is unchanged.

**Independent Test**: With body stats saved (Male/35/185lbs/5ft11in/Moderately Active, TDEE ~2,784) and goal "Lose 1 lb/wk" saved, open Dashboard → verify target reads "2,284 kcal target".

**Acceptance scenarios covered**: US2-1 through US2-7

- [x] T005 [US2] In `main/java/com/nutritrack/app/ui/DashboardActivity.java` `displayTotals()`: replace the current `int tdee = TdeeCalculator.calculateTdee(...)` display line — keep TDEE calculation unchanged, then subtract `SettingsActivity.getWeightGoalDeficit(this)` before calling `getString(R.string.daily_target_label, displayedTarget)` where `displayedTarget = tdee - deficit`; visibility guard (`tdee > 0`) stays on `tdee`, not on `displayedTarget`

**Checkpoint**: Dashboard reflects adjusted target for all 5 goal options. Absent-stats and weekly-view hide conditions unchanged.

---

## Final Phase: Polish & Verification

- [x] T006 Run `./gradlew test` and verify all tests pass including the 7 new WeightGoalDeficitTest tests — fix any regressions
- [x] T007 [P] Run `./gradlew lint` and resolve any new warnings introduced by the Weight Goal spinner or new methods
- [ ] T008 Manual verification per `quickstart.md`: Scenario 1 (default = Maintain, no change) → Scenario 2 (Lose 1 lb/wk → 2,284 kcal) → Scenario 3 (all 5 deficit levels) → Scenario 4 (persistence) → Scenario 5 (revert to Maintain) → Scenario 6 (absent stats hides target) → Scenario 7 (weekly view hides target) — document result in a comment on this task

---

## Dependencies

```
T001 → T003 (layout needs string-array resource)
T001 → T004 (SettingsActivity needs resource keys)
T002 → T004 (tests must fail before implementation)
T001, T002, T003, T004 → T005
T005 → T006, T007, T008
```

## Parallel Execution Opportunities

| Phase | Can run in parallel |
|-------|---------------------|
| Phase 2 (US1) | T003 alongside T002 (different files) |
| Final Phase | T006 and T007 simultaneously |

## Implementation Strategy (MVP First)

**MVP**: Phase 1 + Phase 2 — user can select and save a weight loss goal. Dashboard update (Phase 3) completes the feature.

**Full delivery**: All phases — goal selection (US1) + adjusted dashboard target (US2).

---

## Summary

| Phase | Tasks | Purpose |
|-------|-------|---------|
| Phase 1: Foundational | T001 | String resources |
| Phase 2: US1 Settings | T002–T004 | Goal selector + persistence |
| Phase 3: US2 Dashboard | T005 | Adjusted calorie target |
| Final: Polish | T006–T008 | Tests, lint, manual sign-off |
| **Total** | **8 tasks** | |
