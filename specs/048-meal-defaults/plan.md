# Implementation Plan: Configurable Meal Quick Picks

**Branch**: `048-meal-defaults` | **Date**: 2026-06-07 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/048-meal-defaults/spec.md`

## Summary

Replace the hardcoded `MealSuggestions.java` per-meal suggestion chips with user-configurable quick picks stored in a new `meal_quick_picks` SQLite table. Users mark food list items as quick picks per meal slot via `FoodDetailActivity`. `MainActivity` reads quick picks from the new DAO instead of the hardcoded map. A new `ManageQuickPicksActivity` (linked from Settings) shows all quick picks grouped by meal slot with removal support.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK built-in SQLite (`SQLiteOpenHelper`, `SQLiteDatabase`) — no new external dependencies
**Storage**: Plain SQLite via existing `MigrationRunner` / `MigrationRegistry` infrastructure; new `meal_quick_picks` table added by V4 migration
**Testing**: JUnit 4 + Robolectric (unit/DAO tests); Espresso (UI tests if device available)
**Target Platform**: Android, minSdk 26
**Project Type**: Mobile app (Android)
**Performance Goals**: Quick pick lookup must complete before `buildSuggestionRow()` renders — sub-10ms (single small table, indexed by meal_category)
**Constraints**: No network calls; offline-only; DB migration must be backward-compatible (new table, no column changes to existing tables)
**Scale/Scope**: Single user; expected ≤ 20 quick picks total across all meal slots

## Constitution Check

| Gate | Status | Notes |
|------|--------|-------|
| BDD scenarios defined | ✅ PASS | 3 user stories with Given/When/Then in spec.md |
| Each story independently testable | ✅ PASS | US1 (DAO + toggle UI), US2 (MainActivity chip row), US3 (management screen) each stand alone |
| SOLID: Single Responsibility | ✅ PASS | `MealQuickPickDao` handles only quick pick persistence; `MainActivity` handles only display; new activity handles only management |
| SOLID: Dependency Inversion | ✅ PASS | `MainActivity` will depend on a `QuickPickRepository` interface, not the DAO directly |
| TDD required | ✅ PASS | DAO tests written before implementation |
| Conventional commits | ✅ PASS | Enforced by pre-commit scripts |
| Complexity justified | ✅ PASS | New table + DAO is the minimal persistent solution; no ORM or extra abstraction added beyond what already exists in the project |

## Project Structure

### Documentation (this feature)

```text
specs/048-meal-defaults/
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
│   ├── MealQuickPickDao.java              [NEW] CRUD for meal_quick_picks table
│   ├── FoodListDao.java                   [MODIFY] cascade-delete quick picks on food delete
│   ├── MigrationRegistry.java             [MODIFY] add V4MealQuickPicks
│   ├── NutriTrackDatabase.java            [MODIFY] DB_VERSION 3 → 4
│   └── migrations/
│       └── V4MealQuickPicks.java          [NEW] CREATE TABLE meal_quick_picks
├── repository/
│   ├── QuickPickRepository.java           [NEW] interface (getForMeal, set, remove, removeAllForFood, getAll)
│   └── SqliteQuickPickRepository.java     [NEW] SQLite implementation
├── service/
│   └── MealSuggestions.java              [DELETE] replaced by SqliteQuickPickRepository
└── ui/
    ├── MainActivity.java                  [MODIFY] read from QuickPickRepository instead of MealSuggestions
    ├── FoodDetailActivity.java            [MODIFY] add quick pick toggle chip group
    ├── ManageQuickPicksActivity.java      [NEW] view/remove all quick picks grouped by meal slot
    └── SettingsActivity.java             [MODIFY] add "Manage Quick Picks" row

app/src/main/res/
├── layout/
│   ├── activity_food_detail.xml           [MODIFY] add quick pick toggle section
│   └── activity_manage_quick_picks.xml    [NEW]
└── values/
    └── strings.xml                        [MODIFY] add quick pick string resources

app/src/main/AndroidManifest.xml           [MODIFY] register ManageQuickPicksActivity

app/src/test/java/com/nutritrack/app/db/
└── MealQuickPickDaoTest.java              [NEW] unit tests for all DAO methods
```

**Structure Decision**: Android single-project structure (existing). New code follows existing layer conventions: `db/` for DAO + migration, `repository/` for the interface+implementation, `ui/` for Activities, `res/layout/` for XML layouts.

## Complexity Tracking

No constitution violations. All additions are minimal and follow existing patterns.
