# Implementation Plan: Food List Pub/Sub Real-Time Sync

**Branch**: `062-foodlist-pubsub-sync` | **Date**: 2026-06-13 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/062-foodlist-pubsub-sync/spec.md`

## Summary

Adds real-time cross-device food list sync via the existing Pub/Sub infrastructure. When a user adds a food item, the item is written to Google Sheets and a `FOOD_LIST_ITEM` notification is published. Receiving devices fetch the full food list from Sheets and replace their local cache. The feature also fixes two bugs in the existing food list sync path: (1) publish happened before Sheets write (race condition), and (2) `PublishException` surfaced a visible toast to the user (violates FR-009).

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: `SheetsFoodRepository`, `FoodListDao`, `FoodListCache`, `PubSubPublisherAdapter`, `PubSubSubscriberAdapter` — all existing; no new dependencies
**Storage**: SQLite `food_list` table (existing); `FoodListCache` SharedPreferences (existing)
**Testing**: JUnit 4, Robolectric, Mockito (existing)
**Target Platform**: Android
**Performance Goals**: Food list refresh on receive completes in background thread; no UI jank
**Constraints**: Self-originated messages already filtered by `PubSubSubscriberAdapter`; edit/delete food list items out of scope (no UI exists); manual import (Settings → "Import from Sheets") unaffected (FR-010)
**Scale/Scope**: 2 new files, 4 modified files, 3 modified test files

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| BDD scenarios written first | ✅ Pass | spec.md has Given/When/Then for US1 and US2 |
| SOLID compliance | ✅ Pass | `RemoteFoodListSyncPort` interface keeps handler decoupled from Sheets (DIP); `SheetsFoodListSyncAdapter` has single responsibility |
| TDD approach | ✅ Pass | Tests written/updated before implementation |
| Single Responsibility | ✅ Pass | Adapter fetches+replaces; handler routes+broadcasts; service saves+writes+publishes |
| No new dependencies | ✅ Pass | All libraries already on classpath |

**Post-design re-check**: All gates pass. Bug fixes (publish order, exception handling) are justified by FR-009 and correctness requirements.

## Project Structure

### Documentation (this feature)

```text
specs/062-foodlist-pubsub-sync/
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
└── pubsub/
    ├── RemoteFoodListSyncPort.java          # NEW — sync interface
    └── SheetsFoodListSyncAdapter.java       # NEW — full-list fetch adapter
└── handler/
    └── FoodListChangeHandler.java           # MODIFIED — use RemoteFoodListSyncPort
└── service/
    └── FoodListSyncService.java             # MODIFIED — reorder, silence exception, guard
└── ui/
    ├── DashboardActivity.java               # MODIFIED — inject SheetsFoodListSyncAdapter
    └── AddFoodToListActivity.java           # MODIFIED — remove PublishException toast

app/src/test/java/com/nutritrack/app/
└── pubsub/
    └── SheetsFoodListSyncAdapterTest.java   # NEW — unit tests for adapter
└── handler/
    └── FoodListChangeHandlerTest.java       # MODIFIED — update to use port mock
└── service/
    └── FoodListSyncServiceTest.java         # MODIFIED — update order + exception tests
```

**Structure Decision**: All changes in existing packages. No new packages or modules.

## Complexity Tracking

> No Constitution Check violations. Section left intentionally minimal.

Feature is deliberately minimal: leverages existing `FOOD_LIST_ITEM` infrastructure; two new files; four modified files; three updated test files. The largest change is the new `SheetsFoodListSyncAdapter` which follows the identical pattern of `SheetsMealSyncAdapter` from feature 060.
