package com.nutritrack.app.repository;

import org.junit.Test;

import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.NewFoodListEntry;
import com.nutritrack.app.model.SheetEntry;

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
        List<String> tabNames = Arrays.asList("Base", "3/13", "3/12");
        List<Integer> tabIndices = Arrays.asList(0, 1, 2);

        int result = SheetsEntryRepository.findTabInsertIndex(
                tabNames, tabIndices, "3/14", 0);

        assertEquals(1, result); // right after base
    }

    @Test
    public void shouldInsertOlderDateBeforeFirstOlderTab() {
        // Tabs: base(idx=0), 3/10(idx=1), 3/8(idx=2), 3/5(idx=3)
        // Insert 3/7 → should go before 3/5 (first tab older than 3/7), so at index 3
        List<String> tabNames = Arrays.asList("Base", "3/10", "3/8", "3/5");
        List<Integer> tabIndices = Arrays.asList(0, 1, 2, 3);

        int result = SheetsEntryRepository.findTabInsertIndex(
                tabNames, tabIndices, "3/7", 0);

        assertEquals(3, result); // before 3/5
    }

    @Test
    public void shouldInsertBetweenExistingDates() {
        // Tabs: base(idx=0), 3/10(idx=1), 3/5(idx=2), 3/1(idx=3)
        // Insert 3/3 → should go before 3/1 at index 3
        List<String> tabNames = Arrays.asList("Base", "3/10", "3/5", "3/1");
        List<Integer> tabIndices = Arrays.asList(0, 1, 2, 3);

        int result = SheetsEntryRepository.findTabInsertIndex(
                tabNames, tabIndices, "3/3", 0);

        assertEquals(3, result); // before 3/1
    }

    @Test
    public void shouldInsertOldestDateAtEnd() {
        // Tabs: base(idx=0), 3/10(idx=1), 3/8(idx=2)
        // Insert 3/5 → no older tab exists, so right after last date tab
        List<String> tabNames = Arrays.asList("Base", "3/10", "3/8");
        List<Integer> tabIndices = Arrays.asList(0, 1, 2);

        int result = SheetsEntryRepository.findTabInsertIndex(
                tabNames, tabIndices, "3/5", 0);

        assertEquals(3, result); // after 3/8
    }

    @Test
    public void shouldInsertAfterBaseWhenNoDateTabs() {
        // Only base tab exists
        List<String> tabNames = Arrays.asList("Base");
        List<Integer> tabIndices = Arrays.asList(0);

        int result = SheetsEntryRepository.findTabInsertIndex(
                tabNames, tabIndices, "3/14", 0);

        assertEquals(1, result); // right after base
    }

    @Test
    public void shouldHandleNonDateTabsInSheet() {
        // Tabs: Wt(idx=0), List(idx=1), base(idx=2), 3/10(idx=3), 3/8(idx=4)
        // Insert 3/9 → should go before 3/8, at index 4
        List<String> tabNames = Arrays.asList("Wt", "List", "Base", "3/10", "3/8");
        List<Integer> tabIndices = Arrays.asList(0, 1, 2, 3, 4);

        int result = SheetsEntryRepository.findTabInsertIndex(
                tabNames, tabIndices, "3/9", 2);

        assertEquals(4, result); // before 3/8
    }

    @Test
    public void shouldHandleCrossMonthDates() {
        // Tabs: base(idx=0), 3/2(idx=1), 2/28(idx=2), 2/15(idx=3)
        // Insert 3/1 → should go before 2/28 at index 2
        List<String> tabNames = Arrays.asList("Base", "3/2", "2/28", "2/15");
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

    // --- Add food to list row format tests ---

    @Test
    public void shouldProduceCorrect17ElementRowForFoodList() {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Banana", "Fruit", 1.0, "Medium",
                105, 1.3, 0.4, 0.1, 24, 27, 3.1, 14, 0, 1, 422);

        List<Object> row = entry.toRowValues();

        assertEquals(17, row.size());
        assertEquals("Banana", row.get(0));     // A: Food Name
        assertEquals("Fruit", row.get(1));      // B: Category
        assertEquals(1.0, row.get(2));          // C: Serving
        assertEquals(1.0, row.get(3));          // D: Default (mirrors Serving)
        assertEquals("Medium", row.get(4));     // E: Measurement
        assertEquals(105.0, row.get(5));        // F: Calories
        assertEquals(0.4 * 9, (double) row.get(6), 0.001); // G: Fat Calories = totalFat × 9
        assertEquals(1.3, row.get(7));          // H: Protein
        assertEquals(0.4, row.get(8));          // I: Total Fat
        assertEquals(0.1, row.get(9));          // J: Sat Fat
        assertEquals(24.0, row.get(10));        // K: Net Carbs
        assertEquals(27.0, row.get(11));        // L: Carbohydrates
        assertEquals(3.1, row.get(12));         // M: Fiber
        assertEquals(14.0, row.get(13));        // N: Sugar
        assertEquals(0.0, row.get(14));         // O: Cholesterol
        assertEquals(1.0, row.get(15));         // P: Sodium
        assertEquals(422.0, row.get(16));       // Q: Potassium
    }

    @Test
    public void shouldComputeFatCaloriesNotAcceptUserInput() {
        // Even though constructor receives protein=6 in the protein slot,
        // fatCalories should always be totalFat × 9, not a user-entered value
        NewFoodListEntry entry = new NewFoodListEntry(
                "Test", "Cat", 1.0, "unit",
                100, 10, 5.0, 2.0, 0, 0, 0, 0, 0, 0, 0);

        // totalFat is 5.0, so fatCalories should be 45.0
        assertEquals(45.0, entry.getFatCalories(), 0.001);
        List<Object> row = entry.toRowValues();
        assertEquals(45.0, (double) row.get(6), 0.001); // G: Fat Calories (index 6 with Default at D)
    }

    // --- updateFoodInList scaffold tests ---

    @Test
    public void shouldScaffoldUpdateFoodInListWithSeventeenColumns() {
        // updateFoodInList uses the same toRowValues() as addFoodToList,
        // so the row must have 17 columns with Default (index 3) == servingSize (index 2)
        NewFoodListEntry entry = new NewFoodListEntry(
                "Rice", "Grain", 0.5, "cup",
                206, 4.3, 0.4, 0.1, 44, 45, 0.6, 0, 0, 1, 55);

        List<Object> row = entry.toRowValues();

        assertEquals(17, row.size());
        assertEquals(row.get(2), row.get(3)); // Default (D) must equal Serving (C)
        assertEquals(0.5, row.get(3));        // Default column value
    }

    // --- push nutrition preservation tests ---

    @Test
    public void sheetEntryToFoodEntryForPush_preservesNutritionPerServing() {
        // SheetEntry carries totals: caloriesTotal=200 with servings=2 → 100 cal/serving
        SheetEntry entry = new SheetEntry("Chicken", 2.0, MealCategory.LUNCH, 1,
                200.0, 50.0, 40.0, 10.0, 4.0, 30.0, 24.0, 6.0, 2.0, 0.0, 200.0, 400.0);

        FoodEntry result = SheetsEntryRepository.sheetEntryToFoodEntryForPush(entry);

        assertEquals(100.0, result.getCaloriesPerServing(), 0.001);
        assertEquals(25.0, result.getFatCaloriesPerServing(), 0.001);
        assertEquals(20.0, result.getProteinPerServing(), 0.001);
        assertEquals(3.0, result.getFiberPerServing(), 0.001);
    }

    @Test
    public void pushRoundTrip_preservesFatCalories() {
        // fatCaloriesTotal=284.0, servings=1.0 → fatCaloriesPerServing=284 → row index 4 (col F)
        SheetEntry entry = new SheetEntry("Steak", 1.0, MealCategory.DINNER, 1,
                500.0, 284.0, 40.0, 31.5, 5.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        FoodEntry fe = SheetsEntryRepository.sheetEntryToFoodEntryForPush(entry);
        List<Object> row = SheetsEntryRepository.buildEntryRowValues(fe);
        assertEquals("fatCalories at index 4 (col F)", 284.0, (double) row.get(4), 0.001);
    }

    @Test
    public void sheetEntryToFoodEntryForPush_zeroServings_returnsZeroNutrition() {
        SheetEntry entry = new SheetEntry("Empty", 0.0, MealCategory.BREAKFAST, 1,
                200.0, 50.0, 40.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);

        FoodEntry result = SheetsEntryRepository.sheetEntryToFoodEntryForPush(entry);

        assertEquals(0.0, result.getCaloriesPerServing(), 0.001);
    }

    // --- insertEntry literal nutrition row (B:P) tests ---

    @Test
    public void insertEntry_buildsLiteralNutritionRowValuesForBThroughP() {
        // Per-serving values; servings = 2.0 → each nutrition value is doubled
        FoodEntry entry = new FoodEntry("Banana", 2.0, MealCategory.BREAKFAST,
                105, 3.6, 1.3, 0.4, 0.1, 27, 24, 3.1, 14, 0, 1, 422);

        List<Object> row = SheetsEntryRepository.buildEntryRowValues(entry);

        assertEquals(15, row.size());
        assertEquals("Banana", row.get(0));               // B: food name
        assertEquals(2.0, row.get(1));                    // C: serving count
        assertEquals("", row.get(2));                     // D: unused placeholder
        assertEquals(210.0, (double) row.get(3), 0.001);  // E: calories
        assertEquals(7.2, (double) row.get(4), 0.001);    // F: fat calories
        assertEquals(2.6, (double) row.get(5), 0.001);    // G: protein
        assertEquals(0.8, (double) row.get(6), 0.001);    // H: total fat
        assertEquals(0.2, (double) row.get(7), 0.001);    // I: sat fat
        assertEquals(54.0, (double) row.get(8), 0.001);   // J: carbohydrates
        assertEquals(48.0, (double) row.get(9), 0.001);   // K: net carbs
        assertEquals(28.0, (double) row.get(10), 0.001);  // L: sugar
        assertEquals(0.0, (double) row.get(11), 0.001);   // M: cholesterol
        assertEquals(6.2, (double) row.get(12), 0.001);   // N: fiber
        assertEquals(2.0, (double) row.get(13), 0.001);   // O: sodium
        assertEquals(844.0, (double) row.get(14), 0.001); // P: potassium
    }

    @Test
    public void buildEntryRowValues_foodEntry_returnsTotalsDirectlyForBThroughO() {
        // FoodEntry stores per-serving values; buildEntryRowValues multiplies by servings
        FoodEntry entry = new FoodEntry("Banana", 2.0, MealCategory.BREAKFAST,
                105.0, 3.6, 1.3, 0.4, 0.1, 27.0, 24.0, 3.1, 14.0, 0.0, 1.0, 422.0);

        List<Object> row = SheetsEntryRepository.buildEntryRowValues(entry);

        assertEquals(15, row.size());
        assertEquals("Banana", row.get(0));               // B: food name
        assertEquals(2.0, row.get(1));                    // C: serving count
        assertEquals("", row.get(2));                     // D: unused placeholder
        assertEquals(210.0, (double) row.get(3), 0.001);  // E: calories (105*2)
        assertEquals(7.2, (double) row.get(4), 0.001);    // F: fat calories (3.6*2)
        assertEquals(2.6, (double) row.get(5), 0.001);    // G: protein (1.3*2)
        assertEquals(0.8, (double) row.get(6), 0.001);    // H: total fat (0.4*2)
        assertEquals(0.2, (double) row.get(7), 0.001);    // I: sat fat (0.1*2)
        assertEquals(54.0, (double) row.get(8), 0.001);   // J: carbohydrates (27*2)
        assertEquals(48.0, (double) row.get(9), 0.001);   // K: net carbs (24*2)
        assertEquals(28.0, (double) row.get(10), 0.001);  // L: sugar (14*2)
        assertEquals(0.0, (double) row.get(11), 0.001);   // M: cholesterol (0*2)
        assertEquals(6.2, (double) row.get(12), 0.001);   // N: fiber (3.1*2)
        assertEquals(2.0, (double) row.get(13), 0.001);   // O: sodium (1*2)
        assertEquals(844.0, (double) row.get(14), 0.001); // P: potassium (422*2)
    }
}
