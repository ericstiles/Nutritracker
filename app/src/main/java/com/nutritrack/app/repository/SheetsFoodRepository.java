package com.nutritrack.app.repository;

import android.content.Context;
import android.util.Log;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.NewFoodListEntry;
import com.nutritrack.app.ui.SettingsActivity;
import com.nutritrack.app.util.FoodListCache;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Collections;
import java.util.List;

public class SheetsFoodRepository implements FoodRepository {

    private static final String SHEETS_FOOD_REPO = "SheetsFoodRepo";
    private static final String FOOD_LIST_RANGE = "List!A2:J";

    private final Context context;
    private final GoogleAccountCredential credential;
    private List<Food> foodList;

    public SheetsFoodRepository(Context context, GoogleAccountCredential credential) {
        this.context = context;
        this.credential = credential;
        this.foodList = FoodListCache.load(context);
        Log.d(SHEETS_FOOD_REPO, "init: loaded " + foodList.size() + " foods from cache");
    }

    @Override
    public List<Food> getFoodList() {
        return Collections.unmodifiableList(foodList);
    }

    @Override
    public void refreshFoodList() throws Exception {
        String spreadsheetId = SettingsActivity.getSpreadsheetId(context);
        Log.d(SHEETS_FOOD_REPO, "refreshFoodList: spreadsheetId=" + spreadsheetId);
        if (spreadsheetId == null || spreadsheetId.isEmpty()) {
            Log.e(SHEETS_FOOD_REPO, "refreshFoodList: no spreadsheet ID configured");
            throw new IllegalStateException("Spreadsheet ID not configured. Please set it in Settings.");
        }

        Sheets sheetsService = new Sheets.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance(),
                credential)
                .setApplicationName("NutriTrack")
                .build();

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
        String spreadsheetId = SettingsActivity.getSpreadsheetId(context);
        if (spreadsheetId == null || spreadsheetId.isEmpty()) {
            throw new IllegalStateException("Spreadsheet ID not configured");
        }

        Sheets sheetsService = new Sheets.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance(),
                credential)
                .setApplicationName("NutriTrack")
                .build();

        double fatCalories = entry.getTotalFat() * 9;
        List<Object> row = new ArrayList<>();
        row.add(entry.getName());
        row.add(entry.getServingSize());
        row.add(0.0);
        row.add(entry.getMeasurement());
        row.add(entry.getCalories());
        row.add(fatCalories);
        row.add(entry.getProtein());
        row.add(entry.getFiber());
        row.add(entry.getCarbohydrates());

        ValueRange body = new ValueRange();
        body.setValues(Collections.singletonList(row));

        sheetsService.spreadsheets().values()
                .append(spreadsheetId, "List!A:J", body)
                .setValueInputOption("RAW")
                .execute();

        Log.d(SHEETS_FOOD_REPO, "addFoodToList: appended '" + entry.getName() + "' to List tab");
    }

    public static Food parseRow(List<Object> row) {
        // Supports two layouts (column D "Default" added between ServingSize and ServingUnit):
        // 10-column: Name, Category, ServingSize, Default, ServingUnit, Calories, FatCal, Protein, Fiber, Carbs
        //  9-column: Name,           ServingSize, Default, ServingUnit, Calories, FatCal, Protein, Fiber, Carbs
        if (row == null || row.size() < 9) {
            return null;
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
