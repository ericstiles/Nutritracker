package com.nutritrack.app.cache;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.nutritrack.app.model.DailyData;
import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.repository.SheetsEntryRepository;
import com.nutritrack.app.service.MealTotalsService;
import com.nutritrack.app.util.FoodListCache;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** In-memory multi-date daily data cache. Singleton; access via getInstance(). */
public class DailyDataCache implements DailyDataCacheStore {

    private static final String TAG = "DailyDataCache";

    private static volatile DailyDataCache instance;

    private final ConcurrentHashMap<String, DailyCacheEntry> cache = new ConcurrentHashMap<>();
    private final AtomicLong loadGeneration = new AtomicLong(0);

    /** Package-private constructor for unit testing. Use getInstance() in production code. */
    DailyDataCache() {}

    public static DailyDataCache getInstance() {
        if (instance == null) {
            synchronized (DailyDataCache.class) {
                if (instance == null) {
                    instance = new DailyDataCache();
                }
            }
        }
        return instance;
    }

    // ── Package-private test helper ───────────────────────────────────────────

    /** Directly insert a cache entry — used in unit tests only. */
    void putForTest(String date, DailyCacheEntry entry) {
        cache.put(date, entry);
    }

    // ── DailyDataCacheStore ───────────────────────────────────────────────────

    @Override
    public void loadDate(String date, GoogleAccountCredential credential, Context context,
                         DailyDataLoadCallback callback) {
        DailyCacheEntry existing = cache.get(date);

        if (existing != null && existing.getState() == CacheState.READY) {
            Log.d(TAG, "loadDate: cache HIT for " + date + ", firing callback immediately");
            callback.onLoaded(existing);
            return;
        }

        if (existing != null && existing.getState() == CacheState.LOADING) {
            Log.d(TAG, "loadDate: already LOADING " + date + ", no-op");
            return;
        }

        long generation = loadGeneration.incrementAndGet();
        cache.put(date, DailyCacheEntry.loading(date));
        Log.d(TAG, "loadDate: starting load for " + date + " (generation=" + generation + ")");

        Handler mainHandler = new Handler(Looper.getMainLooper());
        SheetsEntryRepository repo = new SheetsEntryRepository(com.nutritrack.app.ui.SettingsActivity.getSpreadsheetId(context), credential);

        new Thread(() -> {
            try {
                DailyData data = repo.loadDailyData(date);
                DailyCacheEntry readyEntry = DailyCacheEntry.ready(date, data.getTotals(), data.getEntries());
                cache.put(date, readyEntry);
                Log.d(TAG, "loadDate: load SUCCESS for " + date + " (generation=" + generation + ")");

                if (loadGeneration.get() == generation) {
                    mainHandler.post(() -> callback.onLoaded(readyEntry));
                } else {
                    Log.d(TAG, "loadDate: generation mismatch for " + date + ", result stored but callback suppressed");
                }
            } catch (Exception e) {
                Log.e(TAG, "loadDate: load FAILED for " + date, e);
                cache.put(date, DailyCacheEntry.error(date));
                if (loadGeneration.get() == generation) {
                    mainHandler.post(() -> callback.onError(date, e));
                }
            }
        }).start();
    }

    @Override
    public DailyCacheEntry getCached(String date) {
        return cache.get(date);
    }

    @Override
    public boolean isReady(String date) {
        DailyCacheEntry entry = cache.get(date);
        return entry != null && entry.getState() == CacheState.READY;
    }

    @Override
    public void applyAdd(String date, SheetEntry newEntry, FoodEntry entryForApi,
                         GoogleAccountCredential credential, Context context,
                         SyncFailureCallback failureCallback) {
        DailyCacheEntry current = cache.get(date);
        if (current == null) return;

        List<SheetEntry> updated = new ArrayList<>(current.getEntries());
        updated.add(newEntry);
        DailyTotals newTotals = recomputeTotals(updated, context);
        cache.put(date, current.withMutation(updated, newTotals));
        Log.d(TAG, "applyAdd: cache updated for " + date + ", entry=" + newEntry.getFoodName());

        if (entryForApi != null) {
            BackgroundSyncManager.enqueue(
                    SyncOperation.forAdd(date, entryForApi),
                    credential, context, failureCallback, this);
        }
    }

    @Override
    public void applyEdit(String date, SheetEntry oldEntry, double newServings, MealCategory newMeal,
                          GoogleAccountCredential credential, Context context,
                          SyncFailureCallback failureCallback) {
        DailyCacheEntry current = cache.get(date);
        if (current == null) return;

        List<SheetEntry> updated = new ArrayList<>();
        for (SheetEntry e : current.getEntries()) {
            if (e.getRowIndex() == oldEntry.getRowIndex()) {
                updated.add(new SheetEntry(e.getFoodName(), newServings,
                        newMeal != null ? newMeal : e.getMealCategory(), e.getRowIndex()));
            } else {
                updated.add(e);
            }
        }
        DailyTotals newTotals = recomputeTotals(updated, context);
        cache.put(date, current.withMutation(updated, newTotals));
        Log.d(TAG, "applyEdit: cache updated for " + date + ", entry=" + oldEntry.getFoodName());

        BackgroundSyncManager.enqueue(
                SyncOperation.forEdit(date, oldEntry, newServings, newMeal),
                credential, context, failureCallback, this);
    }

    @Override
    public void applyDelete(String date, SheetEntry entry,
                            GoogleAccountCredential credential, Context context,
                            SyncFailureCallback failureCallback) {
        DailyCacheEntry current = cache.get(date);
        if (current == null) return;

        List<SheetEntry> updated = new ArrayList<>();
        for (SheetEntry e : current.getEntries()) {
            if (e.getRowIndex() != entry.getRowIndex()) {
                updated.add(e);
            }
        }
        DailyTotals newTotals = recomputeTotals(updated, context);
        cache.put(date, current.withMutation(updated, newTotals));
        Log.d(TAG, "applyDelete: cache updated for " + date + ", entry=" + entry.getFoodName());

        BackgroundSyncManager.enqueue(
                SyncOperation.forDelete(date, entry),
                credential, context, failureCallback, this);
    }

    @Override
    public void invalidate(String date) {
        DailyCacheEntry current = cache.get(date);
        if (current != null) {
            cache.put(date, current.asDirty());
            Log.d(TAG, "invalidate: marked " + date + " as DIRTY");
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private DailyTotals recomputeTotals(List<SheetEntry> entries, Context context) {
        if (context == null) return DailyTotals.zero();
        return MealTotalsService.compute(entries, FoodListCache.load(context));
    }
}
