package com.nutritrack.app.repository;

import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.AppendValuesResponse;
import com.google.api.services.sheets.v4.model.BatchUpdateSpreadsheetResponse;
import com.google.api.services.sheets.v4.model.BatchUpdateSpreadsheetRequest;
import com.google.api.services.sheets.v4.model.DeleteDimensionRequest;
import com.google.api.services.sheets.v4.model.DimensionRange;
import com.google.api.services.sheets.v4.model.GridRange;
import com.google.api.services.sheets.v4.model.Request;
import com.google.api.services.sheets.v4.model.Sheet;
import com.google.api.services.sheets.v4.model.SheetProperties;
import com.google.api.services.sheets.v4.model.SortRangeRequest;
import com.google.api.services.sheets.v4.model.SortSpec;
import com.google.api.services.sheets.v4.model.Spreadsheet;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.NewFoodListEntry;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.StrictStubs.class)
public class SheetsFoodRepositoryTest {

    // New 9-column layout (no Category): Name, ServingSize, Default, ServingUnit, Calories, FatCal, Protein, Fiber, Carbs
    // New 10-column layout (with Category): Name, Category, ServingSize, Default, ServingUnit, Calories, FatCal, Protein, Fiber, Carbs

    // ─── mocks ──────────────────────────────────────────────────────────────────

    @Mock Sheets mockSheets;
    @Mock Sheets.Spreadsheets mockSpreadsheets;
    @Mock Sheets.Spreadsheets.Get spreadsheetGet;
    @Mock Sheets.Spreadsheets.BatchUpdate mockBatchUpdate;
    @Mock Sheets.Spreadsheets.Values mockValues;
    @Mock Sheets.Spreadsheets.Values.Get mockValuesGet;

    private static final String SPREADSHEET_ID = "spreadsheet-id";

    private SheetsFoodRepository repo;

    @Before
    public void setUp() throws Exception {
        repo = new SheetsFoodRepository(mockSheets, SPREADSHEET_ID);
        when(mockSheets.spreadsheets()).thenReturn(mockSpreadsheets);
        when(mockSpreadsheets.get(anyString())).thenReturn(spreadsheetGet);
        when(spreadsheetGet.setFields(anyString())).thenReturn(spreadsheetGet);
        when(mockSpreadsheets.values()).thenReturn(mockValues);
    }

    private Spreadsheet spreadsheetWithSheet(String title, int sheetId) {
        SheetProperties props = new SheetProperties().setTitle(title).setSheetId(sheetId);
        Sheet sheet = new Sheet().setProperties(props);
        return new Spreadsheet().setSheets(Collections.singletonList(sheet));
    }

    @Test
    public void sortFoodListByName_callsBatchUpdateWithSortRangeRequest() throws Exception {
        when(spreadsheetGet.execute()).thenReturn(spreadsheetWithSheet("List", 42));
        when(mockSpreadsheets.batchUpdate(anyString(), any())).thenReturn(mockBatchUpdate);
        when(mockBatchUpdate.execute()).thenReturn(new BatchUpdateSpreadsheetResponse());

        repo.sortFoodListByName(mockSheets, SPREADSHEET_ID);

        ArgumentCaptor<BatchUpdateSpreadsheetRequest> captor =
                ArgumentCaptor.forClass(BatchUpdateSpreadsheetRequest.class);
        verify(mockSpreadsheets).batchUpdate(eq(SPREADSHEET_ID), captor.capture());

        BatchUpdateSpreadsheetRequest request = captor.getValue();
        assertEquals(1, request.getRequests().size());
        SortRangeRequest sortReq = request.getRequests().get(0).getSortRange();
        assertNotNull(sortReq);
        GridRange range = sortReq.getRange();
        assertEquals(42, (int) range.getSheetId());
        assertEquals(1, (int) range.getStartRowIndex());
        assertEquals(0, (int) range.getStartColumnIndex());
        assertEquals(17, (int) range.getEndColumnIndex());
        assertEquals(1, sortReq.getSortSpecs().size());
        SortSpec spec = sortReq.getSortSpecs().get(0);
        assertEquals(0, (int) spec.getDimensionIndex());
        assertEquals("ASCENDING", spec.getSortOrder());
    }

