# Implementation Plan: Protein & Fiber Percentage on Daily Total

**Branch**: `004-macro-percentages` | **Date**: 2026-03-18 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/004-macro-percentages/spec.md`

## Summary

Display protein and fiber as percentages of total daily calories alongside existing gram values in the dashboard's daily totals view. Calculation: (grams × 4) / total calories × 100, rounded to nearest whole number. Handle zero-calorie edge case gracefully.

## Technical Context

**Language/Version**: Java 8 (Android), Java 11 (build tooling)
**Primary Dependencies**: Material Design Components
**Storage**: N/A (calculated from existing DailyTotals data)
**Testing**: JUnit, Mockito (unit isolation)
**Target Platform**: Android
**Project Type**: Mobile app
**Performance Goals**: N/A — trivial calculation on already-loaded data
**Constraints**: Must fit percentage text alongside gram values in existing layout
**Scale/Scope**: UI display change + one calculation utility

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD (Given/When/Then) | PASS | Spec has acceptance scenarios for both user stories |
| Single Responsibility | PASS | Percentage calculation in utility/service, display in UI |
| Open/Closed | PASS | Extends DailyTotals display without modifying data model |
| Liskov Substitution | N/A | No inheritance changes |
| Interface Segregation | N/A | No new interfaces |
| Dependency Inversion | PASS | Calculation logic is a pure function, no dependencies |
| TDD (Red-Green-Refactor) | PASS | Percentage calculation easily unit tested |
| YAGNI / Simplicity | PASS | Simple calculation + display format change |

## Project Structure

### Documentation (this feature)

```text
specs/004-macro-percentages/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
└── tasks.md             # Phase 2 output (via /speckit.tasks)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── service/
│   └── NutritionCalculator.java     # MODIFIED: add percentage calculation methods
└── ui/
    └── DashboardActivity.java       # MODIFIED: update display to show "Xg (Y%)"

app/src/main/res/layout/
└── activity_dashboard.xml           # POSSIBLY MODIFIED: widen text views if needed

app/src/test/java/com/nutritrack/app/
└── service/
    └── NutritionCalculatorTest.java # MODIFIED: add percentage calculation tests
```

**Structure Decision**: Minimal change. Add percentage methods to existing `NutritionCalculator` service, update dashboard display formatting. No new files needed.

## Complexity Tracking

No constitution violations to justify.
