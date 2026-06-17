package com.nutritrack.app.service;

import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.WeeklySummary;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class WeeklyTotalsServiceTest {

    private final WeeklyTotalsService service = new WeeklyTotalsService();

    // T003: 7 days returns correct sums
    @Test
    public void shouldAggregate7DaysCorrectly() {
        List<DailyTotals> days = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            days.add(new DailyTotals(2000, 600, 150, 30, 0, 0));
        }

        WeeklySummary result = service.aggregate(days, "3/12", "3/18");

        assertEquals(14000, result.getTotalCalories(), 0.001);
        assertEquals(4200, result.getTotalFatCalories(), 0.001);
        assertEquals(1050, result.getTotalProtein(), 0.001);
        assertEquals(210, result.getTotalFiber(), 0.001);
        assertEquals(7, result.getDaysWithData());
        assertEquals("3/12", result.getStartDate());
        assertEquals("3/18", result.getEndDate());
    }

    // T004: 4 days returns correct sums and daysWithData=4
    @Test
    public void shouldAggregate4DaysCorrectly() {
        List<DailyTotals> days = Arrays.asList(
                new DailyTotals(1800, 500, 120, 25, 0, 0),
                new DailyTotals(2200, 700, 160, 35, 0, 0),
                new DailyTotals(2000, 600, 140, 30, 0, 0),
                new DailyTotals(1900, 550, 130, 28, 0, 0)
        );

        WeeklySummary result = service.aggregate(days, "3/15", "3/18");

        assertEquals(7900, result.getTotalCalories(), 0.001);
        assertEquals(2350, result.getTotalFatCalories(), 0.001);
        assertEquals(550, result.getTotalProtein(), 0.001);
        assertEquals(118, result.getTotalFiber(), 0.001);
        assertEquals(4, result.getDaysWithData());
    }

    // T005: empty list returns zero
    @Test
    public void shouldReturnZeroForEmptyList() {
        WeeklySummary result = service.aggregate(new ArrayList<>(), "3/12", "3/18");

        assertEquals(0, result.getTotalCalories(), 0.001);
        assertEquals(0, result.getDaysWithData());
    }

    // T006: average methods
    @Test
    public void shouldCalculateCorrectAverages() {
        List<DailyTotals> days = Arrays.asList(
                new DailyTotals(2000, 600, 150, 30, 0, 0),
                new DailyTotals(1000, 300, 50, 10, 0, 0)
        );

        WeeklySummary result = service.aggregate(days, "3/17", "3/18");

        assertEquals(1500, result.getAvgCalories(), 0.001);
        assertEquals(450, result.getAvgFatCalories(), 0.001);
        assertEquals(100, result.getAvgProtein(), 0.001);
        assertEquals(20, result.getAvgFiber(), 0.001);
    }

    @Test
    public void shouldReturnZeroAveragesWhenNoDays() {
        WeeklySummary zero = WeeklySummary.zero();

        assertEquals(0, zero.getAvgCalories(), 0.001);
        assertEquals(0, zero.getAvgProtein(), 0.001);
    }

    // Skips zero-calorie days in daysWithData count
    @Test
    public void shouldNotCountZeroDays() {
        List<DailyTotals> days = Arrays.asList(
                new DailyTotals(2000, 600, 150, 30, 0, 0),
                DailyTotals.zero(),
                new DailyTotals(1800, 500, 120, 25, 0, 0)
        );

        WeeklySummary result = service.aggregate(days, "3/16", "3/18");

        assertEquals(3800, result.getTotalCalories(), 0.001);
        assertEquals(2, result.getDaysWithData());
    }
}
