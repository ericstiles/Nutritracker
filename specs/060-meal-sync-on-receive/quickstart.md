# Quickstart: Meal Sync on Receive

**Branch**: `060-meal-sync-on-receive`

## What this feature does

When device B receives a `MEAL_ENTRY` Pub/Sub notification published by device A, device B automatically fetches the updated meal entries from Google Sheets and replaces its local SQLite data for that date. The dashboard then refreshes to show the remote changes — without the user touching device B.

**Before**: Device B only broadcast `ACTION_MEAL_ENTRY_CHANGED`, which caused the UI to re-read its own (stale) local SQLite.  
**After**: Device B first fetches the authoritative data from Sheets, writes it to local SQLite, then broadcasts — so the dashboard sees current data.

## Files changed

| File | Change |
|------|--------|
| `app/src/main/java/com/nutritrack/app/pubsub/RemoteMealSyncPort.java` | New interface: `syncForDate(String sqliteDate)` |
| `app/src/main/java/com/nutritrack/app/pubsub/SheetsMealSyncAdapter.java` | New class: fetches Sheets entries → replaces SQLite entries |
| `app/src/main/java/com/nutritrack/app/pubsub/MealChangeHandler.java` | Inject `RemoteMealSyncPort`; call `syncForDate()` before broadcast |
| `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` | Wire `SheetsMealSyncAdapter` into `MealChangeHandler` on sign-in |
| `app/src/test/java/com/nutritrack/app/pubsub/MealChangeHandlerTest.java` | Unit tests: sync called on cross-device event, not called on self-origination |
| `app/src/test/java/com/nutritrack/app/pubsub/SheetsMealSyncAdapterTest.java` | Unit tests: date format conversion, credential guard, fetch-replace flow |

## Implementation sketch

### 1. `RemoteMealSyncPort.java`

```java
public interface RemoteMealSyncPort {
    void syncForDate(String sqliteDate);
}
```

### 2. `SheetsMealSyncAdapter.java`

```java
public class SheetsMealSyncAdapter implements RemoteMealSyncPort {
    private final Context context;

    public SheetsMealSyncAdapter(Context context) {
        this.context = context;
    }

    @Override
    public void syncForDate(String sqliteDate) {
        if (MainActivity.sharedCredential == null) return;

        String spreadsheetId = SettingsActivity.getSpreadsheetId(context);
        String[] parts = sqliteDate.split("-");
        String sheetsTab = Integer.parseInt(parts[1]) + "/" + Integer.parseInt(parts[2]);

        try {
            Pubsub pubsub = ...; // build from sharedCredential
            SheetsEntryRepository sheetsRepo =
                new SheetsEntryRepository(MainActivity.sharedCredential, spreadsheetId);
            List<SheetEntry> entries = sheetsRepo.getEntries(sheetsTab);

            List<FoodEntry> foodEntries = toFoodEntries(entries);
            SqliteEntryRepository sqliteRepo = buildSqliteRepo();
            sqliteRepo.replaceAllEntriesForDate(sqliteDate, foodEntries);
        } catch (Exception e) {
            Log.w(TAG, "syncForDate: fetch failed (non-fatal)", e);
        }
    }

    private List<FoodEntry> toFoodEntries(List<SheetEntry> entries) {
        List<FoodEntry> result = new ArrayList<>();
        for (SheetEntry e : entries) {
            result.add(new FoodEntry(e.getFoodName(), e.getServingCount(), e.getMealCategory()));
        }
        return result;
    }
}
```

### 3. `MealChangeHandler.java` — inject `RemoteMealSyncPort`

```java
public class MealChangeHandler implements ChangeEventHandler {
    public static final String ACTION_MEAL_ENTRY_CHANGED = "com.nutritrack.app.MEAL_ENTRY_CHANGED";
    private final Context context;
    private final RemoteMealSyncPort remoteMealSync;

    public MealChangeHandler(Context context, RemoteMealSyncPort remoteMealSync) {
        this.context = context;
        this.remoteMealSync = remoteMealSync;
    }

    @Override
    public void onChange(ChangeEvent event) {
        String date = (String) event.getChangedFields().get("date");
        try {
            remoteMealSync.syncForDate(date);
        } catch (Exception e) {
            Log.w(TAG, "onChange: sync failed (non-fatal)", e);
        }
        Intent intent = new Intent(ACTION_MEAL_ENTRY_CHANGED);
        intent.putExtra("date", date);
        context.sendBroadcast(intent);
    }
}
```

### 4. `DashboardActivity.java` — wire on sign-in

Where `MealChangeHandler` is currently constructed, pass in the adapter:

```java
RemoteMealSyncPort mealSync = new SheetsMealSyncAdapter(this);
MealChangeHandler mealHandler = new MealChangeHandler(this, mealSync);
```

## Integration scenarios

### Scenario A: Normal cross-device sync

1. Device A saves a meal → publishes `MEAL_ENTRY` event with today's date
2. Device B poll cycle receives the message (changedBy ≠ own installation ID)
3. `MealChangeHandler.onChange()` is called on `ScheduledExecutorService` thread
4. `SheetsMealSyncAdapter.syncForDate("2026-06-12")` is called
5. Sheets tab `"6/12"` is fetched → entries replace local SQLite for `"2026-06-12"`
6. `ACTION_MEAL_ENTRY_CHANGED` broadcast fires → `DashboardActivity` reloads from SQLite → UI shows device A's data

### Scenario B: Self-origination filter (no fetch)

1. Device A saves a meal → publishes `MEAL_ENTRY` event
2. Device A's subscriber receives the message with `changedBy == ownInstallationId`
3. `PubSubSubscriberAdapter` drops the message before routing to `MealChangeHandler`
4. No fetch, no broadcast, no UI change

### Scenario C: Credential unavailable

1. User is not signed in (or signed out mid-session)
2. `SheetsMealSyncAdapter.syncForDate()` checks `MainActivity.sharedCredential == null` → returns immediately
3. No crash; existing local SQLite data preserved
4. Broadcast still fires → UI re-reads existing local data

### Scenario D: Network failure

1. `SheetsEntryRepository.getEntries()` throws `IOException`
2. `SheetsMealSyncAdapter` catches, logs `W/SheetsMealSyncAdapter: syncForDate: fetch failed (non-fatal)`
3. No crash; existing local SQLite data preserved
4. `ACTION_MEAL_ENTRY_CHANGED` broadcast fires → UI re-reads existing local data (shows stale but not empty)
