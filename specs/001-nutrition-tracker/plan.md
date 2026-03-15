# Implementation Plan: Nutrition Tracker

**Branch**: `001-nutrition-tracker` | **Date**: 2026-03-15 | **Spec**: `specs/001-nutrition-tracker/spec.md`
**Input**: Feature specification from `/specs/001-nutrition-tracker/spec.md`

## Summary

Android nutrition tracking app with Google Sheets backend. Users search foods, adjust servings, view nutrition previews, categorize meals, and insert entries to daily tabs. The dashboard shows daily totals with date selection. New: users can add custom foods to the "List" tab directly from the app. Built with Java, Android XML layouts, Google Sheets API v4.

## Technical Context

**Language/Version**: Java 8 language features (Android), Java 11 build tooling
**Primary Dependencies**: Google API Client for Android, Google Sheets API v4, Play Services Auth, Material Design Components, RecyclerView, Gson
**Storage**: Google Sheets (remote), SharedPreferences (local cache)
**Testing**: JUnit 4, Espresso (UI), Mockito
**Target Platform**: Android API 26+
**Project Type**: Mobile app
**Performance Goals**: Sub-5-second search, sub-1-second nutrition recalculation, sub-30-second full workflow
**Constraints**: Single-user, offline food search via cache, network required for sheet writes
**Scale/Scope**: Single user, ~500 foods in list, 6 meal categories per day

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Evidence |
|-----------|--------|----------|
| BDD | ✅ PASS | All user stories have Given/When/Then acceptance scenarios |
| SOLID | ✅ PASS | Separate layers: UI (Activities), business logic (NutritionCalculator), data (Repository interfaces + Sheet implementations) |
| TDD | ✅ PASS | Tests written first per constitution; test files exist for all models, repositories, and services |

## Project Structure

### Documentation (this feature)

```text
specs/001-nutrition-tracker/
├── plan.md              # This file
├── research.md          # Phase 0 output (N/A — no unknowns for incremental feature)
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/           # Phase 1 output
│   └── google-sheets-contract.md
└── tasks.md             # Phase 2 output (/speckit.tasks command)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── ui/
│   ├── DashboardActivity.java       # Launcher, daily totals, date picker, navigation
│   ├── MainActivity.java            # Search screen
│   ├── FoodDetailActivity.java      # Serving adjustment, meal selection, insert
│   ├── AddFoodToListActivity.java   # NEW: Add food to List tab
│   └── SettingsActivity.java        # Spreadsheet ID config
├── adapter/
│   └── FoodSearchAdapter.java       # RecyclerView adapter with filtering
├── model/
│   ├── Food.java                    # Food entity
│   ├── FoodEntry.java               # Entry to write to sheet
│   ├── MealCategory.java            # Enum: 6 meal slots
│   ├── NutritionPreview.java        # Calculated preview values
│   └── DailyTotals.java            # Dashboard totals
├── service/
│   └── NutritionCalculator.java     # Serving × nutrition calculation
├── repository/
│   ├── FoodRepository.java          # Interface
│   ├── SheetsFoodRepository.java    # Sheets API implementation
│   ├── EntryRepository.java         # Interface
│   └── SheetsEntryRepository.java   # Sheets API implementation (+ add food to list)
└── util/
    └── FoodListCache.java           # SharedPreferences cache

app/src/main/res/layout/
├── activity_dashboard.xml
├── activity_main.xml
├── activity_food_detail.xml
├── activity_add_food_to_list.xml    # NEW: paired rows (Fat+SatFat, Fiber+NetCarbs, Sugar+Cholesterol, Sodium+Potassium)
├── activity_settings.xml
├── activity_sign_in.xml
└── item_food.xml

app/src/test/java/com/nutritrack/app/
├── model/
│   ├── FoodTest.java
│   ├── MealCategoryTest.java
│   └── DailyTotalsTest.java
├── repository/
│   ├── SheetsFoodRepositoryTest.java
│   ├── SheetsEntryRepositoryTest.java
│   └── DailyTotalsRepositoryTest.java
├── service/
│   └── NutritionCalculatorTest.java
├── adapter/
│   └── FoodSearchAdapterTest.java
└── util/
    └── FoodListCacheTest.java

app/src/androidTest/java/com/nutritrack/app/ui/
├── MainActivityTest.java
├── FoodDetailActivityTest.java
├── FoodDetailActivityInsertTest.java
├── DashboardActivityTest.java
└── AddFoodToListActivityTest.java   # NEW
```

**Structure Decision**: Existing Android project structure with standard package organization. New feature adds one Activity (`AddFoodToListActivity`), one layout, and extends the existing repository layer.
