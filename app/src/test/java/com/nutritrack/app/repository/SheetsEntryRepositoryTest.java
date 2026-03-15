package com.nutritrack.app.repository;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SheetsEntryRepositoryTest {

    // --- Tab positioning tests ---

    @Test
    public void shouldInsertTodayAfterBase() {
        // Tabs: base(idx=0), 3/13(idx=1), 3/12(idx=2)
        // Insert 3/14 → goes right after base at index 1
        List<String> tabNames = Arrays.asList("base", "3/13", "3/12");
        List<Integer> tabIndices = Arrays.asList(0, 1, 2);

        int result = SheetsEntryRepository.findTabInsertIndex(
                tabNames, tabIndices, "3/14", 0);

        assertEquals(1, result); // right after base
    }

    @Test
    public void shouldInsertOlderDateBeforeFirstOlderTab() {
        // Tabs: base(idx=0), 3/10(idx=1), 3/8(idx=2), 3/5(idx=3)
        // Insert 3/7 → should go before 3/5 (first tab older than 3/7), so at index 3
        List<String> tabNames = Arrays.asList("base", "3/10", "3/8", "3/5");
        List<Integer> tabIndices = Arrays.asList(0, 1, 2, 3);

        int result = SheetsEntryRepository.findTabInsertIndex(
                tabNames, tabIndices, "3/7", 0);

        assertEquals(3, result); // before 3/5
    }

    @Test
    public void shouldInsertBetweenExistingDates() {
        // Tabs: base(idx=0), 3/10(idx=1), 3/5(idx=2), 3/1(idx=3)
        // Insert 3/3 → should go before 3/1 at index 3
        List<String> tabNames = Arrays.asList("base", "3/10", "3/5", "3/1");
        List<Integer> tabIndices = Arrays.asList(0, 1, 2, 3);

        int result = SheetsEntryRepository.findTabInsertIndex(
                tabNames, tabIndices, "3/3", 0);

        assertEquals(3, result); // before 3/1
    }

    @Test
    public void shouldInsertOldestDateAtEnd() {
        // Tabs: base(idx=0), 3/10(idx=1), 3/8(idx=2)
        // Insert 3/5 → no older tab exists, so right after last date tab
        List<String> tabNames = Arrays.asList("base", "3/10", "3/8");
        List<Integer> tabIndices = Arrays.asList(0, 1, 2);

        int result = SheetsEntryRepository.findTabInsertIndex(
                tabNames, tabIndices, "3/5", 0);

        assertEquals(3, result); // after 3/8
    }

    @Test
    public void shouldInsertAfterBaseWhenNoDateTabs() {
        // Only base tab exists
        List<String> tabNames = Arrays.asList("base");
        List<Integer> tabIndices = Arrays.asList(0);

        int result = SheetsEntryRepository.findTabInsertIndex(
                tabNames, tabIndices, "3/14", 0);

        assertEquals(1, result); // right after base
    }

    @Test
    public void shouldHandleNonDateTabsInSheet() {
        // Tabs: Wt(idx=0), List(idx=1), base(idx=2), 3/10(idx=3), 3/8(idx=4)
        // Insert 3/9 → should go before 3/8, at index 4
        List<String> tabNames = Arrays.asList("Wt", "List", "base", "3/10", "3/8");
        List<Integer> tabIndices = Arrays.asList(0, 1, 2, 3, 4);

        int result = SheetsEntryRepository.findTabInsertIndex(
                tabNames, tabIndices, "3/9", 2);

        assertEquals(4, result); // before 3/8
    }

    @Test
    public void shouldHandleCrossMonthDates() {
        // Tabs: base(idx=0), 3/2(idx=1), 2/28(idx=2), 2/15(idx=3)
        // Insert 3/1 → should go before 2/28 at index 2
        List<String> tabNames = Arrays.asList("base", "3/2", "2/28", "2/15");
        List<Integer> tabIndices = Arrays.asList(0, 1, 2, 3);

        int result = SheetsEntryRepository.findTabInsertIndex(
                tabNames, tabIndices, "3/1", 0);

        assertEquals(2, result); // before 2/28
    }

    // --- Tab name format tests ---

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
    public void shouldFormatPastDate() {
        // February 14 → "2/14" (for date picker selecting past dates)
        String result = SheetsEntryRepository.formatTabName(2026, 2, 14);

        assertEquals("2/14", result);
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
        SheetsEntryRepository.InsertRowResult result = repo.findInsertRow(values, "Lunch");

        assertEquals(3, result.row); // 1-indexed: row 3 is the Lunch header row
        assertFalse(result.needsNewRow);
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
        SheetsEntryRepository.InsertRowResult result = repo.findInsertRow(values, "Lunch");

        assertEquals(4, result.row); // next empty row after occupied Lunch header
        assertFalse(result.needsNewRow);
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
        SheetsEntryRepository.InsertRowResult result = repo.findInsertRow(values, "Lunch");

        assertEquals(3, result.row); // insert before Snack 2
        assertTrue(result.needsNewRow); // section is full, must insert a row first
    }

    @Test
    public void shouldNotNeedNewRowWhenSectionHasSpace() {
        // Lunch header with empty B/C — has space
        List<List<Object>> values = Arrays.asList(
            Arrays.asList("Lunch"),
            Arrays.asList("Snack 2")
        );

        SheetsEntryRepository repo = new SheetsEntryRepository(null, null);
        SheetsEntryRepository.InsertRowResult result = repo.findInsertRow(values, "Lunch");

        assertEquals(1, result.row);
        assertFalse(result.needsNewRow);
    }

    @Test
    public void shouldNeedNewRowWhenAllRowsInSectionOccupied() {
        // Snack 1 section completely full with 5 items, next header is Lunch
        List<List<Object>> values = Arrays.asList(
            Arrays.asList("Snack 1", "Apple", 1.0),
            Arrays.asList("", "Yogurt", 1.0),
            Arrays.asList("", "Granola Bar", 1.0),
            Arrays.asList("", "Almonds", 0.5),
            Arrays.asList("", "Banana", 1.0),
            Arrays.asList("Lunch")
        );

        SheetsEntryRepository repo = new SheetsEntryRepository(null, null);
        SheetsEntryRepository.InsertRowResult result = repo.findInsertRow(values, "Snack 1");

        assertEquals(6, result.row); // position of Lunch header
        assertTrue(result.needsNewRow); // must insert row before Lunch
    }

    @Test
    public void shouldNotNeedNewRowWhenEmptyRowExists() {
        // Snack 1 has items but also an empty row
        List<List<Object>> values = Arrays.asList(
            Arrays.asList("Snack 1", "Apple", 1.0),
            Arrays.asList("", "Yogurt", 1.0),
            Arrays.asList("", "", ""),  // empty row — space available
            Arrays.asList("Lunch")
        );

        SheetsEntryRepository repo = new SheetsEntryRepository(null, null);
        SheetsEntryRepository.InsertRowResult result = repo.findInsertRow(values, "Snack 1");

        assertEquals(3, result.row);
        assertFalse(result.needsNewRow);
    }

    @Test
    public void shouldNeedNewRowWhenLastSectionIsFull() {
        // Snack 3 is the last section and is full (no next header)
        List<List<Object>> values = Arrays.asList(
            Arrays.asList("Snack 3", "Cookie", 1.0),
            Arrays.asList("", "Ice Cream", 0.5)
        );

        SheetsEntryRepository repo = new SheetsEntryRepository(null, null);
        SheetsEntryRepository.InsertRowResult result = repo.findInsertRow(values, "Snack 3");

        assertEquals(3, result.row); // append after last row
        assertFalse(result.needsNewRow); // appending, no need to shift
    }
}
