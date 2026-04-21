package com.nutritrack.app.repository;

import com.nutritrack.app.model.DailyTotals;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DailyTotalsRepositoryTest {

    @Test
    public void shouldParseValidRow3Data() {
        // Row 3 from sheet: cols E=Calories, F=Fat Calories, G=Protein, N=Fiber
        // Range E3:N3 returns columns E through N (10 values, indices 0-9)
        // E=index 0, F=index 1, G=index 2, N=index 9
        List<Object> row = Arrays.asList(
                1500.0, 400.0, 85.5, "", "", "", "", "", "", 25.0
        );

        DailyTotals totals = SheetsEntryRepository.parseDailyTotalsRow(row);

        assertEquals(1500.0, totals.getCalories(), 0.001);
        assertEquals(400.0, totals.getFatCalories(), 0.001);
        assertEquals(85.5, totals.getProtein(), 0.001);
        assertEquals(25.0, totals.getFiber(), 0.001);
    }

    @Test
    public void shouldReturnZerosForNullRow() {
        DailyTotals totals = SheetsEntryRepository.parseDailyTotalsRow(null);

        assertEquals(0, totals.getCalories(), 0.001);
        assertEquals(0, totals.getFatCalories(), 0.001);
        assertEquals(0, totals.getProtein(), 0.001);
        assertEquals(0, totals.getFiber(), 0.001);
    }

    @Test
    public void shouldReturnZerosForEmptyRow() {
        DailyTotals totals = SheetsEntryRepository.parseDailyTotalsRow(Collections.emptyList());

        assertEquals(0, totals.getCalories(), 0.001);
        assertEquals(0, totals.getFatCalories(), 0.001);
        assertEquals(0, totals.getProtein(), 0.001);
        assertEquals(0, totals.getFiber(), 0.001);
    }

    @Test
    public void shouldReturnZerosForShortRow() {
        // Row with fewer than 10 columns (fiber at index 9 missing)
        List<Object> row = Arrays.asList(1500.0, 400.0, 85.5);

        DailyTotals totals = SheetsEntryRepository.parseDailyTotalsRow(row);

        assertEquals(1500.0, totals.getCalories(), 0.001);
        assertEquals(400.0, totals.getFatCalories(), 0.001);
        assertEquals(85.5, totals.getProtein(), 0.001);
        assertEquals(0, totals.getFiber(), 0.001); // missing, defaults to 0
    }

    @Test
    public void shouldHandleStringNumberValues() {
        // Sheets API sometimes returns numbers as strings
        List<Object> row = Arrays.asList(
                "1500", "400", "85.5", "", "", "", "", "", "", "25"
        );

        DailyTotals totals = SheetsEntryRepository.parseDailyTotalsRow(row);

        assertEquals(1500.0, totals.getCalories(), 0.001);
        assertEquals(400.0, totals.getFatCalories(), 0.001);
        assertEquals(85.5, totals.getProtein(), 0.001);
        assertEquals(25.0, totals.getFiber(), 0.001);
    }
}
