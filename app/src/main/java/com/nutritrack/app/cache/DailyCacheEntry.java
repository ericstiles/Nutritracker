package com.nutritrack.app.cache;

import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.SheetEntry;

import java.util.Collections;
import java.util.List;

/** Immutable snapshot of all data for one date held in the in-memory daily cache. */
public class DailyCacheEntry {

    private final String date;
    private final DailyTotals totals;
    private final List<SheetEntry> entries;
    private final CacheState state;

    private DailyCacheEntry(String date, DailyTotals totals, List<SheetEntry> entries, CacheState state) {
        this.date = date;
        this.totals = totals;
        this.entries = Collections.unmodifiableList(entries);
        this.state = state;
    }

    /** Creates a cache entry in LOADING state with no data. */
    public static DailyCacheEntry loading(String date) {
        return new DailyCacheEntry(date, null, Collections.emptyList(), CacheState.LOADING);
    }

    /** Creates a fully-populated cache entry in READY state. */
    public static DailyCacheEntry ready(String date, DailyTotals totals, List<SheetEntry> entries) {
        return new DailyCacheEntry(date, totals, entries, CacheState.READY);
    }

    /** Creates a cache entry in ERROR state (initial load failed). */
    public static DailyCacheEntry error(String date) {
        return new DailyCacheEntry(date, null, Collections.emptyList(), CacheState.ERROR);
    }

    /**
     * Returns a new cache entry with updated entries and totals while preserving READY state.
     * Used after write-through mutations.
     */
    public DailyCacheEntry withMutation(List<SheetEntry> newEntries, DailyTotals newTotals) {
        return new DailyCacheEntry(date, newTotals, newEntries, CacheState.READY);
    }

    /**
     * Returns a new cache entry in DIRTY state, preserving existing data.
     * Used when sync fails after all retries.
     */
    public DailyCacheEntry asDirty() {
        return new DailyCacheEntry(date, totals, entries, CacheState.DIRTY);
    }

    public String getDate() { return date; }
    public DailyTotals getTotals() { return totals; }
    public List<SheetEntry> getEntries() { return entries; }
    public CacheState getState() { return state; }
}
