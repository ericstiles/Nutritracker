# Implementation Plan: Per-Food Default Serving Count

**Branch**: `049-food-default-servings` | **Date**: 2026-06-07 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/049-food-default-servings/spec.md`

## Summary

Expose the existing `food_list.default_servings` column (already read and used to pre-populate the serving stepper in `FoodDetailActivity`) via a new "Default Servings" input field in the food detail screen. When the user types a valid value (≥ 0.25), it is saved immediately via a new `FoodListDao.updateDefaultServings()` method. No schema migration is required — the data layer is already complete.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK built-in SQLite (`SQLiteOpenHelper`, `SQLiteDatabase`), Material Design Components (TextInputLayout/TextInputEditText — existing) — no new external dependencies
**Storage**: `food_list.default_servings REAL` column — already exists in V1InitialSchema; no migration needed
**Testing**: JUnit 4 + Robolectric (unit/DAO tests)
**Target Platform**: Android, minSdk 26
**Project Type**: Mobile app (Android)
**Performance Goals**: DB write completes before user navigates away — sub-5ms (single column update by name, indexed)
**Constraints**: No network calls; offline-only; no schema migration required
**Scale/Scope**: Single user; one default per food item

## Constitution Check

| Gate | Status | Notes |
|------|--------|-------|
| BDD scenarios defined | ✅ PASS | 3 user stories with Given/When/Then in spec.md |
| Each story independently testable | ✅ PASS | US1 pre-population is testable independently of US2 config UI |
| SOLID: Single Responsibility | ✅ PASS | `FoodListDao` handles persistence; `FoodDetailActivity` handles UI logic |
| SOLID: Dependency Inversion | ✅ PASS | No new repository interface needed — change is minimal and self-contained |
| TDD required | ✅ PASS | DAO method tested before UI wiring |
| Conventional commits | ✅ PASS | Enforced by pre-commit scripts |
| Complexity justified | ✅ PASS | No new files beyond test; change is 3 code edits + 1 layout edit |

## Project Structure

### Documentation (this feature)

```text
specs/049-food-default-servings/
├── plan.md              ← this file
├── research.md          ← Phase 0 output
├── data-model.md        ← Phase 1 output
├── quickstart.md        ← Phase 1 output
└── tasks.md             ← Phase 2 output (/speckit.tasks)
```

### Source Code Changes

```text
app/src/main/java/com/nutritrack/app/
├── db/
│   └── FoodListDao.java                   [MODIFY] add updateDefaultServings(String, double)
└── ui/
    └── FoodDetailActivity.java            [MODIFY] add Default Servings field wiring + auto-save

app/src/main/res/layout/
└── activity_food_detail.xml               [MODIFY] add Default Servings TextInputLayout + EditText

app/src/test/java/com/nutritrack/app/db/
└── FoodListDaoTest.java                   [MODIFY] add test for updateDefaultServings
```

**No new files required. No schema migration. Total diff: ~80 lines.**

**Structure Decision**: Android single-project structure (existing). Minimal change — one new DAO method, one new layout section, one new wiring block in `FoodDetailActivity`.

## Complexity Tracking

No constitution violations. This feature is unusually simple because the data pipeline already exists. The only work is surfacing the existing column through a UI.
