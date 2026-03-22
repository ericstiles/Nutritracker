package com.nutritrack.app.cache;

public enum CacheState {
    /** Initial fetch from the remote store is in progress. */
    LOADING,

    /** Data is loaded and in sync with the remote store. */
    READY,

    /** A write-through mutation sync failed after all retries; data exists locally but may diverge from remote. */
    DIRTY,

    /** The initial load failed; no data is available for this date. */
    ERROR
}
