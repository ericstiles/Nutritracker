# Implementation Plan: Meal Detail View

**Branch**: `009-meal-detail-view` | **Date**: 2026-03-19 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/009-meal-detail-view/spec.md`

## Summary

Add a `MealDetailActivity` that opens when the user taps any of the six meal chips on the
Today's Nutrition dashboard. The activity shows only entries for the selected meal/date,
with a nutrition summary card (calories, fat calories, protein with % of goal, fiber with %
of goal) computed from those entries using the local food-list cache. Edit and delete
interactions are identical to `EditEntriesActivity`. The dashboard chip click handler is
redirected from `launchFoodSearchWithMeal()` to a new `launchMealDetail()` method.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Material Design Components (Chip, MaterialCardView), RecyclerView,
ItemTouchHelper, Google Sheets API v4, Play Services Auth
**Storage**: Google Sheets (remote — entries read/write), SharedPreferences via `FoodListCache`
(local food nutrition lookup, offline)
**Testing**: JUnit 4 (unit), Mockito (unit isolation), Espresso (UI / instrumented)
**Target Platform**: Android (min SDK per existing project config)
**Project Type**: Mobile Android application
**Performance Goals**: Meal totals computed from local cache — no extra network calls; page
must be interactive within 3 seconds on typical network connection
**Constraints**: Offline food-list cache must be populated before meal totals can be computed;
graceful empty-state if cache is empty
**Scale/Scope**: 6 meal categories × 1 date; entry counts expected in the single digits to
low tens

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD — spec has Given/When/Then scenarios | PASS | 3 user stories, 10 acceptance scenarios in spec.md |
| SOLID — Single Responsibility | PASS | `MealTotalsService` owns aggregation; `MealDetailActivity` owns UI only |
| SOLID — Dependency Inversion | PASS | Activity depends on `EntryRepository` interface, not concrete class |
| SOLID — Open/Closed | PASS | No existing classes modified beyond chip wiring in `DashboardActivity` |
| TDD — Red-Green-Refactor | PASS | Tasks ordered: write test → implement → verify |
| No unjustified complexity | PASS | Reuses existing `DailyTotals`, `EntryListAdapter`, `NutritionCalculator` |

## Project Structure

### Documentation (this feature)

```text
specs/009-meal-detail-view/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/           # Phase 1 output
│   └── MealDetailActivity-intent.md
└── tasks.md             # Phase 2 output (/speckit.tasks — NOT created here)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── ui/
│   ├── DashboardActivity.java          # Modified: chip click → launchMealDetail()
│   ├── MealDetailActivity.java         # NEW
│   └── EditEntriesActivity.java        # Unchanged
├── service/
│   └── MealTotalsService.java          # NEW
└── (all other packages unchanged)

app/src/main/res/layout/
├── activity_meal_detail.xml            # NEW
└── (all other layouts unchanged)

app/src/test/java/com/nutritrack/app/
└── service/
    └── MealTotalsServiceTest.java      # NEW (JUnit/Mockito)

app/src/androidTest/java/com/nutritrack/app/ui/
└── MealDetailActivityTest.java         # NEW (Espresso)
```

**Structure Decision**: Single-project Android app (Option 3 variant). New files follow
the existing `ui/` + `service/` layer separation. No new packages introduced.

## Complexity Tracking

No constitution violations. All additions are justified by the feature requirement and
follow existing project patterns.
