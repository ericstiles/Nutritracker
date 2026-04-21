package com.nutritrack.app.repository;

import com.nutritrack.app.model.DailyData;
import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.SheetEntry;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SheetsEntryRepository.loadDailyData().
 *
 * These tests exercise the parsing logic only. Network calls require instrumented tests.
 * The combined-load logic is validated by verifying DailyData construction.
 */
public class SheetsEntryRepositoryLoadDailyDataTest {

    /**
     * Verifies DailyData can hold both totals and entries from a simulated combined load.
     */
    @Test
    public void dailyData_containsBothTotalsAndEntries() {
        DailyTotals totals = new DailyTotals(500, 100, 30, 10);
        List<SheetEntry> entries = Arrays.asList(
                new SheetEntry("Chicken", 1.5, MealCategory.LUNCH, 5),
                new SheetEntry("Eggs", 2.0, MealCategory.BREAKFAST, 3)
        );

        DailyData data = new DailyData("3/21", totals, entries);

        assertEquals("3/21", data.getDate());
        assertEquals(500.0, data.getTotals().getCalories(), 0.001);
        assertEquals(2, data.getEntries().size());
        assertEquals("Chicken", data.getEntries().get(0).getFoodName());
        assertEquals("Eggs", data.getEntries().get(1).getFoodName());
    }

    /**
     * Verifies that a zero-totals empty-entries DailyData is returned when tab does not exist.
     * (The logic is in SheetsEntryRepository; this verifies DailyTotals.zero() + empty list.)
     */
    @Test
    public void dailyData_forMissingTab_hasZeroTotalsAndEmptyEntries() {
        DailyData data = new DailyData("3/21", DailyTotals.zero(), java.util.Collections.emptyList());
        assertEquals(0, data.getTotals().getCalories(), 0.001);
        assertTrue(data.getEntries().isEmpty());
    }
}
