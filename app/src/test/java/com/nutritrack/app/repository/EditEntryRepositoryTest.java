package com.nutritrack.app.repository;

import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.SheetEntry;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EditEntryRepositoryTest {

    // --- getEntries / parseEntries tests ---

    @Test
    public void shouldParseEntriesFromMultipleMealSections() {
        List<List<Object>> values = Arrays.asList(
            Arrays.asList("Breakfast", "Eggs", 2.0),
            Arrays.asList("", "Toast", 1.0),
            Arrays.asList("Snack 1"),
            Arrays.asList("Lunch", "Sandwich", 1.5),
            Arrays.asList("Snack 2"),
            Arrays.asList("Dinner", "Steak", 1.0),
            Arrays.asList("Snack 3")
        );

        SheetsEntryRepository repo = new SheetsEntryRepository(null, null);
        List<SheetEntry> entries = repo.parseEntries(values);

        assertEquals(4, entries.size());

        // Breakfast entries
        assertEquals("Eggs", entries.get(0).getFoodName());
        assertEquals(2.0, entries.get(0).getServingCount(), 0.001);
        assertEquals(MealCategory.BREAKFAST, entries.get(0).getMealCategory());
        assertEquals(0, entries.get(0).getRowIndex());

        assertEquals("Toast", entries.get(1).getFoodName());
        assertEquals(1.0, entries.get(1).getServingCount(), 0.001);
        assertEquals(MealCategory.BREAKFAST, entries.get(1).getMealCategory());
        assertEquals(1, entries.get(1).getRowIndex());

        // Lunch entry
        assertEquals("Sandwich", entries.get(2).getFoodName());
        assertEquals(1.5, entries.get(2).getServingCount(), 0.001);
        assertEquals(MealCategory.LUNCH, entries.get(2).getMealCategory());
        assertEquals(3, entries.get(2).getRowIndex());

        // Dinner entry
        assertEquals("Steak", entries.get(3).getFoodName());
        assertEquals(1.0, entries.get(3).getServingCount(), 0.001);
        assertEquals(MealCategory.DINNER, entries.get(3).getMealCategory());
        assertEquals(5, entries.get(3).getRowIndex());
    }

    @Test
    public void shouldSkipEmptySections() {
        List<List<Object>> values = Arrays.asList(
            Arrays.asList("Breakfast"),
            Arrays.asList("Snack 1"),
            Arrays.asList("Lunch", "Sandwich", 1.0),
            Arrays.asList("Snack 2"),
            Arrays.asList("Dinner"),
            Arrays.asList("Snack 3")
        );

        SheetsEntryRepository repo = new SheetsEntryRepository(null, null);
        List<SheetEntry> entries = repo.parseEntries(values);

        assertEquals(1, entries.size());
        assertEquals("Sandwich", entries.get(0).getFoodName());
        assertEquals(MealCategory.LUNCH, entries.get(0).getMealCategory());
    }

    @Test
    public void shouldReturnEmptyListWhenNoEntries() {
        List<List<Object>> values = Arrays.asList(
            Arrays.asList("Breakfast"),
            Arrays.asList("Snack 1"),
            Arrays.asList("Lunch"),
            Arrays.asList("Snack 2"),
            Arrays.asList("Dinner"),
            Arrays.asList("Snack 3")
        );

        SheetsEntryRepository repo = new SheetsEntryRepository(null, null);
        List<SheetEntry> entries = repo.parseEntries(values);

        assertEquals(0, entries.size());
    }

    @Test
    public void shouldCaptureCorrectRowIndexForEachEntry() {
        List<List<Object>> values = Arrays.asList(
            Arrays.asList("Breakfast", "Eggs", 2.0),       // row 0
            Arrays.asList("Snack 1"),                       // row 1
            Arrays.asList("Lunch"),                         // row 2
            Arrays.asList("Snack 2"),                       // row 3
            Arrays.asList("Dinner", "Chicken", 1.0),       // row 4
            Arrays.asList("", "Rice", 1.5),                 // row 5
            Arrays.asList("Snack 3", "Cookie", 1.0)        // row 6
        );

        SheetsEntryRepository repo = new SheetsEntryRepository(null, null);
        List<SheetEntry> entries = repo.parseEntries(values);

        assertEquals(4, entries.size());
        assertEquals(0, entries.get(0).getRowIndex());  // Eggs
        assertEquals(4, entries.get(1).getRowIndex());  // Chicken
        assertEquals(5, entries.get(2).getRowIndex());  // Rice
        assertEquals(6, entries.get(3).getRowIndex());  // Cookie
    }

    @Test
    public void shouldHandleRowsWithEmptyFoodName() {
        // Rows where column B exists but is empty should be skipped
        List<List<Object>> values = Arrays.asList(
            Arrays.asList("Breakfast", "Eggs", 2.0),
            Arrays.asList("", "", ""),  // cleared entry — should skip
            Arrays.asList("Snack 1")
        );

        SheetsEntryRepository repo = new SheetsEntryRepository(null, null);
        List<SheetEntry> entries = repo.parseEntries(values);

        assertEquals(1, entries.size());
        assertEquals("Eggs", entries.get(0).getFoodName());
    }

    @Test
    public void shouldParseServingCountAsDouble() {
        List<List<Object>> values = Arrays.asList(
            Arrays.asList("Breakfast", "Eggs", "2.5"),  // serving as String
            Arrays.asList("Snack 1")
        );

        SheetsEntryRepository repo = new SheetsEntryRepository(null, null);
        List<SheetEntry> entries = repo.parseEntries(values);

        assertEquals(1, entries.size());
        assertEquals(2.5, entries.get(0).getServingCount(), 0.001);
    }

    @Test
    public void shouldHandleNullValues() {
        SheetsEntryRepository repo = new SheetsEntryRepository(null, null);
        List<SheetEntry> entries = repo.parseEntries(null);

        assertEquals(0, entries.size());
    }
}
