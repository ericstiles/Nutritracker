# Implementation Plan: Nutrient Goals & Display Polish

**Branch**: `006-nutrient-goals` | **Date**: 2026-03-18 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/006-nutrient-goals/spec.md`

## Summary

Add configurable daily protein and fiber goals to Settings (defaults 100g / 30g); change the dashboard protein and fiber percentages to be calculated against these goals instead of total calories. Fix weekly totals display to use integer averages. Move the nutrition card to the top of the dashboard with action buttons anchored to the bottom.

## Technical Context

**Language/Version**: Java 8 (Android), Java 11 (build tooling)
**Primary Dependencies**: Material Design Components, SharedPreferences, Android Views
**Storage**: SharedPreferences (local — goal values alongside spreadsheet ID and retention period)
**Testing**: JUnit, Mockito (unit isolation)
**Target Platform**: Android
**Project Type**: Mobile app
**Performance Goals**: N/A — trivial setting reads and integer arithmetic
**Constraints**: Must not break existing percentage display; must not affect weekly goal display (weekly view shows total/avg, not goal-based %)
**Scale/Scope**: UI + settings change on 2 files; 1 new calculation path

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD (Given/When/Then) | PASS | Spec has acceptance scenarios for all 3 user stories |
| Single Responsibility | PASS | Goal storage in SettingsActivity, calculation in NutritionCalculator, display in DashboardActivity |
| Open/Closed | PASS | New overload of `calculatePercentageOfGoal()` extends NutritionCalculator without modifying the existing method |
| Liskov Substitution | N/A | No inheritance changes |
| Interface Segregation | N/A | No new interfaces |
| Dependency Inversion | PASS | DashboardActivity reads goals via SettingsActivity static helpers — consistent with existing pattern |
| TDD (Red-Green-Refactor) | PASS | Calculation method is pure and easily unit tested |
| YAGNI / Simplicity | PASS | Minimal change — new setting keys, new calculation method, layout tweak |

## Project Structure

### Documentation (this feature)

```text
specs/006-nutrient-goals/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── checklists/
│   └── requirements.md
└── tasks.md             # Phase 2 output (via /speckit.tasks)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── service/
│   └── NutritionCalculator.java     # MODIFIED: add calculatePercentageOfGoal(int grams, int goal)
└── ui/
    ├── SettingsActivity.java         # MODIFIED: add protein goal + fiber goal fields and prefs helpers
    └── DashboardActivity.java        # MODIFIED: read goals, use new method, fix weekly int display, fix layout order

app/src/main/res/layout/
└── activity_settings.xml             # MODIFIED: add protein goal + fiber goal inputs
    activity_dashboard.xml            # MODIFIED: move spacer to between card and buttons

app/src/test/java/com/nutritrack/app/
└── service/
    └── NutritionCalculatorTest.java  # MODIFIED: add tests for calculatePercentageOfGoal
```

**Structure Decision**: All changes are within existing files. No new classes, repositories, or interfaces needed. The calculation method is a pure function addition to NutritionCalculator; the UI reads goals via existing SettingsActivity pattern.

## Complexity Tracking

No constitution violations to justify.
