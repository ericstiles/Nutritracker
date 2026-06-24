# Implementation Plan: Progress Visualization

**Branch**: `075-progress-visualization` | **Date**: 2026-06-22 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/075-progress-visualization/spec.md`

## Summary

Add two independent trend visualization screens to NutriTrack: (1) a weight progress chart accessed via the weight chip on the dashboard, and (2) a nutrition trends chart accessed by tapping the daily nutrition totals card. Both display line charts with 7/30/90-day range selectors, handle data gaps gracefully, and load entirely from local SQLite.

## Technical Context

**Language/Version**: Java 11 (source and build tooling)  
**Primary Dependencies**: Android SDK 34, Material Design Components, MPAndroidChart (new — charting library)  
**Storage**: Plain SQLite via `SQLiteOpenHelper` — `daily_snapshots` table (weight), `food_entries` table (nutrition)  
**Testing**: JUnit 4, Mockito 5.8.0, Robolectric 4.12.2, Espresso 3.7.0  
**Target Platform**: Android (minSdk 26, targetSdk 34)  
**Project Type**: Mobile app (Android)  
**Performance Goals**: Chart renders in <1 second for 90 days of data  
**Constraints**: Offline-capable (no network calls), no new SQLite migrations required  
**Scale/Scope**: Up to 90 data points per chart; 2 new Activities, 2 new layouts

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD (Given/When/Then scenarios) | PASS | Spec has 9 acceptance scenarios across 3 user stories |
| SOLID — Single Responsibility | PASS | Separate Activity per visualization; data access via existing DAOs |
| SOLID — Open/Closed | PASS | New Activities extend existing patterns; no modification to existing Activities needed except adding click listeners |
| SOLID — Liskov Substitution | N/A | No inheritance hierarchies introduced |
| SOLID — Interface Segregation | PASS | Existing DAO interfaces are already focused |
| SOLID — Dependency Inversion | PASS | Activities use DAO abstractions via `DatabaseProvider` |
| TDD (RED → GREEN → REFACTOR) | PASS | Plan includes test-first approach for data retrieval and chart data transformation |
| Complexity / YAGNI | PASS | No new tables, migrations, or abstractions beyond what's needed |

## Project Structure

### Documentation (this feature)

```text
specs/075-progress-visualization/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
└── tasks.md             # Phase 2 output (created by /speckit.tasks)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── ui/
│   ├── WeightProgressActivity.java     # NEW — weight trend chart screen
│   └── NutritionTrendsActivity.java    # NEW — nutrition trends chart screen
├── db/
│   ├── DailySnapshotDao.java           # EXISTING — add getWeightsForDateRange (already exists)
│   └── FoodEntryDao.java               # EXISTING — add getDailyTotalsForDateRange (NEW method)
└── model/
    └── DailyTotals.java                # EXISTING — no changes

app/src/main/res/layout/
├── activity_weight_progress.xml        # NEW — weight chart layout
├── activity_nutrition_trends.xml       # NEW — nutrition chart layout
└── activity_dashboard.xml              # MODIFY — add click listener targets

app/src/test/java/com/nutritrack/app/
├── db/
│   └── FoodEntryDaoTest.java           # MODIFY — add range query tests
└── ui/
    ├── WeightProgressActivityTest.java  # NEW — Robolectric tests
    └── NutritionTrendsActivityTest.java # NEW — Robolectric tests
```

**Structure Decision**: Two new Activities following the existing pattern (e.g., `WeightEntryActivity`, `MealDetailActivity`). No new packages — files land in existing `ui/` and `db/` packages.
