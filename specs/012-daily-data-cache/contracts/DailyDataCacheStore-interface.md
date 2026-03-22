# Interface Contract: DailyDataCacheStore

**Package**: `com.nutritrack.app.cache`
**File**: `DailyDataCacheStore.java`

## Purpose

Defines the contract for accessing and mutating the daily data cache. Activities depend on this interface rather than the concrete `DailyDataCache` class, enabling unit testing with Mockito without an Android runtime.

---

## Interface Definition

```java
public interface DailyDataCacheStore {

    /**
     * Load all data for a given date into the cache.
     *
     * If the date is already READY in cache, the callback is called
     * immediately with the cached data and no network call is made.
     *
     * If the date is LOADING, this is a no-op; the existing load will
     * complete and call the original callback.
     *
     * If the date is not cached, triggers a combined network fetch
     * (totals + entries), stores result, and calls the callback on the
     * main thread when complete.
     */
    void loadDate(String date,
                  GoogleAccountCredential credential,
                  Context context,
                  DailyDataLoadCallback callback);

    /**
     * Returns the cached entry for a date, or null if not cached.
     */
    DailyCacheEntry getCached(String date);

    /**
     * Returns true if the cache entry for date exists and is in READY state.
     */
    boolean isReady(String date);

    /**
     * Write-through ADD: add entry to cache immediately, then enqueue
     * background sync to remote store. Calls callback on sync failure
     * after all retries are exhausted.
     */
    void applyAdd(String date,
                  SheetEntry newEntry,
                  FoodEntry entryForApi,
                  GoogleAccountCredential credential,
                  Context context,
                  SyncFailureCallback failureCallback);

    /**
     * Write-through EDIT: update entry in cache immediately, then enqueue
     * background sync. Calls callback on failure after retries exhausted.
     */
    void applyEdit(String date,
                   SheetEntry oldEntry,
                   double newServings,
                   MealCategory newMeal,
                   GoogleAccountCredential credential,
                   Context context,
                   SyncFailureCallback failureCallback);

    /**
     * Write-through DELETE: remove entry from cache immediately, then
     * enqueue background sync. Calls callback on failure after retries exhausted.
     */
    void applyDelete(String date,
                     SheetEntry entry,
                     GoogleAccountCredential credential,
                     Context context,
                     SyncFailureCallback failureCallback);

    /**
     * Invalidate the cache entry for a date (set state to ERROR).
     * Called when a sync failure is determined to be unrecoverable.
     */
    void invalidate(String date);
}
```

---

## Callbacks

### DailyDataLoadCallback

```java
public interface DailyDataLoadCallback {
    /** Called on the main thread when load succeeds. */
    void onLoaded(DailyCacheEntry entry);
    /** Called on the main thread when load fails. */
    void onError(String date, Exception error);
}
```

### SyncFailureCallback

```java
public interface SyncFailureCallback {
    /** Called on the main thread after all retries are exhausted. */
    void onSyncFailed(String date, SyncOperationType operationType);
}
```

---

## Behavioral Contracts

| Method | Pre-condition | Post-condition |
|--------|--------------|----------------|
| `loadDate()` | Any state | If READY: callback fires immediately, no network. If not cached: state → LOADING, then READY or ERROR after load |
| `getCached()` | Any state | Returns current `DailyCacheEntry` or null; never blocks |
| `isReady()` | Any state | Returns true only if state == READY |
| `applyAdd()` | Date must be READY | Cache updated synchronously; background sync enqueued |
| `applyEdit()` | Date must be READY | Cache updated synchronously; background sync enqueued |
| `applyDelete()` | Date must be READY | Cache updated synchronously; background sync enqueued |
| `invalidate()` | Any state | State → ERROR |

---

## Singleton Access

```java
DailyDataCache cache = DailyDataCache.getInstance();
```

`DailyDataCache.getInstance()` returns the single application-scoped instance, consistent with `MainActivity.sharedCredential`.
