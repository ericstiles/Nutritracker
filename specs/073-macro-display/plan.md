# Implementation Plan: Macro Totals Display

**Branch**: `073-macro-display` | **Date**: 2026-06-17 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/073-macro-display/spec.md`

## Summary

Surface daily macro totals (protein g, carbs g, total fat g) on the Dashboard and per-meal macro totals on MealDetail. The underlying data (carbohydrates, total_fat columns) already exists in `food_entries` — this feature adds two fields to `DailyTotals`, updates SQL aggregations, and adds UI bindings in both screens. No schema migration, no new dependencies.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK, Material Design Components (existing — no new deps)
**Storage**: SQLite via existing `FoodEntryDao` — `food_entries` table already has `total_fat` and `carbohydrates` columns
**Testing**: JUnit 4, Mockito 5.8.0, Robolectric (existing)
**Target Platform**: Android (minSdk per project)
**Project Type**: mobile-app
**Performance Goals**: N/A — display-only change, no new queries
**Constraints**: Macro values must update in the same render cycle as calories (no additional load step)
**Scale/Scope**: 2 screens affected (Dashboard, MealDetail), 1 model class, 1 DAO, 1 service, 2 layouts

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| BDD scenarios defined | PASS | Spec has Given/When/Then for both stories + edge cases |
| SOLID compliance | PASS | Changes follow existing layered architecture (DAO → Model → Service → Activity) |
| TDD approach | PASS | Tasks will follow RED-GREEN-REFACTOR cycle |
| Complexity justified (YAGNI) | PASS | Only adding what's needed — two fields, no new abstractions |

## Project Structure

### Documentation (this feature)

```text
specs/073-macro-display/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (files affected)

```text
app/src/main/java/com/nutritrack/app/
├── model/
│   └── DailyTotals.java          # Add carbs + fat fields
├── db/
│   └── FoodEntryDao.java          # Add carbs + fat to SQL aggregations
├── service/
│   └── MealTotalsService.java     # Sum carbs + fat from SheetEntry
└── ui/
    ├── DashboardActivity.java     # Bind new fields to TextViews
    └── MealDetailActivity.java    # Bind new fields to TextViews

app/src/main/res/layout/
├── activity_dashboard.xml         # Add 2 TextViews (carbs, fat)
└── activity_meal_detail.xml       # Add 2 TextViews (carbs, fat)

app/src/test/java/com/nutritrack/app/
├── model/
│   └── DailyTotalsTest.java       # Test new fields + zero()
├── service/
│   └── MealTotalsServiceTest.java # Test carbs + fat aggregation
└── db/
    └── FoodEntryDaoTest.java      # Test updated SQL aggregation
```
