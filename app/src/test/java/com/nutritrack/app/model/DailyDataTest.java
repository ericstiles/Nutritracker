package com.nutritrack.app.model;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DailyDataTest {

    @Test
    public void constructor_storesAllFields() {
        DailyTotals totals = new DailyTotals(500, 100, 30, 10);
        List<SheetEntry> entries = Arrays.asList(
                new SheetEntry("Chicken", 1.0, MealCategory.LUNCH, 5)
        );

        DailyData data = new DailyData("3/21", totals, entries);

        assertEquals("3/21", data.getDate());
        assertEquals(totals, data.getTotals());
        assertEquals(1, data.getEntries().size());
        assertEquals("Chicken", data.getEntries().get(0).getFoodName());
    }

    @Test
    public void getEntries_returnsUnmodifiableList() {
        List<SheetEntry> entries = new ArrayList<>();
        entries.add(new SheetEntry("Chicken", 1.0, MealCategory.LUNCH, 5));

        DailyData data = new DailyData("3/21", DailyTotals.zero(), entries);

        try {
            data.getEntries().add(new SheetEntry("Rice", 1.0, MealCategory.LUNCH, 6));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void constructor_withEmptyEntries_returnsEmptyList() {
        DailyData data = new DailyData("3/21", DailyTotals.zero(), new ArrayList<>());
        assertNotNull(data.getEntries());
        assertTrue(data.getEntries().isEmpty());
    }
}
