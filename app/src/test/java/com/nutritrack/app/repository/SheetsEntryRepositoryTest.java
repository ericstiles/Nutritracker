package com.nutritrack.app.repository;

import org.junit.Test;

import java.util.Calendar;

import static org.junit.Assert.*;

public class SheetsEntryRepositoryTest {

    @Test
    public void shouldFormatSingleDigitMonthAndDay() {
        // March 5 → "3/5"
        String result = SheetsEntryRepository.formatTabName(2026, 3, 5);

        assertEquals("3/5", result);
    }

    @Test
    public void shouldFormatDoubleDigitMonthAndDay() {
        // December 25 → "12/25"
        String result = SheetsEntryRepository.formatTabName(2026, 12, 25);

        assertEquals("12/25", result);
    }

    @Test
    public void shouldFormatJanuaryFirst() {
        String result = SheetsEntryRepository.formatTabName(2026, 1, 1);

        assertEquals("1/1", result);
    }

    @Test
    public void shouldFormatTodaysDate() {
        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH) + 1;
        int day = cal.get(Calendar.DAY_OF_MONTH);

        String result = SheetsEntryRepository.todayTabName();

        assertEquals(month + "/" + day, result);
    }
}
