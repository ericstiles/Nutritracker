# Implementation Plan: Show Common Choices in Search Bar

**Branch**: `032-common-search-choices` | **Date**: 2026-04-23 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/032-common-search-choices/spec.md`

## Summary

Add a horizontal row of hardcoded, meal-context-aware suggestion buttons to the food search screen (`MainActivity`). When the search field is empty and a meal category is active, the suggestions area is visible. Tapping a suggestion resolves the food by name from the in-memory food list and calls the existing `onFoodSelected()` flow. The suggestions area hides when the user types and reappears when the field is cleared. A new `MealSuggestions` service class owns the hardcoded category→food-name mapping.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK, Material Design Components (existing)
**Storage**: N/A — suggestions are hardcoded; no new persistence
**Testing**: JUnit 4 (unit), Espresso (UI integration)
**Target Platform**: Android
**Project Type**: Mobile app
**Performance Goals**: Suggestions visible within 0.5 seconds of screen open (SC-002); filtering is in-memory, sub-millisecond
**Constraints**: No new library dependencies; must not affect search behavior when typing
**Scale/Scope**: Single screen modification + one new service class

## Constitution Check

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD — Given/When/Then scenarios in spec | PASS | 4 scenarios in US1, 3 in US2 |
| SOLID — SRP | PASS | `MealSuggestions` owns suggestion data; `MainActivity` owns UI wiring only |
| SOLID — OCP | PASS | Adding suggestions via new class; existing search flow unchanged |
| SOLID — DIP | PASS | `MainActivity` depends on `MealSuggestions` interface, not hardcoded logic inline |
| TDD — Red/Green/Refactor | REQUIRED | Tests written before implementation per constitution |
| Conventional commits | REQUIRED | All commits via pre-commit-scripts |
| YAGNI | PASS | No new library, no Fragment, no new Activity |

## Project Structure

### Documentation (this feature)

```text
specs/032-common-search-choices/
├── plan.md              ← this file
├── research.md          ← Phase 0 output
├── data-model.md        ← Phase 1 output
├── quickstart.md        ← Phase 1 output
└── tasks.md             ← Phase 2 output (/speckit.tasks)
```

### Source Code

```text
app/src/main/java/com/nutritrack/app/
├── service/
│   └── MealSuggestions.java          [NEW] hardcoded category→food-name map
└── ui/
    └── MainActivity.java             [MODIFY] add suggestions show/hide logic

app/src/main/res/layout/
└── activity_main.xml                 [MODIFY] add HorizontalScrollView suggestions row

app/src/main/res/values/
└── strings.xml                       [MODIFY] any new strings (minimal)

app/src/test/java/com/nutritrack/app/
├── service/
│   └── MealSuggestionsTest.java      [NEW] unit tests for MealSuggestions
└── ui/
    └── MainActivitySuggestionsTest.java  [NEW] unit tests for suggestion visibility logic
```

## Phase 0: Research

Complete. See [research.md](research.md).

Key decisions:
1. Hardcoded `MealSuggestions` service class (per clarification)
2. Tap-time lookup against in-memory food list
3. `HorizontalScrollView` + `LinearLayout` of `Button` views
4. Suggestion filtering at display time to exclude missing foods
5. Integrated directly in `MainActivity` — no new screen

## Phase 1: Design & Contracts

### Layer Diagram

```
MainActivity (UI layer)
    │  reads suggestions from
    ▼
MealSuggestions (service layer)
    │  returns List<String> food names
    │
    │  MainActivity resolves Food at tap-time via
    ▼
SheetsFoodRepository → FoodListCache (existing)
    │
    ▼
onFoodSelected(food) → FoodDetailActivity (existing flow, unchanged)
```

### MealSuggestions Contract

```java
package com.nutritrack.app.service;

public class MealSuggestions {
    // Returns ordered suggestion food names for the given category.
    // Returns empty list if category is null or has no configured suggestions.
    public static List<String> getSuggestionsForCategory(MealCategory category);
}
```

### MainActivity Changes

- On `onCreate`: parse `meal_category` extra → `MealCategory`; load suggestions; build chip row
- On `TextWatcher.onTextChanged`: if query empty → show suggestions row; else hide
- On `onResume`: suggestions row restored (search clears, so empty → visible)
- Suggestion tap handler: find `Food` in current food list by name (case-insensitive); if found → `onFoodSelected(food)`; if not found → no-op

### activity_main.xml Changes

Insert between `editSearch` and `textNoResults`:

```xml
<HorizontalScrollView
    android:id="@+id/scrollSuggestions"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:visibility="gone"
    android:layout_marginBottom="8dp">
    <LinearLayout
        android:id="@+id/layoutSuggestions"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:padding="4dp" />
</HorizontalScrollView>
```

Buttons are added programmatically in `MainActivity.buildSuggestionRow()`.

## Complexity Tracking

No constitution violations. No complexity justification required.
