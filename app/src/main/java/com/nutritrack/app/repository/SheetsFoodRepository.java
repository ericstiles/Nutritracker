package com.nutritrack.app.repository;

import android.content.Context;
import android.util.Log;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.BatchUpdateSpreadsheetRequest;
import com.google.api.services.sheets.v4.model.DeleteDimensionRequest;
import com.google.api.services.sheets.v4.model.DimensionRange;
import com.google.api.services.sheets.v4.model.GridRange;
import com.google.api.services.sheets.v4.model.Request;
import com.google.api.services.sheets.v4.model.Sheet;
import com.google.api.services.sheets.v4.model.SortRangeRequest;
import com.google.api.services.sheets.v4.model.SortSpec;
import com.google.api.services.sheets.v4.model.Spreadsheet;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.NewFoodListEntry;
import com.nutritrack.app.util.FoodListCache;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SheetsFoodRepository implements FoodRepository {

    private static final String SHEETS_FOOD_REPO = "SheetsFoodRepo";
    private static final String FOOD_LIST_RANGE = "List!A2:Q";

    private final Context context;
    private final GoogleAccountCredential credential;
    private final String spreadsheetId;
    private final Sheets testSheetsService;
    private List<Food> foodList;

    public SheetsFoodRepository(Context context, GoogleAccountCredential credential, String spreadsheetId) {
        this.context = context;
        this.credential = credential;
        this.spreadsheetId = spreadsheetId;
        this.testSheetsService = null;
        this.foodList = FoodListCache.load(context);
        Log.d(SHEETS_FOOD_REPO, "init: loaded " + foodList.size() + " foods from cache");
    }

    /** Test constructor — accepts a pre-built Sheets mock; skips Android initialization. */
    SheetsFoodRepository(Sheets sheetsService, String spreadsheetId) {
        this.context = null;
        this.credential = null;
        this.spreadsheetId = spreadsheetId;
        this.testSheetsService = sheetsService;
        this.foodList = Collections.emptyList();
    }

    private Sheets buildSheetsService() {
        if (testSheetsService != null) {
            return testSheetsService;
        }
        return new Sheets.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance(),
                credential)
                .setApplicationName("NutriTrack")
                .build();
    }

    @Override
    public List<Food> getFoodList() {
        return Collections.unmodifiableList(foodList);
    }

    @Override
    public void refreshFoodList() throws Exception {
        Log.d(SHEETS_FOOD_REPO, "refreshFoodList: spreadsheetId=" + spreadsheetId);
        Sheets sheetsService = buildSheetsService();

        Log.d(SHEETS_FOOD_REPO, "refreshFoodList: calling Sheets API values.get(spreadsheetId=" + spreadsheetId + ", range=" + FOOD_LIST_RANGE + ")");
        ValueRange response = sheetsService.spreadsheets().values()
                .get(spreadsheetId, FOOD_LIST_RANGE)
                .execute();

        List<List<Object>> values = response.getValues();
        Log.d(SHEETS_FOOD_REPO, "refreshFoodList: API returned " + (values == null ? "null" : values.size() + " rows"));
        if (values == null || values.isEmpty()) {
            Log.e(SHEETS_FOOD_REPO, "refreshFoodList: List tab is empty");
            throw new IllegalStateException("The 'List' tab appears to be empty. Please check your spreadsheet.");
        }

        // Validate that rows have at least 8 columns (T040)
        List<Object> firstRow = values.get(0);
        Log.d(SHEETS_FOOD_REPO, "refreshFoodList: first row has " + firstRow.size() + " columns, values=" + firstRow);
        if (firstRow.size() < 9) {
            Log.e(SHEETS_FOOD_REPO, "refreshFoodList: unexpected structure, only " + firstRow.size() + " columns");
            throw new IllegalStateException(
                    "Unexpected spreadsheet structure. Expected at least 9 columns in 'List' tab but found "
                    + firstRow.size() + ". Expected: Name, [Category], ServingSize, Default, ServingUnit, Calories, FatCal, Protein, Fiber, Carbs");
        }

        foodList = parseRows(values);
        Log.d(SHEETS_FOOD_REPO, "refreshFoodList: parsed " + foodList.size() + " foods");
    }

    public void addFoodToList(NewFoodListEntry entry) throws Exception {
        Sheets sheetsService = buildSheetsService();

        ValueRange body = new ValueRange();
        body.setValues(Collections.singletonList(entry.toRowValues()));

        sheetsService.spreadsheets().values()
                .append(spreadsheetId, "List!A:Q", body)
                .setValueInputOption("RAW")
                .execute();

        Log.d(SHEETS_FOOD_REPO, "addFoodToList: appended '" + entry.getName() + "' to List tab");

        try {
            sortFoodListByName(sheetsService, spreadsheetId);
            Log.d(SHEETS_FOOD_REPO, "addFoodToList: sorted List tab after appending '" + entry.getName() + "'");
        } catch (Exception e) {
            Log.w(SHEETS_FOOD_REPO, "addFoodToList: sort failed (silent)", e);
        }
    }

    public void deleteFoodFromList(Sheets sheetsService, String spreadsheetId, String foodName) throws Exception {
        ValueRange colA = sheetsService.spreadsheets().values()
                .get(spreadsheetId, "List!A:A")
                .execute();

        List<List<Object>> rows = colA.getValues();
        int rowIndex = -1;
        if (rows != null) {
            for (int i = 1; i < rows.size(); i++) {
                List<Object> row = rows.get(i);
                if (!row.isEmpty() && foodName.equals(String.valueOf(row.get(0)))) {
                    rowIndex = i;
                    break;
                }
            }
        }
        if (rowIndex == -1) {
            Log.d(SHEETS_FOOD_REPO, "deleteFoodFromList: '" + foodName + "' not found in List tab, treating as success");
            return;
        }

        Spreadsheet spreadsheet = sheetsService.spreadsheets()
                .get(spreadsheetId)
                .setFields("sheets.properties")
                .execute();

        Integer listSheetId = null;
        for (Sheet sheet : spreadsheet.getSheets()) {
            if ("List".equals(sheet.getProperties().getTitle())) {
                listSheetId = sheet.getProperties().getSheetId();
                break;
            }
        }
        if (listSheetId == null) {
            throw new IllegalStateException("deleteFoodFromList: 'List' tab not found");
        }

        DeleteDimensionRequest deleteReq = new DeleteDimensionRequest()
                .setRange(new DimensionRange()
                        .setSheetId(listSheetId)
                        .setDimension("ROWS")
                        .setStartIndex(rowIndex)
                        .setEndIndex(rowIndex + 1));

        sheetsService.spreadsheets()
                .batchUpdate(spreadsheetId, new BatchUpdateSpreadsheetRequest()
                        .setRequests(Collections.singletonList(
                                new Request().setDeleteDimension(deleteReq))))
                .execute();

        Log.d(SHEETS_FOOD_REPO, "deleteFoodFromList: deleted row " + rowIndex + " ('" + foodName + "') from List tab");
    }

    void sortFoodListByName(Sheets sheetsService, String spreadsheetId) throws Exception {
        Spreadsheet spreadsheet = sheetsService.spreadsheets()
                .get(spreadsheetId)
                .setFields("sheets.properties")
                .execute();

        Integer listSheetId = null;
        for (Sheet sheet : spreadsheet.getSheets()) {
            if ("List".equals(sheet.getProperties().getTitle())) {
                listSheetId = sheet.getProperties().getSheetId();
                break;
            }
        }
        if (listSheetId == null) {
            throw new IllegalStateException("sortFoodListByName: 'List' tab not found");
        }

        SortRangeRequest sortRequest = new SortRangeRequest()
                .setRange(new GridRange()
                        .setSheetId(listSheetId)
                        .setStartRowIndex(1)
                        .setStartColumnIndex(0)
                        .setEndColumnIndex(17))
                .setSortSpecs(Collections.singletonList(
                        new SortSpec()
                                .setDimensionIndex(0)
                                .setSortOrder("ASCENDING")));

        BatchUpdateSpreadsheetRequest batchRequest = new BatchUpdateSpreadsheetRequest()
                .setRequests(Collections.singletonList(
                        new Request().setSortRange(sortRequest)));

        try {
            sheetsService.spreadsheets()
                    .batchUpdate(spreadsheetId, batchRequest)
                    .execute();
        } catch (IOException e) {
            Log.w(SHEETS_FOOD_REPO, "sortFoodListByName: batchUpdate failed (silent)", e);
        }
    }

    public static Food parseRow(List<Object> row) {
        // Supports three layouts (column D "Default" added between ServingSize and ServingUnit):
        // 17-column: Name, Category, ServingSize, Default, Measurement, Calories, FatCal, Protein,
        //            TotalFat, SatFat, NetCarbs, Carbohydrates, Fiber, Sugar, Cholesterol, Sodium, Potassium
        // 10-column: Name, Category, ServingSize, Default, ServingUnit, Calories, FatCal, Protein, Fiber, Carbs
        //  9-column: Name,           ServingSize, Default, ServingUnit, Calories, FatCal, Protein, Fiber, Carbs
        if (row == null || row.size() < 9) {
            return null;
        }

        if (row.size() >= 17) {
            try {
                String name = String.valueOf(row.get(0));
                double servingSize = toDouble(row.get(2));
                double defaultServings = toDoubleOrZero(row.get(3));
                String servingUnit = String.valueOf(row.get(4));
                double calories = toDouble(row.get(5));
                double fatCalories = toDouble(row.get(6));
                double protein = toDouble(row.get(7));
                double totalFat = toDouble(row.get(8));
                double satFat = toDouble(row.get(9));
                double netCarbs = toDouble(row.get(10));
                double carbohydrates = toDouble(row.get(11));
                double fiber = toDouble(row.get(12));
                double sugar = toDouble(row.get(13));
                double cholesterol = toDouble(row.get(14));
                double sodium = toDouble(row.get(15));
                double potassium = toDouble(row.get(16));

                return new Food(name, servingSize, servingUnit, calories, fatCalories, protein,
                        totalFat, satFat, carbohydrates, netCarbs, fiber, sugar, cholesterol,
                        sodium, potassium, defaultServings, false);
            } catch (NumberFormatException e) {
                Log.w(SHEETS_FOOD_REPO, "parseRow: skipping row with invalid number: " + row);
                return null;
            }
        }

        try {
            int offset = 0;
            if (row.size() >= 10) {
                // Try parsing column 1 as a number; if it fails, there's a category column
                try {
                    toDouble(row.get(1));
                } catch (NumberFormatException e) {
                    offset = 1;
                }
            }

            String name = String.valueOf(row.get(0));
            double servingSize = toDouble(row.get(1 + offset));
            double defaultServings = toDoubleOrZero(row.get(2 + offset));
            String servingUnit = String.valueOf(row.get(3 + offset));
            double calories = toDouble(row.get(4 + offset));
            double fatCalories = toDouble(row.get(5 + offset));
            double protein = toDouble(row.get(6 + offset));
            double fiber = toDouble(row.get(7 + offset));
            double carbs = toDouble(row.get(8 + offset));

            return new Food(name, servingSize, servingUnit, calories, fatCalories, protein, fiber, carbs, defaultServings);
        } catch (NumberFormatException e) {
            Log.w(SHEETS_FOOD_REPO, "parseRow: skipping row with invalid number: " + row);
            return null;
        }
    }

    public static List<Food> parseRows(List<List<Object>> rows) {
        if (rows == null || rows.isEmpty()) {
            return new ArrayList<>();
        }

        List<Food> foods = new ArrayList<>();
        for (List<Object> row : rows) {
            Food food = parseRow(row);
            if (food != null) {
                foods.add(food);
            }
        }
        return foods;
    }

    private static double toDouble(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return Double.parseDouble(String.valueOf(value));
    }

    private static double toDoubleOrZero(Object value) {
        try {
            return toDouble(value);
        } catch (NumberFormatException | NullPointerException e) {
            return 0;
        }
    }
}
