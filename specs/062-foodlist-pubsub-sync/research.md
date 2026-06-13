# Research: Food List Pub/Sub Real-Time Sync

**Feature**: 062-foodlist-pubsub-sync
**Date**: 2026-06-13

## Decision 1: Existing infrastructure — what's already in place

**Decision**: Most of the infrastructure needed by this feature already exists. The plan focuses on fixing gaps and replacing the per-item handler with a full-list Sheets-fetch pattern.

**What exists:**
| Component | Location | Status |
|-----------|----------|--------|
| `ChangeEntityType.FOOD_LIST_ITEM` | `pubsub/ChangeEntityType.java` | ✅ in enum |
| `ChangeEventRouter` — routes `FOOD_LIST_ITEM` to handler | `pubsub/ChangeEventRouter.java` | ✅ wired |
| `FoodListSyncService.addFoodItem()` | `service/FoodListSyncService.java` | ✅ exists (needs fixes) |
| `AddFoodToListActivity` using sync service | `ui/AddFoodToListActivity.java` | ✅ wired |
| `FoodListChangeHandler` | `handler/FoodListChangeHandler.java` | ⚠️ wrong pattern |
| `SheetsFoodRepository.getFoodList()` | `repository/SheetsFoodRepository.java` | ✅ fetches full list |
| `FoodListCache.save()` / `load()` | `util/FoodListCache.java` | ✅ SharedPreferences cache |
| `ACTION_FOOD_LIST_ITEM_CHANGED` broadcast | `handler/FoodListChangeHandler.java` | ✅ broadcast exists |

**What doesn't exist yet:**
- `RemoteFoodListSyncPort` interface
- `SheetsFoodListSyncAdapter` (fetch full list → replace SQLite + FoodListCache)
- `isPubSubEnabled` guard on food list publish

---

## Decision 2: Receive-side pattern — per-item insert vs. full-list fetch-and-replace

**Decision**: Replace `FoodListChangeHandler`'s per-item DAO insert with a full Sheets fetch using a `RemoteFoodListSyncPort` / `SheetsFoodListSyncAdapter` pair, mirroring the `RemoteMealSyncPort` / `SheetsMealSyncAdapter` pattern from feature 060.

**Rationale**:
- The current `FoodListChangeHandler` reconstructs one food item from the notification payload and inserts it. This is fragile (payload may omit fields) and diverges from the spec requirement to "fetch the updated food list from Google Sheets and replace the local food list cache."
- Fetching the full list from Sheets after notification arrival guarantees the local state exactly mirrors the cloud source of truth, even if multiple changes arrived between poll cycles.
- The `SheetsMealSyncAdapter` pattern (inject a port, call a single sync method) is already proven in this codebase.

**What the adapter does**:
1. Call `SheetsFoodRepository.getFoodList()` to fetch all items from the Sheets "List" tab.
2. Convert `Food` objects to `NewFoodListEntry` format.
3. Replace all rows in the local `food_list` SQLite table via `FoodListDao`.
4. Update `FoodListCache` (SharedPreferences) with the new list.
5. Broadcast `ACTION_FOOD_LIST_ITEM_CHANGED` so `MainActivity` and other screens refresh.

**Alternatives considered**:
- Keep per-item insert from payload — rejected: payload carries only the added item's fields; doesn't handle remote edits or deletes.
- Merge payload into local cache — rejected: requires conflict resolution logic; Sheets remains authoritative.

---

## Decision 3: Publish order — local save → Sheets write → publish

**Decision**: Change `FoodListSyncService.addFoodItem()` to write to Sheets BEFORE publishing. New order: (1) local save, (2) Sheets write, (3) publish notification.

**Rationale**: The receiver fetches the full food list from Sheets immediately after receiving the notification. If Sheets hasn't been updated yet when the notification arrives, the receiver would fetch stale data. Writing to Sheets first ensures the authoritative source is ready before any receiver polls it.

**Current (incorrect) order**: local save → publish → Sheets write  
The existing `FoodListSyncServiceTest.addFoodItem_publishesBeforeSheetsWrite()` test explicitly validates the wrong order — this test must be updated to validate the new correct order.

**Alternatives considered**:
- Keep current order — rejected: races between publish and Sheets write cause receivers to fetch stale list.
- Two-phase: write Sheets, wait, then publish — unnecessary; the Sheets write is synchronous; publishing immediately after is safe.

---

## Decision 4: Publish failure handling — silent log, continue

**Decision**: Wrap the publish call in try/catch in `FoodListSyncService.addFoodItem()`. A `PublishException` is caught and logged; the Sheets write still completes. The caller (`AddFoodToListActivity`) does NOT show a toast for publish failures.

**Rationale**: FR-009 states "All publish and fetch failures MUST be logged silently; no user-facing error message is shown for background sync failures." The current behavior shows a toast ("Sync failed — could not notify other apps") which violates this requirement. The local save and Sheets write should succeed regardless of pub/sub availability.

**Impact on existing tests**: `FoodListSyncServiceTest.addFoodItem_skipsSheetsWriteWhenPublishFails()` currently tests that Sheets write is skipped on publish failure. This test must be updated: Sheets write MUST continue even when publish fails.

**Alternatives considered**:
- Keep publish exception propagating — rejected: violates FR-009; pub/sub unavailability shouldn't block the user's save operation.

---

## Decision 5: isPubSubEnabled guard placement

**Decision**: Add `if (!SettingsActivity.isPubSubEnabled(context)) return;` guard in `FoodListSyncService.addFoodItem()` before the publish call (but after the Sheets write). The local save and Sheets write always complete; only the pub/sub publish is suppressed by the toggle.

**Rationale**: FR-008 states "The real-time sync toggle MUST suppress FOOD_LIST publish calls when set to Off." The toggle controls real-time notification only, not the underlying data persistence. This mirrors the guard pattern used in `FoodDetailActivity.publishMealChange()` and siblings.

**Note**: The `context` is already accessible in `AddFoodToListActivity`, which constructs `FoodListSyncService`. The guard can be placed in `AddFoodToListActivity` (before calling `syncService.addFoodItem()`) or inside `FoodListSyncService`. Placing it inside `FoodListSyncService` makes it testable and keeps the activity thin.

---

## Decision 6: Scope — add only; edit/delete are out of scope

**Decision**: This feature covers food list **add** operations only. Edit and delete are excluded.

**Rationale**: The app currently has no UI for editing or deleting individual food list items (the `deleteFoodListItem` DAO method is only called from `RecipeRepository` for recipe ingredient removal). Building edit/delete UI is a separate feature. The core sync value (cross-device food list propagation) is fully delivered by the add path alone.

**Scope of "add" publish changes**: `AddFoodToListActivity` is the sole call site.
**Scope of "receive" changes**: `FoodListChangeHandler` (any `FOOD_LIST_ITEM` notification triggers a full Sheets fetch, regardless of what kind of change it represents).

---

## Existing Infrastructure (no changes needed)

| Component | Role |
|-----------|------|
| `ChangeEntityType.FOOD_LIST_ITEM` | Entity type enum value — no change |
| `ChangeEventRouter.route()` | Already dispatches to `foodListHandler` — no change |
| `SheetsFoodRepository.getFoodList()` | Full list fetch from Sheets "List" tab — used by adapter |
| `FoodListCache.save()` | Saves food list to SharedPreferences — used by adapter |
| `ACTION_FOOD_LIST_ITEM_CHANGED` broadcast | Already consumed by `MainActivity` for refresh — no change |
| `InstallationIdProvider` | Self-origination ID — already used in `AddFoodToListActivity` |
