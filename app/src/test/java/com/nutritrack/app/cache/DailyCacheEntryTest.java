package com.nutritrack.app.cache;

import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.model.MealCategory;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DailyCacheEntryTest {

    @Test
    public void loading_returnsLoadingState() {
        DailyCacheEntry entry = DailyCacheEntry.loading("3/21");
        assertEquals("3/21", entry.getDate());
        assertEquals(CacheState.LOADING, entry.getState());
        assertNull(entry.getTotals());
        assertNotNull(entry.getEntries());
        assertTrue(entry.getEntries().isEmpty());
    }

    @Test
    public void ready_returnsReadyStateWithData() {
        DailyTotals totals = new DailyTotals(500, 100, 30, 10);
        List<SheetEntry> entries = Arrays.asList(
                new SheetEntry("Chicken", 1.0, MealCategory.LUNCH, 5)
        );

        DailyCacheEntry entry = DailyCacheEntry.ready("3/21", totals, entries);

        assertEquals("3/21", entry.getDate());
        assertEquals(CacheState.READY, entry.getState());
        assertEquals(totals, entry.getTotals());
        assertEquals(1, entry.getEntries().size());
        assertEquals("Chicken", entry.getEntries().get(0).getFoodName());
    }

    @Test
    public void ready_entriesListIsImmutable() {
        List<SheetEntry> entries = Arrays.asList(
                new SheetEntry("Chicken", 1.0, MealCategory.LUNCH, 5)
        );
        DailyCacheEntry entry = DailyCacheEntry.ready("3/21", DailyTotals.zero(), entries);

        try {
            entry.getEntries().add(new SheetEntry("Rice", 1.0, MealCategory.LUNCH, 6));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void error_returnsErrorState() {
        DailyCacheEntry entry = DailyCacheEntry.error("3/21");
        assertEquals("3/21", entry.getDate());
        assertEquals(CacheState.ERROR, entry.getState());
    }

    @Test
    public void withMutation_returnsNewInstanceWithReadyState() {
        DailyCacheEntry original = DailyCacheEntry.ready("3/21", DailyTotals.zero(), Collections.emptyList());
        DailyTotals newTotals = new DailyTotals(200, 50, 15, 5);
        List<SheetEntry> newEntries = Arrays.asList(
                new SheetEntry("Eggs", 2.0, MealCategory.BREAKFAST, 7)
        );

        DailyCacheEntry mutated = original.withMutation(newEntries, newTotals);

        assertNotSame(original, mutated);
        assertEquals(CacheState.READY, mutated.getState());
        assertEquals(newTotals, mutated.getTotals());
        assertEquals(1, mutated.getEntries().size());
        assertEquals("Eggs", mutated.getEntries().get(0).getFoodName());
        assertEquals("3/21", mutated.getDate());
    }

    @Test
    public void withMutation_originalUnchanged() {
        DailyTotals originalTotals = new DailyTotals(500, 100, 30, 10);
        DailyCacheEntry original = DailyCacheEntry.ready("3/21", originalTotals, Collections.emptyList());

        original.withMutation(Collections.emptyList(), DailyTotals.zero());

        assertEquals(originalTotals, original.getTotals());
        assertEquals(CacheState.READY, original.getState());
    }
}
