# Implementation Plan: Meal Detail Nutrition Fix

**Branch**: `010-fix-meal-nutrition` | **Date**: 2026-03-20 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/010-fix-meal-nutrition/spec.md`

## Summary

Two bugs on the Meal Detail page caused the nutrition summary card to always show zero and per-entry nutrition to be hidden. Root cause: the food list was loaded from a potentially stale local cache rather than refreshed from the data source on each page open. The fix is a one-line change in `MealDetailActivity.loadEntriesAndTotals()` — unconditionally call `refreshFoodList()` before computing totals, matching the behavior already used by the food search screen (`MainActivity`).

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Material Design Components, Google Sheets API v4, RecyclerView, Gson
**Storage**: Google Sheets (remote — food list + daily entries), SharedPreferences (food list cache via `FoodListCache`)
**Testing**: JUnit 4 (unit), Espresso (instrumented UI), Mockito (unit isolation)
**Target Platform**: Android (existing NutriTrack app)
**Project Type**: Android mobile app
**Performance Goals**: Meal Detail page fully loaded within 3 seconds on a typical network connection (same as 009 SC-001)
**Constraints**: Food list refresh is a network call; loading indicator already covers this. No schema changes required.
**Scale/Scope**: Single activity fix — one method in `MealDetailActivity.java`

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| **BDD** — spec has Given/When/Then scenarios | ✅ PASS | spec.md US1 and US2 both have acceptance scenarios |
| **SOLID — Single Responsibility** | ✅ PASS | Change is confined to data-loading logic in `MealDetailActivity`; no cross-cutting changes |
| **TDD** — Red-Green-Refactor | ✅ PASS | New unit test for the always-refresh behavior required before implementation (see tasks.md) |
| **Open/Closed** | ✅ PASS | No existing interfaces or classes are modified beyond the loading method |
| **Conventional commits** | ✅ PASS | Already committed as `fix: meal detail nutrition...` |

No gate violations. No complexity justification required.

## Project Structure

### Documentation (this feature)

```text
specs/010-fix-meal-nutrition/
├── plan.md              ← this file
├── research.md          ← Phase 0 output
├── data-model.md        ← Phase 1 output (no new entities; documents unchanged entities)
├── quickstart.md        ← Phase 1 output
└── tasks.md             ← Phase 2 output (/speckit.tasks command)
```

### Source Code (affected files only)

```text
app/src/main/java/com/nutritrack/app/ui/
└── MealDetailActivity.java          ← loadEntriesAndTotals() changed

app/src/test/java/com/nutritrack/app/ui/
└── MealDetailActivityLoadTest.java  ← new unit tests (TDD)

app/src/main/java/com/nutritrack/app/adapter/
└── MealDetailEntryAdapter.java      ← already exists (no changes)

app/src/main/java/com/nutritrack/app/service/
└── MealTotalsService.java           ← already exists (no changes)
```

**Structure Decision**: Single Android project. Change is limited to one existing activity method and one new test file.
