# Data Model: Food List Pub/Sub Real-Time Sync

**Feature**: 062-foodlist-pubsub-sync
**Date**: 2026-06-13

## No Schema Changes

This feature adds no new SQLite tables, columns, or migrations. All data structures already exist.

---

## Existing Data Structures (unchanged)

### `food_list` SQLite table (existing)

The local food list table. On receive, its rows are replaced atomically by `SheetsFoodListSyncAdapter`.

| Column | Type | Notes |
|--------|------|-------|
| `id` | INTEGER PRIMARY KEY | Auto-increment |
| `name` | TEXT | Food item name |
| `calories` | REAL | Per serving |
| `protein` | REAL | Per serving |
| `fat` | REAL | Per serving |
| `carbohydrates` | REAL | Per serving |
| `net_carbs` | REAL | Per serving |
| `default_servings` | REAL | Default serving count |
| `is_recipe` | INTEGER | Boolean flag |
| *(other columns)* | | Unchanged |

### `FoodListCache` SharedPreferences key (existing)

Key: `"food_list_json"` in `"nutritrack_cache"` file.
Holds a Gson-serialised `List<Food>`. Updated by `SheetsFoodListSyncAdapter` after fetching from Sheets.

---

## New Notification Event

### `FOOD_LIST_ITEM` `ChangeEvent` (existing entity type, new send path)

The `ChangeEntityType.FOOD_LIST_ITEM` enum value already exists. The notification carries the following fields (already in use for the add path):

| Field | Type | Value |
|-------|------|-------|
| `entityId` | String | Food item name |
| `entityType` | `ChangeEntityType` | `FOOD_LIST_ITEM` |
| `changedBy` | String | Installation ID (for self-origination filter) |
| `timestamp` | `Instant` | Time of change |
| `changedFields` | `Map<String, Object>` | Food attributes (name, calories, protein, …) |

**Note**: The receiver does not read `changedFields` to reconstruct the item. It uses only `changedBy` (to filter self-originated events) and then fetches the full list from Sheets.

---

## New Classes

### `RemoteFoodListSyncPort` (new interface)

```
RemoteFoodListSyncPort
  syncFoodList()  →  void
    Fetches the full food list from Sheets and replaces local SQLite + FoodListCache.
```

Mirrors `RemoteMealSyncPort` pattern from feature 060.

### `SheetsFoodListSyncAdapter` (new class)

Implements `RemoteFoodListSyncPort`. Injected into `FoodListChangeHandler`.

```
SheetsFoodListSyncAdapter(Context context)  — production constructor
SheetsFoodListSyncAdapter(SheetsFoodRepository, FoodListDao)  — test constructor (package-private)

syncFoodList():
  1. Guard on MainActivity.sharedCredential == null → log and return
  2. Fetch List<Food> from SheetsFoodRepository.getFoodList()
  3. Clear and re-insert all rows via FoodListDao
  4. Update FoodListCache.save(context, foods)
```

---

## Modified Classes

### `FoodListChangeHandler` (modified)

Old constructor: `FoodListChangeHandler(Context context, FoodListDao dao)`  
New constructor: `FoodListChangeHandler(Context context, RemoteFoodListSyncPort remoteFoodListSync)`

`onChange()` new behaviour:
1. Check `changedBy == ownInstallId` → discard (self-origination filter). *(Note: self-filter is currently handled by `PubSubSubscriberAdapter` upstream; the handler receives only non-self events. No change needed here.)*
2. Call `remoteFoodListSync.syncFoodList()` in try/catch (log failure, continue)
3. Broadcast `ACTION_FOOD_LIST_ITEM_CHANGED` as before

### `FoodListSyncService.addFoodItem()` (modified)

New execution order:
1. `localSaver.save(entry)` — local SQLite insert
2. `sheetsWriter.write(entry)` — Sheets append (was step 3)
3. Try `notificationPort.publishChange(event)` — catch `PublishException`, log, continue (was step 2 and re-threw)

New guard before step 3: `if (!isPubSubEnabled) return;`

### `DashboardActivity` (modified)

`ChangeEventRouter` constructor call updated: pass `new SheetsFoodListSyncAdapter(this)` as the `FoodListChangeHandler`'s port, instead of `new FoodListDao(...)`.

### `AddFoodToListActivity` (modified)

Remove `PublishException` catch block that shows a toast. Publish failures are now silent (handled inside `FoodListSyncService`).

---

## Affected Call Sites

| File | Method | Change |
|------|--------|--------|
| `FoodListSyncService.java` | `addFoodItem()` | Reorder: Sheets write before publish; silence PublishException; add isPubSubEnabled guard |
| `FoodListChangeHandler.java` | Constructor + `onChange()` | Replace DAO inject with `RemoteFoodListSyncPort`; call `syncFoodList()` |
| `DashboardActivity.java` | `startSubscriber()` | Pass `SheetsFoodListSyncAdapter` to `FoodListChangeHandler` |
| `AddFoodToListActivity.java` | Save button handler | Remove PublishException toast |
