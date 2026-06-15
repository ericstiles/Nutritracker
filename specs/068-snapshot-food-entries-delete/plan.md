# Implementation Plan: Snapshot Nutrition on Log & Enable Food List Deletion

**Branch**: `068-snapshot-food-entries-delete` | **Date**: 2026-06-14 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/068-snapshot-food-entries-delete/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/plan-template.md` for the execution workflow.

## Summary

Snapshot each food's per-serving nutrition values (12 nutrients) onto
`food_entries` at log time via a `V6` migration with a one-time backfill,
making meal entries self-contained and independent of `food_list`. This
unlocks true hard deletion of food list items: remove the local SQLite row,
publish a `FOOD_LIST_ITEM` delete `ChangeEvent`, and delete the corresponding
`List` tab row in Google Sheets — performed in that order (Sheets → PubSub →
local) so a failure of either remote step leaves the local row untouched,
giving all-or-nothing semantics (FR-015) without needing transactional
rollback. Recipe ingredients gain a snapshotted `ingredient_name` so deleted
ingredients render as `"<Name> (deleted)"`. Google Sheets per-date entry rows
gain literal (non-formula) nutrition columns per [[contracts/sheets-entry-row.md]].

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK built-in SQLite (`SQLiteOpenHelper`,
`MigrationRunner`/`MigrationRegistry` — existing), Google Sheets API v4
(existing `SheetsEntryRepository`/`SheetsFoodRepository`), existing PubSub
`ChangeNotificationPort`/`PubSubPublisherAdapter`/`FoodListSyncService` — no
new third-party dependencies
**Storage**: SQLite (`food_entries` gains 12 nutrition columns,
`recipe_ingredients` gains `ingredient_name`, via `V6` migration with backfill);
Google Sheets remote (`List` tab row deletion — existing; per-date tab entry
rows gain literal nutrition columns)
**Testing**: JUnit 4.13.2, Mockito 5.8.0, Espresso 3.7.0 (existing)
**Target Platform**: Android (existing min/target SDK, unchanged)
**Project Type**: mobile-app (single Android app module)
**Performance Goals**: No new performance targets — snapshot read/write adds
O(1) columns to existing per-row operations; totals queries remain single
aggregate `SUM` queries (no additional joins vs. today)
**Constraints**: All-or-nothing deletion (FR-015) requires connectivity —
deletion is unavailable offline (documented edge case, not a regression since
deletion did not exist before); migration must run inside existing
`MigrationRunner`/`MigrationRegistry` framework with `DB_VERSION` incremented
from 5 to 6
**Scale/Scope**: Single-user local database, typically hundreds to low
thousands of `food_entries` rows and tens of `food_list`/`recipe_ingredients`
rows — backfill UPDATEs run once at upgrade time, no batching/pagination needed

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|---|---|---|
| I. BDD (Given/When/Then specs) | PASS | spec.md has 3 user stories, each with Given/When/Then acceptance scenarios (US1 x3, US2 x3, US3 x2) plus 5 edge cases. |
| II. SOLID — Single Responsibility | PASS | Snapshot columns live on `FoodEntryDao`/`food_entries` (entries stay table-scoped, no dependency on `FoodListDao`); recipe name snapshot lives on `RecipeDao`/`recipe_ingredients`. `FoodListSyncService` continues to own delete orchestration (local/Sheets/PubSub), unchanged responsibility, only reordered. |
| II. SOLID — Open/Closed | PASS | `FoodEntryDao.insert`/`RecipeDao.insertIngredient` gain parameters (additive); `LocalDeleter`/`SheetsDeleter`/`ChangeNotificationPort` interfaces (from 058/059/062) are reused unchanged — no interface redesign. |
| II. SOLID — Dependency Inversion | PASS | Callers (manual log, recipe log, sync) already hold the `Food` object and pass snapshot values down; DAOs remain independent of each other (no new cross-DAO dependency introduced). |
| III. TDD | PASS (planning gate) | Migration, DAO signature changes, totals recompute, and reordered `deleteFoodItem` are all unit-testable with existing JUnit/Mockito/in-memory-SQLite patterns (046). Tasks phase will define RED tests first per `tasks-template.md`. |

No violations — Complexity Tracking table left empty.

## Project Structure

### Documentation (this feature)

```text
specs/[###-feature]/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/           # Phase 1 output (/speckit.plan command)
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── db/
│   ├── FoodEntryDao.java            # insert() gains 12 nutrition params; getDailyTotals/getWeeklyTotals rewritten
│   ├── RecipeDao.java               # insertIngredient() gains ingredientName; getIngredients() LEFT JOIN + deleted flag
│   ├── FoodListDao.java             # deleteByName/deleteFoodListItem (existing, unchanged)
│   ├── NutriTrackDatabase.java      # DB_VERSION 5 → 6
│   └── migrations/
│       ├── MigrationRegistry.java   # register V6
│       └── V6FoodEntryNutritionSnapshot.java  # new: ALTER TABLE + backfill
├── model/
│   ├── Food.java                    # gains totalFat/satFat/carbohydrates/sugar/cholesterol/sodium/potassium getters
│   ├── FoodEntry.java                # gains 12 per-serving nutrition fields
│   └── RecipeIngredient.java        # gains ingredientName/deleted; food becomes nullable
├── repository/
│   ├── SheetsEntryRepository.java   # insertEntry/update/move paths write literal nutrition columns
│   └── SheetsFoodRepository.java    # deleteFoodFromList (existing, unchanged)
├── service/
│   └── FoodListSyncService.java     # deleteFoodItem reordered: sheets → pubsub → local (FR-015)
├── pubsub/
│   └── ChangeEntityType.java         # FOOD_LIST_ITEM (existing, unchanged)
└── ui/
    └── managefoodlist/               # delete action + confirmation dialog (066/065 screen)

app/src/test/java/com/nutritrack/app/
├── db/                                # FoodEntryDao, RecipeDao, V6 migration unit tests
├── service/                           # FoodListSyncService.deleteFoodItem reordering tests
└── repository/                        # SheetsEntryRepository literal-column tests (mocked Sheets)

app/src/androidTest/java/com/nutritrack/app/
├── db/                                # V6 migration integration test (in-memory SQLite, 046 pattern)
└── ui/                                # Manage Food List delete + confirmation dialog Espresso test
```

**Structure Decision**: Single Android app module (existing `app/` Gradle
module) — this feature touches the `db`, `model`, `repository`, `service`, and
`ui` packages already established by prior features (035, 044, 048, 058, 062,
066). No new modules or directories are introduced.

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| [e.g., 4th project] | [current need] | [why 3 projects insufficient] |
| [e.g., Repository pattern] | [specific problem] | [why direct DB access insufficient] |
