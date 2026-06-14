# Implementation Plan: Delete Food Item from List

**Branch**: `064-delete-food-item` | **Date**: 2026-06-13 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/064-delete-food-item/spec.md`

## Summary

Replace the Dashboard "Add to List" button with a "Manage Food List" button that opens a new `ManageFoodListActivity`. The screen shows all food items alphabetically with swipe-left-to-delete on non-recipe items. Deletion removes the item locally (SQLite `food_list`), from Google Sheets ("List" tab via `DeleteDimensionRequest` batchUpdate), and publishes a Pub/Sub change notification. Remote and publish failures are silent.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: `google-api-services-sheets:v4-rev20240319-2.0.0` (existing) — `DeleteDimensionRequest`, `DimensionRange` confirmed present; `ItemTouchHelper` from AndroidX RecyclerView (existing); `AlertDialog` from AndroidX AppCompat (existing)
**Storage**: SQLite `food_list` table (existing, no schema change); `FoodListCache` SharedPreferences (existing)
**Testing**: JUnit 4, Mockito (existing)
**Target Platform**: Android
**Performance Goals**: Local deletion < 100ms; full delete flow (local + Sheets + publish) completes within existing background thread timeout
**Constraints**: Local deletion must always succeed regardless of network state; Sheets and publish failures are silent; recipe items must not be swipeable
**Scale/Scope**: 3 new files, 7 modified files; no schema changes; no new dependencies

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| BDD scenarios written first | ✅ Pass | spec.md has Given/When/Then for delete, cancel, silent failure, and recipe exclusion |
| SOLID compliance | ✅ Pass | Delete logic in `FoodListSyncService` (SRP); `SheetsFoodRepository` owns Sheets ops; UI in `ManageFoodListActivity` |
| TDD approach | ✅ Pass | Tests written before implementation per tasks.md |
| Single Responsibility | ✅ Pass | New screen owns UI only; service owns orchestration; DAO/repo own storage |
| No new dependencies | ✅ Pass | `DeleteDimensionRequest` in existing Sheets dep; `ItemTouchHelper` in existing RecyclerView dep |

**Post-design re-check**: All gates pass. `isRecipe` field added to `Food` model is minimal and backward-compatible (default `false`). No new packages or modules introduced.

## Project Structure

### Documentation (this feature)

```text
specs/064-delete-food-item/
├── plan.md              # This file
├── spec.md              # Feature specification
├── research.md          # Phase 0 decisions
├── data-model.md        # Phase 1 entities and modified classes
├── quickstart.md        # Phase 1 integration scenarios
├── checklists/
│   └── requirements.md  # Spec quality checklist (all pass)
└── tasks.md             # Phase 2 output (/speckit.tasks)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── model/
│   └── Food.java                          # MODIFIED — add isRecipe field
├── db/
│   └── FoodListDao.java                   # MODIFIED — deleteByName(); isRecipe in cursorToFood()
├── repository/
│   └── SheetsFoodRepository.java          # MODIFIED — deleteFoodFromList()
├── service/
│   └── FoodListSyncService.java           # MODIFIED — deleteFoodItem() + LocalDeleter/SheetsDeleter interfaces
└── ui/
    ├── DashboardActivity.java             # MODIFIED — remap btnAddToList to ManageFoodListActivity
    └── ManageFoodListActivity.java        # NEW

app/src/main/res/
├── layout/
│   ├── activity_manage_food_list.xml      # NEW
│   └── item_manage_food_list.xml          # NEW
└── values/
    └── strings.xml                        # MODIFIED — button label + delete dialog strings

app/src/main/AndroidManifest.xml           # MODIFIED — register ManageFoodListActivity

app/src/test/java/com/nutritrack/app/
├── repository/
│   └── SheetsFoodRepositoryTest.java      # MODIFIED — add deleteFoodFromList tests
└── service/
    └── FoodListSyncServiceTest.java       # MODIFIED — add deleteFoodItem tests
```

**Structure Decision**: All changes in existing packages. No new packages. `ManageFoodListActivity` joins existing `ui/` package. Adapter is an inner class of the activity to keep related code co-located.

## Complexity Tracking

> No Constitution Check violations. Section left intentionally minimal.

Minimal change: `isRecipe` field on `Food` is backward-compatible (default `false`). `deleteFoodFromList` parallels the existing `sortFoodListByName` pattern. `ManageFoodListActivity` follows the existing Activity pattern in the `ui/` package.
