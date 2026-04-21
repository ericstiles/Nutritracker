package com.nutritrack.app.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DailyTotalsTest {

    @Test
    public void shouldCreateWithAllFields() {
        DailyTotals totals = new DailyTotals(1500, 400, 85.5, 25.0);

        assertEquals(1500, totals.getCalories(), 0.001);
        assertEquals(400, totals.getFatCalories(), 0.001);
        assertEquals(85.5, totals.getProtein(), 0.001);
        assertEquals(25.0, totals.getFiber(), 0.001);
    }

    @Test
    public void shouldCreateZeroInstance() {
        DailyTotals totals = DailyTotals.zero();

        assertEquals(0, totals.getCalories(), 0.001);
        assertEquals(0, totals.getFatCalories(), 0.001);
        assertEquals(0, totals.getProtein(), 0.001);
        assertEquals(0, totals.getFiber(), 0.001);
    }

    @Test
    public void shouldHandleDecimalValues() {
        DailyTotals totals = new DailyTotals(1234.56, 345.78, 67.89, 12.34);

        assertEquals(1234.56, totals.getCalories(), 0.001);
        assertEquals(345.78, totals.getFatCalories(), 0.001);
        assertEquals(67.89, totals.getProtein(), 0.001);
        assertEquals(12.34, totals.getFiber(), 0.001);
    }
}
