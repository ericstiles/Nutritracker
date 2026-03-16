# Implementation Plan: Nutrition Tracker

**Branch**: `001-nutrition-tracker` | **Date**: 2026-03-15 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/001-nutrition-tracker/spec.md`

## Summary

Android nutrition tracking app with Google Sheets backend. Users search foods, adjust servings, view nutrition previews, categorize meals, and insert entries to daily tabs. Includes dashboard with daily totals, date selection, adding new foods to the List tab, and OCR scanning of nutrition labels via ML Kit Text Recognition (on-device) to pre-fill the Add Food form.

## Technical Context

**Language/Version**: Java 8 language features (Android), Java 11 build tooling
**Primary Dependencies**: Google API Client for Android, Google Sheets API v4, Play Services Auth, Material Design Components, RecyclerView, Gson, ML Kit Text Recognition (on-device)
**Storage**: Google Sheets (remote), SharedPreferences (local cache)
**Testing**: JUnit (unit), Espresso (UI), Mockito (isolation)
**Target Platform**: Android (minSdk determined by ML Kit requirements — API 21+)
**Project Type**: mobile-app
**Performance Goals**: OCR processing < 5 seconds, search filtering < 1 second, insert < 3 seconds
**Constraints**: On-device OCR (no network required for text recognition), single-user app
**Scale/Scope**: Single user, ~500 food items, 6 meal categories per day

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Evidence |
|-----------|--------|----------|
| **BDD** — Features begin with Given/When/Then scenarios | PASS | US1-US7 all have acceptance scenarios in spec.md |
| **SOLID — Single Responsibility** | PASS | UI (Activities), business logic (models), data access (repositories) in separate layers |
| **SOLID — Open/Closed** | PASS | EntryRepository interface allows new implementations; NutritionLabelParser can be extended for new label formats |
| **SOLID — Dependency Inversion** | PASS | Activities depend on EntryRepository interface, not SheetsEntryRepository directly |
| **TDD** — Tests written before implementation | PASS | Task ordering enforces test-first for each feature |
| **Complexity justified (YAGNI)** | PASS | ML Kit bundled model is simplest OCR approach; no custom ML pipeline |

All gates pass. Proceeding.

## Project Structure

### Documentation (this feature)

```text
specs/001-nutrition-tracker/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/           # Phase 1 output
└── tasks.md             # Phase 2 output
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── ui/
│   ├── DashboardActivity.java       # Main screen: daily totals, date picker, navigation
│   ├── MainActivity.java            # Search screen: food search + selection
│   ├── FoodDetailActivity.java      # Food detail: servings, nutrition preview, insert
│   ├── AddFoodToListActivity.java   # Add food: manual entry + OCR scan
│   ├── ScanLabelActivity.java       # NEW: Camera/gallery image capture + OCR processing overlay
│   └── SettingsActivity.java        # Settings: spreadsheet ID configuration
├── adapter/
│   └── FoodAdapter.java             # RecyclerView adapter for food search results
├── model/
│   ├── Food.java                    # Food item from List tab
│   ├── FoodEntry.java               # Entry written to daily tab
│   ├── DailyTotals.java             # Dashboard totals (Calories, Fat Cal, Protein, Fiber)
│   ├── NewFoodListEntry.java        # New food for List tab (16 columns)
│   └── NutritionLabelData.java      # NEW: Parsed OCR results container
├── repository/
│   ├── EntryRepository.java         # Interface for sheet operations
│   ├── SheetsEntryRepository.java   # Google Sheets implementation
│   └── SheetsFoodRepository.java    # Food list read/cache
├── service/
│   └── NutritionLabelParser.java    # NEW: Parses OCR text into NutritionLabelData
└── util/

app/src/main/res/layout/
├── activity_dashboard.xml
├── activity_main.xml
├── activity_food_detail.xml
├── activity_add_food_to_list.xml    # Updated: + Scan Label button
├── activity_scan_label.xml          # NEW: Image preview + spinner overlay
├── activity_settings.xml
├── activity_sign_in.xml
└── item_food.xml

app/src/main/res/xml/
└── file_paths.xml                   # NEW: FileProvider paths for camera capture

app/src/test/java/com/nutritrack/app/
├── model/
│   ├── NewFoodListEntryTest.java
│   └── NutritionLabelDataTest.java  # NEW
├── service/
│   └── NutritionLabelParserTest.java # NEW: Parse standard US nutrition labels
└── repository/
    └── SheetsEntryRepositoryTest.java
```

**Structure Decision**: Existing Android project structure with standard package organization. US7 adds one Activity (`ScanLabelActivity`), one model (`NutritionLabelData`), one service (`NutritionLabelParser`), and one layout. The parser is a separate service class (Single Responsibility) to keep OCR text parsing logic isolated from UI and data access layers.

## Complexity Tracking

No violations to justify. ML Kit bundled model is the simplest on-device OCR solution.
