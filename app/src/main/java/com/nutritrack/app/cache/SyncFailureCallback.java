package com.nutritrack.app.cache;

/** Callback invoked on the main thread after all background sync retries are exhausted. */
public interface SyncFailureCallback {
    void onSyncFailed(String date, SyncOperationType operationType);
}
