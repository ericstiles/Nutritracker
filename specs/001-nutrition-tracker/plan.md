# Implementation Plan: Nutrition Tracker

**Branch**: `001-nutrition-tracker` | **Date**: 2026-03-12 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/001-nutrition-tracker/spec.md`

## Summary

Android app (Java) for tracking daily nutrition intake. Users search a food list synced from a Google Sheet tab, adjust serving sizes, preview 5 nutrition fields (Calories, Fat Calories, Protein, Fiber, Carbs), select a meal category, and insert the entry (food name + serving count only) into a date-named tab in their Google Sheet. The sheet's own formulas handle all nutrition calculations.

## Technical Context

**Language/Version**: Java 11 (build tooling), Java 8 language features (Android)
**Primary Dependencies**: Google API Client for Android, Google Sheets API v4, Play Services Auth, Material Design Components, RecyclerView, Gson
**Storage**: Google Sheets (remote), SharedPreferences + Gson (local food list cache)
**Testing**: JUnit 4 (unit), Espresso (UI), Mockito (mocking)
**Target Platform**: Android API 26+ (Android 8.0+)
**Project Type**: Mobile app (Android)
**Performance Goals**: Search filtering < 100ms, nutrition preview update < 100ms, sheet insert < 3s
**Constraints**: Offline-capable for search/selection (cached food list), network required for insert
**Scale/Scope**: Single user, ~3 screens (main search, food detail, settings), ~100-500 foods

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Evidence |
|-----------|--------|----------|
| I. BDD | PASS | Spec contains Given/When/Then scenarios for all 4 user stories. Acceptance scenarios are testable and written in plain language. |
| II. SOLID | PASS | Architecture separates UI (Activities/Adapters), business logic (Services), data access (Repository), and models into distinct packages. Interfaces used for repository abstraction. |
| III. TDD | PASS | Test framework defined (JUnit + Espresso + Mockito). Tasks will follow Red-Green-Refactor cycle. Test names will describe behavior. |
| YAGNI | PASS | App writes only 2 columns. Displays only 5 nutrition fields. No offline queue, no custom foods, no multi-user. |

**Post-Design Re-check**: All gates still pass. Architecture maintains layer separation per SOLID. Data model is minimal per YAGNI.

## Project Structure

### Documentation (this feature)

```text
specs/001-nutrition-tracker/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── google-sheets-contract.md
└── tasks.md
```

### Source Code (repository root)

```text
app/
├── build.gradle
├── src/
│   ├── main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/nutritrack/app/
│   │   │   ├── ui/
│   │   │   │   ├── MainActivity.java
│   │   │   │   ├── FoodDetailActivity.java
│   │   │   │   └── SettingsActivity.java
│   │   │   ├── adapter/
│   │   │   │   └── FoodSearchAdapter.java
│   │   │   ├── model/
│   │   │   │   ├── Food.java
│   │   │   │   ├── FoodEntry.java
│   │   │   │   ├── MealCategory.java
│   │   │   │   └── NutritionPreview.java
│   │   │   ├── service/
│   │   │   │   └── NutritionCalculator.java
│   │   │   ├── repository/
│   │   │   │   ├── FoodRepository.java (interface)
│   │   │   │   ├── SheetsFoodRepository.java
│   │   │   │   ├── EntryRepository.java (interface)
│   │   │   │   └── SheetsEntryRepository.java
│   │   │   └── util/
│   │   │       └── FoodListCache.java
│   │   └── res/
│   │       ├── layout/
│   │       │   ├── activity_main.xml
│   │       │   ├── activity_food_detail.xml
│   │       │   ├── activity_settings.xml
│   │       │   └── item_food.xml
│   │       └── values/
│   │           ├── strings.xml
│   │           └── styles.xml
│   ├── test/java/com/nutritrack/app/
│   │   ├── service/
│   │   │   └── NutritionCalculatorTest.java
│   │   ├── adapter/
│   │   │   └── FoodSearchAdapterTest.java
│   │   └── repository/
│   │       └── SheetsFoodRepositoryTest.java
│   └── androidTest/java/com/nutritrack/app/
│       ├── ui/
│       │   ├── MainActivityTest.java
│       │   └── FoodDetailActivityTest.java
│       └── repository/
│           └── SheetsEntryRepositoryTest.java
└── build.gradle (project-level)
```

**Structure Decision**: Single Android module (`app/`). Package-by-layer under `com.nutritrack.app` with clear separation: `ui` (presentation), `adapter` (RecyclerView), `model` (data classes), `service` (business logic), `repository` (data access via interfaces for DI/testing), `util` (caching). This is the simplest structure that satisfies SOLID — no multi-module complexity needed for a single-user app.

## Complexity Tracking

> No constitution violations. No complexity justifications needed.
