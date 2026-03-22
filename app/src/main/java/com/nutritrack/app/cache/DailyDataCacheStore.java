package com.nutritrack.app.cache;

import android.content.Context;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.SheetEntry;

/**
 * Contract for the daily data cache. Activities depend on this interface rather than the concrete
 * DailyDataCache class, enabling unit testing with Mockito without an Android runtime.
 */
public interface DailyDataCacheStore {

    /**
     * Load all data for a date into the cache.
     * - If READY: callback fires immediately on the calling thread, no network call.
     * - If LOADING: no-op; existing load will complete and call the original callback.
     * - Otherwise: triggers a combined network fetch, stores result, calls callback on main thread.
     */
    void loadDate(String date, GoogleAccountCredential credential, Context context,
                  DailyDataLoadCallback callback);

    /** Returns the cached entry for a date, or null if not cached. Never blocks. */
    DailyCacheEntry getCached(String date);

    /** Returns true only if the cache entry for date exists and is in READY state. */
    boolean isReady(String date);

    /**
     * Write-through ADD: update cache immediately, then enqueue background sync.
     * Calls failureCallback on main thread if all retries fail.
     */
    void applyAdd(String date, SheetEntry newEntry, FoodEntry entryForApi,
                  GoogleAccountCredential credential, Context context,
                  SyncFailureCallback failureCallback);

    /**
     * Write-through EDIT: update cache immediately, then enqueue background sync.
     * Calls failureCallback on main thread if all retries fail.
     */
    void applyEdit(String date, SheetEntry oldEntry, double newServings, MealCategory newMeal,
                   GoogleAccountCredential credential, Context context,
                   SyncFailureCallback failureCallback);

    /**
     * Write-through DELETE: update cache immediately, then enqueue background sync.
     * Calls failureCallback on main thread if all retries fail.
     */
    void applyDelete(String date, SheetEntry entry,
                     GoogleAccountCredential credential, Context context,
                     SyncFailureCallback failureCallback);

    /**
     * Marks the cache entry for a date as DIRTY, preserving existing data.
     * Called after all sync retries are exhausted.
     */
    void invalidate(String date);
}
