package com.nutritrack.app.repository;

import android.content.Context;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.ui.SettingsActivity;
import com.nutritrack.app.util.FoodListCache;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SheetsFoodRepository implements FoodRepository {

    private static final String FOOD_LIST_RANGE = "List!A2:H";

    private final Context context;
    private final GoogleAccountCredential credential;
    private List<Food> foodList;

    public SheetsFoodRepository(Context context, GoogleAccountCredential credential) {
        this.context = context;
        this.credential = credential;
        this.foodList = FoodListCache.load(context);
    }

    @Override
    public List<Food> getFoodList() {
        return Collections.unmodifiableList(foodList);
    }

    @Override
    public void refreshFoodList() throws Exception {
        String spreadsheetId = SettingsActivity.getSpreadsheetId(context);
        if (spreadsheetId == null || spreadsheetId.isEmpty()) {
            throw new IllegalStateException("Spreadsheet ID not configured. Please set it in Settings.");
        }

        Sheets sheetsService = new Sheets.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance(),
                credential)
                .setApplicationName("NutriTrack")
                .build();

        ValueRange response = sheetsService.spreadsheets().values()
                .get(spreadsheetId, FOOD_LIST_RANGE)
                .execute();

        List<List<Object>> values = response.getValues();
        if (values == null || values.isEmpty()) {
            throw new IllegalStateException("The 'List' tab appears to be empty. Please check your spreadsheet.");
        }

        // Validate that rows have at least 8 columns (T040)
        List<Object> firstRow = values.get(0);
        if (firstRow.size() < 8) {
            throw new IllegalStateException(
                    "Unexpected spreadsheet structure. Expected at least 8 columns in 'List' tab but found "
                    + firstRow.size() + ".");
        }

        foodList = parseRows(values);
        FoodListCache.save(context, foodList);
    }

    public static Food parseRow(List<Object> row) {
        if (row == null || row.size() < 8) {
            return null;
        }

        try {
            String name = String.valueOf(row.get(0));
            double servingSize = toDouble(row.get(1));
            String servingUnit = String.valueOf(row.get(2));
            double calories = toDouble(row.get(3));
            double fatCalories = toDouble(row.get(4));
            double protein = toDouble(row.get(5));
            double fiber = toDouble(row.get(6));
            double carbs = toDouble(row.get(7));

            return new Food(name, servingSize, servingUnit, calories, fatCalories, protein, fiber, carbs);
        } catch (NumberFormatException e) {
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
}
