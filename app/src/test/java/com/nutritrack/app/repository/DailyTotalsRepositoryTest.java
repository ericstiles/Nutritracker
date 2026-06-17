package com.nutritrack.app.repository;

import com.nutritrack.app.model.DailyTotals;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DailyTotalsRepositoryTest {

    @Test
    public void shouldParseValidRow3Data() {
        // Range D3:P3 → D=0 (unused), E=1 (calories), F=2 (fatCal), G=3 (protein),
        // H=4 (totalFat), I=5 (satFat), J=6 (carbs), K=7 (netCarbs),
        // L=8 (sugar), M=9 (cholesterol), N=10 (fiber)
        List<Object> row = Arrays.asList(
                "", 1500.0, 400.0, 85.5, 65.0, "", 200.0, "", "", "", 25.0, "", ""
        );

        DailyTotals totals = SheetsEntryRepository.parseDailyTotalsRow(row);

        assertEquals(1500.0, totals.getCalories(), 0.001);
        assertEquals(400.0, totals.getFatCalories(), 0.001);
        assertEquals(85.5, totals.getProtein(), 0.001);
        assertEquals(25.0, totals.getFiber(), 0.001);
        assertEquals(200.0, totals.getCarbs(), 0.001);
        assertEquals(65.0, totals.getFat(), 0.001);
    }

    @Test
    public void shouldReturnZerosForNullRow() {
        DailyTotals totals = SheetsEntryRepository.parseDailyTotalsRow(null);

        assertEquals(0, totals.getCalories(), 0.001);
        assertEquals(0, totals.getFatCalories(), 0.001);
        assertEquals(0, totals.getProtein(), 0.001);
        assertEquals(0, totals.getFiber(), 0.001);
        assertEquals(0, totals.getCarbs(), 0.001);
        assertEquals(0, totals.getFat(), 0.001);
    }

    @Test
    public void shouldReturnZerosForEmptyRow() {
        DailyTotals totals = SheetsEntryRepository.parseDailyTotalsRow(Collections.emptyList());

        assertEquals(0, totals.getCalories(), 0.001);
        assertEquals(0, totals.getFatCalories(), 0.001);
        assertEquals(0, totals.getProtein(), 0.001);
        assertEquals(0, totals.getFiber(), 0.001);
        assertEquals(0, totals.getCarbs(), 0.001);
        assertEquals(0, totals.getFat(), 0.001);
    }

    @Test
    public void shouldReturnZerosForShortRow() {
        // Row with fewer than 9 columns: D(0)=unused, E(1)=calories, F(2)=fatCal only
        List<Object> row = Arrays.asList("", 1500.0, 400.0);

        DailyTotals totals = SheetsEntryRepository.parseDailyTotalsRow(row);

        assertEquals(1500.0, totals.getCalories(), 0.001);
        assertEquals(400.0, totals.getFatCalories(), 0.001);
        assertEquals(0, totals.getProtein(), 0.001);  // missing, defaults to 0
        assertEquals(0, totals.getFiber(), 0.001);    // missing, defaults to 0
    }

    @Test
    public void shouldHandleStringNumberValues() {
        // Sheets API sometimes returns numbers as strings
        // D(0)=unused, E(1)=calories, F(2)=fatCal, G(3)=protein, N(10)=fiber
        List<Object> row = Arrays.asList(
                "", "1500", "400", "85.5", "", "", "", "", "", "", "25", "", ""
        );

        DailyTotals totals = SheetsEntryRepository.parseDailyTotalsRow(row);

        assertEquals(1500.0, totals.getCalories(), 0.001);
        assertEquals(400.0, totals.getFatCalories(), 0.001);
        assertEquals(85.5, totals.getProtein(), 0.001);
        assertEquals(25.0, totals.getFiber(), 0.001);
    }
}
