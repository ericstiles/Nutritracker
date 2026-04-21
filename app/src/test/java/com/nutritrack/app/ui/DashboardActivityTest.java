package com.nutritrack.app.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DashboardActivityTest {

    @Test
    public void shouldFormatDateAsAbbreviatedMonthAndDay() {
        String result = DashboardActivity.formatDateForTitle(2026, 4, 18);
        assertEquals("Apr 18", result);
    }

    @Test
    public void shouldFormatSingleDigitDay() {
        String result = DashboardActivity.formatDateForTitle(2026, 1, 5);
        assertEquals("Jan 5", result);
    }

    @Test
    public void shouldFormatDecemberCorrectly() {
        String result = DashboardActivity.formatDateForTitle(2025, 12, 31);
        assertEquals("Dec 31", result);
    }

    @Test
    public void shouldFormatFirstOfMonth() {
        String result = DashboardActivity.formatDateForTitle(2026, 7, 1);
        assertEquals("Jul 1", result);
    }
}
