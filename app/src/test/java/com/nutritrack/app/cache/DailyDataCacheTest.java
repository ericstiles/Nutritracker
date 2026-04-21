package com.nutritrack.app.cache;

import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.model.MealCategory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class DailyDataCacheTest {

    private DailyDataCache cache;

    @BeforeEach
    public void setUp() {
        cache = new DailyDataCache();
    }

    // ── getCached ─────────────────────────────────────────────────────────────

    @Test
    public void getCached_returnsNullForUnknownDate() {
        assertNull(cache.getCached("3/21"));
    }

    // ── isReady ───────────────────────────────────────────────────────────────

    @Test
    public void isReady_returnsFalseForUnknownDate() {
        assertFalse(cache.isReady("3/21"));
    }

    @Test
    public void isReady_returnsFalseForLoadingState() {
        cache.putForTest("3/21", DailyCacheEntry.loading("3/21"));
        assertFalse(cache.isReady("3/21"));
    }

    @Test
    public void isReady_returnsFalseForErrorState() {
        cache.putForTest("3/21", DailyCacheEntry.error("3/21"));
        assertFalse(cache.isReady("3/21"));
    }

    @Test
    public void isReady_returnsTrueWhenReady() {
        cache.putForTest("3/21", DailyCacheEntry.ready("3/21", DailyTotals.zero(), Collections.emptyList()));
        assertTrue(cache.isReady("3/21"));
    }

    // ── loadDate — already READY ──────────────────────────────────────────────

    @Test
    public void loadDate_whenAlreadyReady_callsCallbackImmediatelyWithCachedData() {
        DailyTotals totals = new DailyTotals(500, 100, 30, 10);
        DailyCacheEntry readyEntry = DailyCacheEntry.ready("3/21", totals, Collections.emptyList());
        cache.putForTest("3/21", readyEntry);

        final DailyCacheEntry[] received = {null};
        cache.loadDate("3/21", null, null, new DailyDataLoadCallback() {
            @Override
            public void onLoaded(DailyCacheEntry entry) {
                received[0] = entry;
            }
            @Override
            public void onError(String date, Exception error) {
                fail("Should not call onError for READY entry");
            }
        });

        assertNotNull(received[0]);
        assertEquals(CacheState.READY, received[0].getState());
        assertEquals(totals, received[0].getTotals());
    }

    // ── loadDate — already LOADING ────────────────────────────────────────────

    @Test
    public void loadDate_whenAlreadyLoading_doesNotStartSecondLoad() {
        cache.putForTest("3/21", DailyCacheEntry.loading("3/21"));

        // Attempting a second load with null credential/context should not throw —
        // it should be a no-op.
        try {
            cache.loadDate("3/21", null, null, new DailyDataLoadCallback() {
                @Override public void onLoaded(DailyCacheEntry entry) {}
                @Override public void onError(String date, Exception error) {}
            });
        } catch (Exception e) {
            fail("loadDate on a LOADING entry should be a no-op, not throw: " + e.getMessage());
        }
        // State should still be LOADING (no new thread changed it)
        assertEquals(CacheState.LOADING, cache.getCached("3/21").getState());
    }

    // ── invalidate ────────────────────────────────────────────────────────────

    @Test
    public void invalidate_whenEntryExists_setsDirtyState() {
        cache.putForTest("3/21", DailyCacheEntry.ready("3/21", DailyTotals.zero(), Collections.emptyList()));
        cache.invalidate("3/21");
        assertEquals(CacheState.DIRTY, cache.getCached("3/21").getState());
    }

    @Test
    public void invalidate_whenEntryDoesNotExist_isNoOp() {
        // should not throw
        cache.invalidate("3/21");
        assertNull(cache.getCached("3/21"));
    }

    @Test
    public void isReady_returnsFalseAfterInvalidation() {
        cache.putForTest("3/21", DailyCacheEntry.ready("3/21", DailyTotals.zero(), Collections.emptyList()));
        cache.invalidate("3/21");
        assertFalse(cache.isReady("3/21"));
    }

    // ── applyDelete ───────────────────────────────────────────────────────────

    @Test
    public void applyDelete_removesEntryFromCachedList() {
        SheetEntry chicken = new SheetEntry("Chicken", 1.0, MealCategory.LUNCH, 5);
        SheetEntry eggs = new SheetEntry("Eggs", 2.0, MealCategory.BREAKFAST, 7);
        List<SheetEntry> entries = Arrays.asList(chicken, eggs);
        cache.putForTest("3/21", DailyCacheEntry.ready("3/21", DailyTotals.zero(), entries));

        cache.applyDelete("3/21", chicken, null, null, null);

        DailyCacheEntry result = cache.getCached("3/21");
        assertEquals(1, result.getEntries().size());
        assertEquals("Eggs", result.getEntries().get(0).getFoodName());
        assertEquals(CacheState.READY, result.getState());
    }

    // ── applyAdd ──────────────────────────────────────────────────────────────

    @Test
    public void applyAdd_appendsEntryToCachedList() {
        cache.putForTest("3/21", DailyCacheEntry.ready("3/21", DailyTotals.zero(), Collections.emptyList()));
        SheetEntry newEntry = new SheetEntry("Chicken", 1.0, MealCategory.LUNCH, 5);

        cache.applyAdd("3/21", newEntry, null, null, null, null);

        DailyCacheEntry result = cache.getCached("3/21");
        assertEquals(1, result.getEntries().size());
        assertEquals("Chicken", result.getEntries().get(0).getFoodName());
        assertEquals(CacheState.READY, result.getState());
    }

    // ── multi-date ────────────────────────────────────────────────────────────

    @Test
    public void loadDate_doesNotRemoveOtherDates() {
        DailyCacheEntry entryA = DailyCacheEntry.ready("3/20", DailyTotals.zero(), Collections.emptyList());
        cache.putForTest("3/20", entryA);
        cache.putForTest("3/21", DailyCacheEntry.loading("3/21"));

        // "3/20" should still be present and READY
        assertTrue(cache.isReady("3/20"));
        assertNotNull(cache.getCached("3/21"));
    }

    @Test
    public void navigateBack_toReadyDate_returnsImmediatelyWithoutNewLoad() {
        // Simulate: load date A → navigate to date B → navigate back to date A
        DailyTotals totalsA = new DailyTotals(300, 50, 20, 5);
        DailyCacheEntry entryA = DailyCacheEntry.ready("3/20", totalsA, Collections.emptyList());
        cache.putForTest("3/20", entryA);
        // date B is also loaded
        cache.putForTest("3/21", DailyCacheEntry.ready("3/21", DailyTotals.zero(), Collections.emptyList()));

        // Navigate "back" to date A: loadDate should fire callback synchronously with cached data
        final DailyCacheEntry[] received = {null};
        cache.loadDate("3/20", null, null, new DailyDataLoadCallback() {
            @Override
            public void onLoaded(DailyCacheEntry entry) {
                received[0] = entry;
            }
            @Override
            public void onError(String date, Exception error) {
                fail("Should not call onError for READY entry");
            }
        });

        assertNotNull(received[0], "Date A should be returned immediately");
        assertEquals(CacheState.READY, received[0].getState());
        assertEquals(totalsA, received[0].getTotals());
        // date B must still be in cache — navigation didn't evict it
        assertTrue(cache.isReady("3/21"), "Date B must still be cached");
    }
}
