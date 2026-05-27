# Implementation Plan: Weekly Weight Loss Goal

**Branch**: `038-weight-loss-goal` | **Date**: 2026-05-26 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/038-weight-loss-goal/spec.md`

## Summary

Add a "Weight Goal" spinner to the Body Stats section in Settings, storing the selection as a SharedPreferences string. On the Dashboard, subtract the corresponding daily calorie deficit from the TDEE before displaying the target. Follows the exact same pattern as ActivityLevel established in 037-tdee-body-stats.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK, Material Design Components (existing — no new deps)
**Storage**: SharedPreferences (`nutritrack_settings`) — new key `body_weight_goal`
**Testing**: JUnit 4.13.2, Mockito 5.8.0, Espresso 3.6.1
**Target Platform**: Android (min SDK per existing project)
**Project Type**: Mobile app
**Performance Goals**: Instantaneous (local preference read — no network)
**Constraints**: No new third-party libraries; must not break existing 037 tests
**Scale/Scope**: Single-user personal app; 1 new SharedPreferences key, 1 new spinner, 1 arithmetic change on Dashboard

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD — Given/When/Then scenarios | ✅ PASS | 12 acceptance scenarios in spec (US1: 5, US2: 7) |
| SOLID — Single Responsibility | ✅ PASS | Deficit lookup stays in SettingsActivity (pref layer); Dashboard only reads and subtracts |
| SOLID — Open/Closed | ✅ PASS | WeightGoal values added as a new string-array resource; no existing code modified except wiring |
| TDD — Tests written first | ✅ PASS | Tasks will require TdeeCalculatorTest additions before implementation |
| No unjustified complexity | ✅ PASS | Pure preference + arithmetic; no new classes or abstractions beyond what 037 established |

## Project Structure

### Documentation (this feature)

```text
specs/038-weight-loss-goal/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/           # Phase 1 output
│   └── weight-goal-contract.md
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (affected files)

```text
app/src/main/res/values/strings.xml                    # New weight_goal_entries + weight_goal_values arrays
app/src/main/res/layout/activity_settings.xml          # New spinner + label below spinnerActivityLevel
app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java  # New key constant, field, get/save methods, wire-up
app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java # displayTotals(): subtract deficit from TDEE
app/src/test/java/com/nutritrack/app/service/TdeeCalculatorTest.java  # Add deficit mapping tests
```

**Structure Decision**: Single Android app module. All changes are confined to the existing Settings and Dashboard activities plus string resources — same structure as 037.

## Implementation Approach

### Deficit Mapping

| Spinner label | Stored value | Daily deficit (kcal) |
|---------------|-------------|---------------------|
| Maintain Weight | MAINTAIN | 0 |
| Lose 0.5 lb/wk | LOSE_HALF | 250 |
| Lose 1 lb/wk | LOSE_ONE | 500 |
| Lose 1.5 lb/wk | LOSE_ONE_HALF | 750 |
| Lose 2 lb/wk | LOSE_TWO | 1000 |

### Dashboard Formula

```
displayedTarget = TdeeCalculator.calculateTdee(...) - getWeightGoalDeficit(context)
```

`getWeightGoalDeficit` returns 0 when no goal is saved (maintains backward compatibility).

### SharedPreferences Sentinel

- Key: `body_weight_goal`
- Absent / empty string → treat as MAINTAIN (0 deficit) — existing users see no change.

## Complexity Tracking

No violations. This feature is a straight extension of the 037 pattern.