    @Test
    public void sortFoodListByName_swallowsExceptionWhenBatchUpdateFails() throws Exception {
        when(spreadsheetGet.execute()).thenReturn(spreadsheetWithSheet("List", 42));
        when(mockSpreadsheets.batchUpdate(anyString(), any())).thenReturn(mockBatchUpdate);
        when(mockBatchUpdate.execute()).thenThrow(new IOException("network error"));

        repo.sortFoodListByName(mockSheets, SPREADSHEET_ID);
        // no exception expected — batchUpdate failures are swallowed inside sortFoodListByName
    }

    @Test(expected = IllegalStateException.class)
    public void sortFoodListByName_throwsWhenListTabNotFound() throws Exception {
        when(spreadsheetGet.execute()).thenReturn(spreadsheetWithSheet("Other", 99));

        repo.sortFoodListByName(mockSheets, SPREADSHEET_ID);
    }

    // ─── addFoodToList tests ────────────────────────────────────────────────────

    private void stubAppendAndSort() throws Exception {
        Sheets.Spreadsheets.Values.Append mockAppend = mock(Sheets.Spreadsheets.Values.Append.class);
        when(mockValues.append(eq(SPREADSHEET_ID), eq("List!A:Q"), any(ValueRange.class))).thenReturn(mockAppend);
        when(mockAppend.setValueInputOption("RAW")).thenReturn(mockAppend);
        when(mockAppend.execute()).thenReturn(new AppendValuesResponse());

        when(spreadsheetGet.execute()).thenReturn(spreadsheetWithSheet("List", 42));
        when(mockSpreadsheets.batchUpdate(anyString(), any())).thenReturn(mockBatchUpdate);
        when(mockBatchUpdate.execute()).thenReturn(new BatchUpdateSpreadsheetResponse());
    }

    @Test
    public void addFoodToList_appendsFullSeventeenColumnRowInCorrectOrder() throws Exception {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Test Food", "Snacks", 50.0, "g",
                200.0, 10.0, 8.0, 2.0,
                15.0, 20.0, 3.0, 5.0,
                30.0, 400.0, 350.0);

        stubAppendAndSort();

        repo.addFoodToList(entry);

