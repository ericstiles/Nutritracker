package com.nutritrack.app.cache;

/** Callback for async daily data cache load operations. All methods are called on the main thread. */
public interface DailyDataLoadCallback {
    /** Called when data for the date has been loaded into cache successfully. */
    void onLoaded(DailyCacheEntry entry);

    /** Called when the initial cache load for a date fails. */
    void onError(String date, Exception error);
}
