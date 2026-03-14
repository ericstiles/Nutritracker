package com.nutritrack.app.repository;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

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

    @Test
    public void shouldInsertOnSameRowAsMealHeaderWhenEmpty() {
        // Lunch header in row 3 (index 2), columns B/C empty
        List<List<Object>> values = Arrays.asList(
            Arrays.asList("Breakfast", "Eggs", 2.0),
            Arrays.asList("Snack 1"),
            Arrays.asList("Lunch")  // no B/C columns — insert here
        );

        SheetsEntryRepository repo = new SheetsEntryRepository(null, null);
        int row = repo.findInsertRow(values, "Lunch");

        assertEquals(3, row); // 1-indexed: row 3 is the Lunch header row
    }

    @Test
    public void shouldInsertOnNextEmptyRowWhenHeaderRowOccupied() {
        // Lunch header in row 3 has food already, row 4 is empty
        List<List<Object>> values = Arrays.asList(
            Arrays.asList("Breakfast", "Eggs", 2.0),
            Arrays.asList("Snack 1"),
            Arrays.asList("Lunch", "Sandwich", 1.0),
            Arrays.asList("", "", ""),  // empty row in Lunch section
            Arrays.asList("Snack 2")
        );

        SheetsEntryRepository repo = new SheetsEntryRepository(null, null);
        int row = repo.findInsertRow(values, "Lunch");

        assertEquals(4, row); // next empty row after occupied Lunch header
    }

    @Test
    public void shouldInsertBeforeNextSectionWhenNoEmptyRows() {
        // Lunch section is full, next section is Snack 2
        List<List<Object>> values = Arrays.asList(
            Arrays.asList("Lunch", "Sandwich", 1.0),
            Arrays.asList("", "Salad", 1.5),
            Arrays.asList("Snack 2")
        );

        SheetsEntryRepository repo = new SheetsEntryRepository(null, null);
        int row = repo.findInsertRow(values, "Lunch");

        assertEquals(3, row); // insert before Snack 2
    }
}