        ArgumentCaptor<ValueRange> captor = ArgumentCaptor.forClass(ValueRange.class);
        verify(mockValues).append(eq(SPREADSHEET_ID), eq("List!A:Q"), captor.capture());
        assertEquals(entry.toRowValues(), captor.getValue().getValues().get(0));
    }

    @Test
    public void addFoodToList_writesZeroForUnsetOptionalFields() throws Exception {
        NewFoodListEntry entry = new NewFoodListEntry(
                "Partial Food", "Snacks", 30.0, "g",
                150.0, 5.0, 4.0, 1.0,
                10.0, 12.0, 2.0, 0.0,
                0.0, 0.0, 0.0);

        stubAppendAndSort();

        repo.addFoodToList(entry);

        ArgumentCaptor<ValueRange> captor = ArgumentCaptor.forClass(ValueRange.class);
        verify(mockValues).append(eq(SPREADSHEET_ID), eq("List!A:Q"), captor.capture());
        List<Object> capturedRow = captor.getValue().getValues().get(0);

        assertEquals(entry.toRowValues(), capturedRow);
        // N=Sugar, O=Cholesterol, P=Sodium, Q=Potassium left unset → 0.0
        assertEquals(0.0, (Double) capturedRow.get(13), 0.001);
        assertEquals(0.0, (Double) capturedRow.get(14), 0.001);
        assertEquals(0.0, (Double) capturedRow.get(15), 0.001);
        assertEquals(0.0, (Double) capturedRow.get(16), 0.001);
        // non-zero columns retain their values/positions
        assertEquals("Partial Food", capturedRow.get(0));
        assertEquals(150.0, (Double) capturedRow.get(5), 0.001);
    }

    // ─── parseRow / parseRows tests ─────────────────────────────────────────────

    @Test
    public void shouldParseValidRowIntoFood() {
        List<Object> row = Arrays.asList(
            "Banana", 1.0, "1", "Medium", 105.0, 3.0, 1.3, 3.1, 27.0
        );

        Food food = SheetsFoodRepository.parseRow(row);

        assertNotNull(food);
        assertEquals("Banana", food.getName());
        assertEquals(1.0, food.getServingSize(), 0.001);
        assertEquals("Medium", food.getServingUnit());
        assertEquals(105.0, food.getCalories(), 0.001);
        assertEquals(3.0, food.getFatCalories(), 0.001);
        assertEquals(1.3, food.getProtein(), 0.001);
        assertEquals(3.1, food.getFiber(), 0.001);
        assertEquals(27.0, food.getCarbs(), 0.001);
    }

    @Test
    public void shouldParseStringNumbersIntoDoubles() {
        List<Object> row = Arrays.asList(
            "Egg - Medium", "1", "1", "Whole", "80", "50", "6", "0", "1"
        );

        Food food = SheetsFoodRepository.parseRow(row);

        assertNotNull(food);
        assertEquals("Egg - Medium", food.getName());
        assertEquals(1.0, food.getServingSize(), 0.001);
        assertEquals("Whole", food.getServingUnit());
        assertEquals(80.0, food.getCalories(), 0.001);
        assertEquals(50.0, food.getFatCalories(), 0.001);
        assertEquals(6.0, food.getProtein(), 0.001);
        assertEquals(0.0, food.getFiber(), 0.001);
        assertEquals(1.0, food.getCarbs(), 0.001);
    }

    @Test
    public void shouldReturnNullForRowWithTooFewColumns() {
        List<Object> row = Arrays.asList("Banana", 1.0, "Medium");

        Food food = SheetsFoodRepository.parseRow(row);

        assertNull(food);
    }

    @Test
    public void shouldParseMultipleRows() {
        List<List<Object>> rows = Arrays.asList(
            Arrays.asList("Banana", 1.0, "1", "Medium", 105.0, 3.0, 1.3, 3.1, 27.0),
            Arrays.asList("Egg - Medium", 1.0, "1", "Whole", 80.0, 50.0, 6.0, 0.0, 1.0)
        );

        List<Food> foods = SheetsFoodRepository.parseRows(rows);

        assertEquals(2, foods.size());
        assertEquals("Banana", foods.get(0).getName());
        assertEquals("Egg - Medium", foods.get(1).getName());
    }

    @Test
    public void shouldSkipInvalidRowsWhenParsingMultiple() {
        List<List<Object>> rows = Arrays.asList(
            Arrays.asList("Banana", 1.0, "1", "Medium", 105.0, 3.0, 1.3, 3.1, 27.0),
            Arrays.asList("Bad Row"),
            Arrays.asList("Egg - Medium", 1.0, "1", "Whole", 80.0, 50.0, 6.0, 0.0, 1.0)
        );

        List<Food> foods = SheetsFoodRepository.parseRows(rows);

        assertEquals(2, foods.size());
    }

    @Test
    public void shouldReturnEmptyListForEmptyRows() {
        List<Food> foods = SheetsFoodRepository.parseRows(Collections.emptyList());

        assertNotNull(foods);
        assertTrue(foods.isEmpty());
    }

    @Test
    public void shouldParseTenColumnRowWithCategoryColumn() {
        // Layout: Name, Category, ServingSize, Default, ServingUnit, Calories, FatCal, Protein, Fiber, Carbs
        List<Object> row = Arrays.asList(
            "A1 Steak Sauce Bold & Spicy", "Sauce", 1, "1", "Tablespoon", 20, 0, 0, 0, 3
        );

        Food food = SheetsFoodRepository.parseRow(row);

        assertNotNull(food);
        assertEquals("A1 Steak Sauce Bold & Spicy", food.getName());
        assertEquals(1.0, food.getServingSize(), 0.001);
        assertEquals("Tablespoon", food.getServingUnit());
        assertEquals(20.0, food.getCalories(), 0.001);
        assertEquals(0.0, food.getFatCalories(), 0.001);
        assertEquals(0.0, food.getProtein(), 0.001);
        assertEquals(0.0, food.getFiber(), 0.001);
        assertEquals(3.0, food.getCarbs(), 0.001);
    }

    @Test
    public void shouldParseMultipleTenColumnRows() {
        List<List<Object>> rows = Arrays.asList(
            Arrays.asList("A1 Steak Sauce Bold & Spicy", "Sauce", 1, "1", "Tablespoon", 20, 0, 0, 0, 3),
            Arrays.asList("Banana", "Fruit", 1.0, "1", "Medium", 105.0, 3.0, 1.3, 3.1, 27.0)
        );

        List<Food> foods = SheetsFoodRepository.parseRows(rows);

        assertEquals(2, foods.size());
        assertEquals("A1 Steak Sauce Bold & Spicy", foods.get(0).getName());
        assertEquals("Banana", foods.get(1).getName());
        assertEquals(105.0, foods.get(1).getCalories(), 0.001);
    }

    @Test
    public void shouldReadDefaultColumnValue() {
        // The Default column (index 2 for no-category) is parsed into defaultServings
        List<Object> row = Arrays.asList(
            "Chicken Breast", 4.0, "2", "oz", 187.0, 36.0, 35.0, 0.0, 0.0
        );

        Food food = SheetsFoodRepository.parseRow(row);

        assertNotNull(food);
        assertEquals("Chicken Breast", food.getName());
        assertEquals(4.0, food.getServingSize(), 0.001);
        assertEquals("oz", food.getServingUnit());
        assertEquals(187.0, food.getCalories(), 0.001);
        assertEquals(2.0, food.getDefaultServings(), 0.001);
    }

    @Test
    public void shouldDefaultToZeroWhenDefaultColumnIsBlank() {
        // Blank Default column → defaultServings = 0 (FoodDetailActivity will use 1.0)
        List<Object> row = Arrays.asList(
            "Banana", 1.0, "", "Medium", 105.0, 3.0, 1.3, 3.1, 27.0
        );

        Food food = SheetsFoodRepository.parseRow(row);

        assertNotNull(food);
        assertEquals(0.0, food.getDefaultServings(), 0.001);
    }

    @Test
    public void parseRow_seventeenColumnRowPopulatesAllNutritionFields() {
        // Full A:Q layout: Name, Category, ServingSize, Default, Measurement, Calories,
        // FatCalories, Protein, TotalFat, SatFat, NetCarbs, Carbohydrates, Fiber, Sugar,
        // Cholesterol, Sodium, Potassium
        List<Object> row = Arrays.asList(
            "Test Food", "Snacks", 50.0, 1.5, "g", 200.0,
            72.0, 10.0, 8.0, 2.0, 15.0, 20.0, 3.0, 5.0,
            30.0, 400.0, 350.0
        );

        Food food = SheetsFoodRepository.parseRow(row);

        assertNotNull(food);
        assertEquals("Test Food", food.getName());
        assertEquals(50.0, food.getServingSize(), 0.001);
        assertEquals(1.5, food.getDefaultServings(), 0.001);
        assertEquals("g", food.getServingUnit());
        assertEquals(200.0, food.getCalories(), 0.001);
        assertEquals(72.0, food.getFatCalories(), 0.001);
        assertEquals(10.0, food.getProtein(), 0.001);
        assertEquals(8.0, food.getTotalFat(), 0.001);
        assertEquals(2.0, food.getSatFat(), 0.001);
        assertEquals(15.0, food.getCarbs(), 0.001);
        assertEquals(20.0, food.getCarbohydrates(), 0.001);
        assertEquals(3.0, food.getFiber(), 0.001);
        assertEquals(5.0, food.getSugar(), 0.001);
        assertEquals(30.0, food.getCholesterol(), 0.001);
        assertEquals(400.0, food.getSodium(), 0.001);
        assertEquals(350.0, food.getPotassium(), 0.001);
    }

    // ─── deleteFoodFromList tests ────────────────────────────────────────────────

    private ValueRange columnAWithValues(List<List<Object>> rows) {
        return new ValueRange().setValues((List) rows);
    }

    @Test
    public void deleteFoodFromList_callsBatchUpdateWithCorrectRowIndex() throws Exception {
        // Column A: header + Apple (row 1) + Banana (row 2) + Cherry (row 3)
        List<List<Object>> colA = Arrays.asList(
                Collections.singletonList("Name"),
                Collections.singletonList("Apple"),
                Collections.singletonList("Banana"),
                Collections.singletonList("Cherry"));
        when(mockValues.get(anyString(), eq("List!A:A"))).thenReturn(mockValuesGet);
        when(mockValuesGet.execute()).thenReturn(columnAWithValues(colA));
        when(spreadsheetGet.execute()).thenReturn(spreadsheetWithSheet("List", 42));
        when(mockSpreadsheets.batchUpdate(anyString(), any())).thenReturn(mockBatchUpdate);
        when(mockBatchUpdate.execute()).thenReturn(new BatchUpdateSpreadsheetResponse());

        repo.deleteFoodFromList(mockSheets, SPREADSHEET_ID, "Banana");

        ArgumentCaptor<BatchUpdateSpreadsheetRequest> captor =
                ArgumentCaptor.forClass(BatchUpdateSpreadsheetRequest.class);
        verify(mockSpreadsheets).batchUpdate(eq(SPREADSHEET_ID), captor.capture());

        BatchUpdateSpreadsheetRequest req = captor.getValue();
        assertEquals(1, req.getRequests().size());
        DeleteDimensionRequest delReq = req.getRequests().get(0).getDeleteDimension();
        assertNotNull(delReq);
        DimensionRange range = delReq.getRange();
        assertEquals(42, (int) range.getSheetId());
        assertEquals("ROWS", range.getDimension());
        assertEquals(2, (int) range.getStartIndex());
        assertEquals(3, (int) range.getEndIndex());
    }

    @Test
    public void deleteFoodFromList_returnsWhenFoodNameNotFound() throws Exception {
        List<List<Object>> colA = Arrays.asList(
                Collections.singletonList("Name"),
                Collections.singletonList("Apple"),
                Collections.singletonList("Cherry"));
        when(mockValues.get(anyString(), eq("List!A:A"))).thenReturn(mockValuesGet);
        when(mockValuesGet.execute()).thenReturn(columnAWithValues(colA));

        repo.deleteFoodFromList(mockSheets, SPREADSHEET_ID, "Banana");

        verify(mockSpreadsheets, org.mockito.Mockito.never()).batchUpdate(anyString(), any());
    }

    @Test
    public void deleteFoodFromList_skipsHeaderRowWhenMatching() throws Exception {
        // "Banana" is the header at index 0; "Apple" is the only data row at index 1
        List<List<Object>> colA = Arrays.asList(
                Collections.singletonList("Banana"),
                Collections.singletonList("Apple"));
        when(mockValues.get(anyString(), eq("List!A:A"))).thenReturn(mockValuesGet);
        when(mockValuesGet.execute()).thenReturn(columnAWithValues(colA));

        repo.deleteFoodFromList(mockSheets, SPREADSHEET_ID, "Banana");

        verify(mockSpreadsheets, org.mockito.Mockito.never()).batchUpdate(anyString(), any());
    }
}
