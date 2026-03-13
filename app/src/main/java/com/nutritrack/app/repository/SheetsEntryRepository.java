package com.nutritrack.app.repository;

import android.content.Context;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.BatchUpdateSpreadsheetRequest;
import com.google.api.services.sheets.v4.model.BatchUpdateSpreadsheetResponse;
import com.google.api.services.sheets.v4.model.DuplicateSheetRequest;
import com.google.api.services.sheets.v4.model.Request;
import com.google.api.services.sheets.v4.model.Sheet;
import com.google.api.services.sheets.v4.model.SheetProperties;
import com.google.api.services.sheets.v4.model.Spreadsheet;
import com.google.api.services.sheets.v4.model.UpdateSheetPropertiesRequest;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.ui.SettingsActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

public class SheetsEntryRepository implements EntryRepository {

    private static final int DAILY_TAB_TARGET_INDEX = 4;

    private final Context context;
    private final GoogleAccountCredential credential;

    public SheetsEntryRepository(Context context, GoogleAccountCredential credential) {
        this.context = context;
        this.credential = credential;
    }

    @Override
    public void ensureDailyTabExists(String date) throws Exception {
        Sheets sheetsService = buildSheetsService();
        String spreadsheetId = getSpreadsheetId();

        Spreadsheet spreadsheet = sheetsService.spreadsheets()
                .get(spreadsheetId)
                .execute();

        List<Sheet> sheets = spreadsheet.getSheets();

        // Check if today's tab already exists
        for (Sheet sheet : sheets) {
            if (date.equals(sheet.getProperties().getTitle())) {
                return;
            }
        }

        // Find the "base" tab
        Integer baseSheetId = null;
        for (Sheet sheet : sheets) {
            if ("base".equals(sheet.getProperties().getTitle())) {
                baseSheetId = sheet.getProperties().getSheetId();
                break;
            }
        }

        if (baseSheetId == null) {
            throw new IllegalStateException("A tab named 'base' is required in your spreadsheet.");
        }

        // Duplicate the base tab
        DuplicateSheetRequest duplicateRequest = new DuplicateSheetRequest()
                .setSourceSheetId(baseSheetId)
                .setNewSheetName(date);

        List<Request> requests = new ArrayList<>();
        requests.add(new Request().setDuplicateSheet(duplicateRequest));

        BatchUpdateSpreadsheetRequest batchRequest = new BatchUpdateSpreadsheetRequest()
                .setRequests(requests);

        BatchUpdateSpreadsheetResponse batchResponse = sheetsService.spreadsheets()
                .batchUpdate(spreadsheetId, batchRequest)
                .execute();

        // Get the new sheet's ID from the response
        Integer newSheetId = batchResponse.getReplies().get(0)
                .getDuplicateSheet().getProperties().getSheetId();

        // Move the new tab to the 5th position (index 4)
        SheetProperties moveProps = new SheetProperties()
                .setSheetId(newSheetId)
                .setIndex(DAILY_TAB_TARGET_INDEX);

        UpdateSheetPropertiesRequest moveRequest = new UpdateSheetPropertiesRequest()
                .setProperties(moveProps)
                .setFields("index");

        List<Request> moveRequests = new ArrayList<>();
        moveRequests.add(new Request().setUpdateSheetProperties(moveRequest));

        sheetsService.spreadsheets()
                .batchUpdate(spreadsheetId, new BatchUpdateSpreadsheetRequest()
                        .setRequests(moveRequests))
                .execute();
    }

    @Override
    public void insertEntry(FoodEntry entry) throws Exception {
        Sheets sheetsService = buildSheetsService();
        String spreadsheetId = getSpreadsheetId();
        String tabName = todayTabName();

        // Find the meal category section and append to next available row
        String range = tabName + "!A:C";

        ValueRange response = sheetsService.spreadsheets().values()
                .get(spreadsheetId, range)
                .execute();

        List<List<Object>> values = response.getValues();
        String mealLabel = entry.getMealCategory().getDisplayLabel();

        int insertRow = findInsertRow(values, mealLabel);

        // Write food name (col B) and serving count (col C)
        String writeRange = tabName + "!B" + insertRow + ":C" + insertRow;
        List<List<Object>> writeData = Arrays.asList(
                Arrays.asList(entry.getFoodName(), entry.getActualServings())
        );

        ValueRange body = new ValueRange().setValues(writeData);

        sheetsService.spreadsheets().values()
                .update(spreadsheetId, writeRange, body)
                .setValueInputOption("USER_ENTERED")
                .execute();
    }

    private int findInsertRow(List<List<Object>> values, String mealLabel) {
        if (values == null) {
            return 2;
        }

        boolean foundSection = false;
        for (int i = 0; i < values.size(); i++) {
            List<Object> row = values.get(i);
            if (!row.isEmpty()) {
                String cellValue = String.valueOf(row.get(0)).trim();
                if (cellValue.equals(mealLabel)) {
                    foundSection = true;
                    continue;
                }
                // If we found our section and hit another section header, insert before it
                if (foundSection && isMealCategoryHeader(cellValue)) {
                    return i + 1; // 1-indexed for Sheets API
                }
            }
            // If in our section and row is empty in col B, this is the insert spot
            if (foundSection && (row.size() < 2 || row.get(1) == null || String.valueOf(row.get(1)).trim().isEmpty())) {
                return i + 1; // 1-indexed
            }
        }

        // If section found but no empty row, append after last row
        return values.size() + 1;
    }

    private boolean isMealCategoryHeader(String value) {
        return "Breakfast".equals(value) || "Snack 1".equals(value) ||
               "Lunch".equals(value) || "Snack 2".equals(value) ||
               "Dinner".equals(value) || "Snack 3".equals(value);
    }

    public static String formatTabName(int year, int month, int day) {
        return month + "/" + day;
    }

    public static String todayTabName() {
        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH) + 1;
        int day = cal.get(Calendar.DAY_OF_MONTH);
        return formatTabName(cal.get(Calendar.YEAR), month, day);
    }

    private Sheets buildSheetsService() {
        return new Sheets.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance(),
                credential)
                .setApplicationName("NutriTrack")
                .build();
    }

    private String getSpreadsheetId() {
        String id = SettingsActivity.getSpreadsheetId(context);
        if (id == null || id.isEmpty()) {
            throw new IllegalStateException("Spreadsheet ID not configured. Please set it in Settings.");
        }
        return id;
    }
}
