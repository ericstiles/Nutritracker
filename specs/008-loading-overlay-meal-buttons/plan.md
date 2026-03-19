# Implementation Plan: Loading Overlay and Meal Quick-Link Buttons

**Branch**: `008-loading-overlay-meal-buttons` | **Date**: 2026-03-19 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/008-loading-overlay-meal-buttons/spec.md`

## Summary

Two independent dashboard improvements: (1) convert the inline loading text to a floating overlay so the nutrition card never shifts position, and (2) add six meal quick-link buttons in a 2×3 grid that launch food entry with the meal pre-selected. Both changes are primarily XML layout work with minimal Java changes.

## Technical Context

**Language/Version**: Java 8 (Android), Java 11 (build tooling)
**Primary Dependencies**: Material Design Components, Android Views, Google Sheets API v4
**Storage**: N/A — no new persistence (meal category is transient intent state)
**Testing**: JUnit (unit), Espresso (UI)
**Target Platform**: Android
**Project Type**: Mobile app
**Performance Goals**: Layout reflow eliminated during loading; overlay appears/disappears without jank
**Constraints**: No new dependencies; no new activities
**Scale/Scope**: Two layout changes + three Java files touched

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD (Given/When/Then scenarios) | ✅ PASS | Spec has acceptance scenarios for both user stories |
| SOLID — Single Responsibility | ✅ PASS | Overlay is pure layout; meal pre-selection is a single method call in `setupMealSelection()` |
| SOLID — Open/Closed | ✅ PASS | `FoodDetailActivity.setupMealSelection()` extended via optional intent extra, not modified |
| SOLID — Dependency Inversion | ✅ PASS | No new direct instantiations; existing DI patterns unchanged |
| TDD — Red-Green-Refactor | ✅ PASS | Unit tests for meal extra parsing; layout changes are visual (Espresso for UI) |
| Complexity justified | ✅ PASS | `FrameLayout` wrap is minimal; no new abstractions |

## Project Structure

### Documentation (this feature)

```text
specs/008-loading-overlay-meal-buttons/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/ui/
├── DashboardActivity.java       # Add meal button wiring
├── MainActivity.java            # Forward EXTRA_MEAL_CATEGORY to FoodDetailActivity
└── FoodDetailActivity.java      # Read extra, pre-select meal chip

app/src/main/res/layout/
└── activity_dashboard.xml       # Wrap card in FrameLayout; add meal button grid

app/src/main/res/values/
└── strings.xml                  # Add meal button label strings (if not already present)

app/src/test/java/com/nutritrack/app/ui/
└── FoodDetailActivityTest.java  # New: meal pre-selection unit tests
```

**Structure Decision**: Single Android project (existing). All changes are within the `app` module.
