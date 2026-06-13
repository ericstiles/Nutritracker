# Quickstart: Food List Pub/Sub Real-Time Sync

**Branch**: `062-foodlist-pubsub-sync`

## What this feature does

When the user adds a food item to their food list, the app appends it to Google Sheets and publishes a `FOOD_LIST_ITEM` notification. Other signed-in devices receive the notification and fetch the full food list from Sheets, replacing their local cache. Self-originated notifications are ignored. Publish failures are silent.

## Files changed

| File | Change |
|------|--------|
| `app/src/main/java/com/nutritrack/app/pubsub/RemoteFoodListSyncPort.java` | **NEW** — interface with `syncFoodList()` |
| `app/src/main/java/com/nutritrack/app/pubsub/SheetsFoodListSyncAdapter.java` | **NEW** — fetches full list from Sheets, replaces local SQLite + FoodListCache |
| `app/src/main/java/com/nutritrack/app/handler/FoodListChangeHandler.java` | **MODIFIED** — inject `RemoteFoodListSyncPort`, call `syncFoodList()` instead of per-item insert |
| `app/src/main/java/com/nutritrack/app/service/FoodListSyncService.java` | **MODIFIED** — reorder steps, silence publish exceptions, add isPubSubEnabled guard |
| `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` | **MODIFIED** — pass `SheetsFoodListSyncAdapter` to `FoodListChangeHandler` |
| `app/src/main/java/com/nutritrack/app/ui/AddFoodToListActivity.java` | **MODIFIED** — remove PublishException toast |
| `app/src/test/java/com/nutritrack/app/pubsub/SheetsFoodListSyncAdapterTest.java` | **NEW** — unit tests for sync adapter |
| `app/src/test/java/com/nutritrack/app/handler/FoodListChangeHandlerTest.java` | **MODIFIED** — update to use `RemoteFoodListSyncPort` mock |
| `app/src/test/java/com/nutritrack/app/service/FoodListSyncServiceTest.java` | **MODIFIED** — update order and exception handling tests |

## Implementation sketch

### 1. `RemoteFoodListSyncPort.java` — new interface

```java
package com.nutritrack.app.pubsub;

public interface RemoteFoodListSyncPort {
    void syncFoodList();
}
```

### 2. `SheetsFoodListSyncAdapter.java` — new class

```java
public class SheetsFoodListSyncAdapter implements RemoteFoodListSyncPort {
    private final Context context;

    public SheetsFoodListSyncAdapter(Context context) { this.context = context; }

    // Package-private test constructor
    SheetsFoodListSyncAdapter(SheetsFoodRepository sheetsRepo, FoodListDao dao) { ... }

    @Override
    public void syncFoodList() {
        if (MainActivity.sharedCredential == null) {
            Log.w(TAG, "syncFoodList: skipped — no credential");
            return;
        }
        try {
            List<Food> foods = new SheetsFoodRepository(context, MainActivity.sharedCredential)
                    .getFoodList();
            FoodListDao dao = new FoodListDao(DatabaseProvider.getDatabase(context));
            dao.replaceAll(foods);  // clears table, re-inserts all rows
            FoodListCache.save(context, foods);
            Log.d(TAG, "syncFoodList: replaced local list with " + foods.size() + " items from Sheets");
        } catch (Exception e) {
            Log.e(TAG, "syncFoodList: failed", e);
        }
    }
}
```

### 3. `FoodListChangeHandler.java` — updated constructor + onChange

```java
// New constructor
public FoodListChangeHandler(Context context, RemoteFoodListSyncPort remoteFoodListSync) {
    this.context = context;
    this.remoteFoodListSync = remoteFoodListSync;
}

@Override
public void onChange(ChangeEvent event) {
    Log.d(TAG, "onChange: FOOD_LIST_ITEM received — fetching full list from Sheets");
    try {
        remoteFoodListSync.syncFoodList();
    } catch (Exception e) {
        Log.e(TAG, "onChange: sync failed", e);
    }
    Intent intent = new Intent(ACTION_FOOD_LIST_ITEM_CHANGED);
    intent.setPackage(context.getPackageName());
    context.sendBroadcast(intent);
}
```

### 4. `FoodListSyncService.addFoodItem()` — corrected order

```java
public void addFoodItem(NewFoodListEntry entry, LocalSaver localSaver,
                        SheetsWriter sheetsWriter, boolean pubSubEnabled) throws Exception {
    localSaver.save(entry);
    sheetsWriter.write(entry);  // Sheets BEFORE publish
    if (!pubSubEnabled) return;
    try {
        ChangeEvent event = buildEvent(entry);
        notificationPort.publishChange(event);
    } catch (PublishException e) {
        Log.w(TAG, "addFoodItem: publish failed (silent)", e);
    }
}
```

### 5. `DashboardActivity.startSubscriber()` — updated FoodListChangeHandler construction

```java
new FoodListChangeHandler(this, new SheetsFoodListSyncAdapter(this))
```

## Integration scenarios

### Scenario A: Add food item — publish succeeds

1. User adds "Quinoa" in `AddFoodToListActivity`, taps Save
2. `FoodListSyncService.addFoodItem()`:
   - Saves "Quinoa" to SQLite ✅
   - Appends "Quinoa" to Sheets "List" tab ✅
   - Publishes `FOOD_LIST_ITEM` notification ✅
3. Logcat: `FoodListSyncService: addFoodItem: local save complete for food='Quinoa'`

### Scenario B: Receive — cross-device food list refresh

1. Device B receives `FOOD_LIST_ITEM` notification from Device A
2. `FoodListChangeHandler.onChange()` fires
3. `SheetsFoodListSyncAdapter.syncFoodList()` fetches full list from Sheets
4. Local SQLite and `FoodListCache` are replaced
5. `ACTION_FOOD_LIST_ITEM_CHANGED` broadcast fired → `MainActivity` reloads food list
6. User on Device B now sees "Quinoa" in food search without manual refresh

### Scenario C: Publish fails — save still succeeds

1. Pub/Sub is unavailable during an add
2. `FoodListSyncService.addFoodItem()`:
   - Saves to SQLite ✅
   - Writes to Sheets ✅
   - `publishChange()` throws `PublishException` → caught, logged
3. `AddFoodToListActivity` shows success toast (no failure toast shown)
4. Other devices won't get a notification this time; they'll get it on next successful publish

### Scenario D: Self-origination ignored

1. Device A adds "Edamame" → publishes `FOOD_LIST_ITEM` with `changedBy = deviceA-install-id`
2. Device A also receives this notification (Pub/Sub delivers to all subscribers)
3. `PubSubSubscriberAdapter` filters: `changedBy == ownInstallId` → discards
4. No `FoodListChangeHandler.onChange()` called on Device A — no unnecessary Sheets fetch

### Scenario E: Real-time sync disabled

1. User has turned off "Real-time sync" toggle
2. User adds "Chia Seeds"
3. `FoodListSyncService.addFoodItem()`:
   - Saves to SQLite ✅
   - Writes to Sheets ✅
   - `pubSubEnabled` is `false` → returns before publish
4. No notification published; Sheets is still up to date
