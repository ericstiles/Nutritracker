package com.nutritrack.app.repository;

import android.util.Log;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.BatchGetValuesResponse;
import com.google.api.services.sheets.v4.model.BatchUpdateSpreadsheetRequest;
import com.google.api.services.sheets.v4.model.CopyPasteRequest;
import com.google.api.services.sheets.v4.model.DimensionRange;
import com.google.api.services.sheets.v4.model.DeleteSheetRequest;
import com.google.api.services.sheets.v4.model.DuplicateSheetRequest;
import com.google.api.services.sheets.v4.model.GridRange;
import com.google.api.services.sheets.v4.model.InsertDimensionRequest;
import com.google.api.services.sheets.v4.model.Request;
import com.google.api.services.sheets.v4.model.Sheet;
import com.google.api.services.sheets.v4.model.SheetProperties;
import com.google.api.services.sheets.v4.model.SortRangeRequest;
import com.google.api.services.sheets.v4.model.SortSpec;
import com.google.api.services.sheets.v4.model.Spreadsheet;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.nutritrack.app.model.CleanupCandidate;
import com.nutritrack.app.model.CleanupResult;
import com.nutritrack.app.model.DailyData;
import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.NewFoodListEntry;
import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.service.SheetCleanupService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

public class SheetsEntryRepository implements EntryRepository, SheetCleanupRepository {

    private static final String TAG = "SheetsEntryRepo";

    private final String spreadsheetId;
    private final GoogleAccountCredential credential;

    public SheetsEntryRepository(String spreadsheetId, GoogleAccountCredential credential) {
        this.spreadsheetId = spreadsheetId;
        this.credential = credential;
    }

    @Override
    public void ensureDailyTabExists(String date) throws Exception {
        Log.d(TAG, "ensureDailyTabExists: checking for tab '" + date + "'");
        Sheets sheetsService = buildSheetsService();

        Log.d(TAG, "ensureDailyTabExists: calling spreadsheets.get(spreadsheetId=" + spreadsheetId + ")");
        Spreadsheet spreadsheet = sheetsService.spreadsheets()
                .get(spreadsheetId)
                .execute();

        List<Sheet> sheets = spreadsheet.getSheets();
        Log.d(TAG, "ensureDailyTabExists: spreadsheet has " + sheets.size() + " tabs");

        // Log all tabs with their indices for debugging
        for (int i = 0; i < sheets.size(); i++) {
            SheetProperties props = sheets.get(i).getProperties();
            Log.d(TAG, "ensureDailyTabExists: tab[" + i + "] title='" + props.getTitle() + "' sheetId=" + props.getSheetId() + " index=" + props.getIndex());
        }

        // Check if today's tab already exists
        for (Sheet sheet : sheets) {
            if (date.equals(sheet.getProperties().getTitle())) {
                Log.d(TAG, "ensureDailyTabExists: tab '" + date + "' already exists");
                return;
            }
        }

        // Find the "Base" tab and its actual index
        Integer baseSheetId = null;
        int baseIndex = -1;
        for (Sheet sheet : sheets) {
            if ("Base".equals(sheet.getProperties().getTitle())) {
                baseSheetId = sheet.getProperties().getSheetId();
                baseIndex = sheet.getProperties().getIndex();
                break;
            }
        }

        if (baseSheetId == null) {
            Log.e(TAG, "ensureDailyTabExists: 'Base' tab not found");
            throw new IllegalStateException("A tab named 'Base' is required in your spreadsheet.");
        }

        // Build tab name and index lists for positioning
        List<String> tabNames = new ArrayList<>();
        List<Integer> tabIndices = new ArrayList<>();
        for (Sheet sheet : sheets) {
            tabNames.add(sheet.getProperties().getTitle());
            tabIndices.add(sheet.getProperties().getIndex());
        }

        int targetIndex = findTabInsertIndex(tabNames, tabIndices, date, baseIndex);
        Log.d(TAG, "ensureDailyTabExists: duplicating 'Base' tab (sheetId=" + baseSheetId + ", index=" + baseIndex + ") as '" + date + "', target index=" + targetIndex);
        DuplicateSheetRequest duplicateRequest = new DuplicateSheetRequest()
                .setSourceSheetId(baseSheetId)
                .setInsertSheetIndex(targetIndex)
                .setNewSheetName(date);

        List<Request> requests = new ArrayList<>();
        requests.add(new Request().setDuplicateSheet(duplicateRequest));

        BatchUpdateSpreadsheetRequest batchRequest = new BatchUpdateSpreadsheetRequest()
                .setRequests(requests);

        sheetsService.spreadsheets()
                .batchUpdate(spreadsheetId, batchRequest)
                .execute();
        Log.d(TAG, "ensureDailyTabExists: tab '" + date + "' created at index " + targetIndex);

        // Replace the totals row's List-tab-referencing formulas (inherited from
        // "Base") with SUMs over this tab's own per-entry E:P nutrition columns.
        // Column D is an unused placeholder; E=calories through P=potassium.
        String totalsRange = date + "!D3:P3";
        List<Object> totalsFormulas = new ArrayList<>();
        for (char col = 'D'; col <= 'P'; col++) {
            totalsFormulas.add("=SUM(" + col + "4:" + col + "1000)");
        }
        ValueRange totalsBody = new ValueRange().setValues(Arrays.asList(totalsFormulas));

        sheetsService.spreadsheets().values()
                .update(spreadsheetId, totalsRange, totalsBody)
                .setValueInputOption("USER_ENTERED")
                .execute();
        Log.d(TAG, "ensureDailyTabExists: totals row D3:P3 set to SUM formulas for tab '" + date + "'");
    }

    @Override
    public void insertEntry(FoodEntry entry, String tabName) throws Exception {
        Log.d(TAG, "insertEntry: food=" + entry.getFoodName() + " servings=" + entry.getActualServings() + " meal=" + entry.getMealCategory().getDisplayLabel() + " tab=" + tabName);
        Sheets sheetsService = buildSheetsService();

        String range = tabName + "!A:C";
        Log.d(TAG, "insertEntry: calling values.get(spreadsheetId=" + spreadsheetId + ", range=" + range + ")");

        ValueRange response = sheetsService.spreadsheets().values()
                .get(spreadsheetId, range)
                .execute();

        List<List<Object>> values = response.getValues();
        Log.d(TAG, "insertEntry: tab has " + (values == null ? "null" : values.size()) + " rows");
        String mealLabel = entry.getMealCategory().getDisplayLabel();

        InsertRowResult result = findInsertRow(values, mealLabel);
        Log.d(TAG, "insertEntry: target row " + result.row + " for meal section '" + mealLabel + "', needsNewRow=" + result.needsNewRow);

        if (result.needsNewRow) {
            insertBlankRow(sheetsService, spreadsheetId, tabName, result.row);
        }

        int insertRow = result.row;
        String writeRange = tabName + "!B" + insertRow + ":P" + insertRow;
        List<List<Object>> writeData = Arrays.asList(buildEntryRowValues(entry));
        Log.d(TAG, "insertEntry: calling values.update(range=" + writeRange + ", data=" + writeData + ")");

        ValueRange body = new ValueRange().setValues(writeData);

        sheetsService.spreadsheets().values()
                .update(spreadsheetId, writeRange, body)
                .setValueInputOption("USER_ENTERED")
                .execute();
        Log.d(TAG, "insertEntry: SUCCESS");
    }

    @Override
    public DailyTotals getDailyTotals(String date) throws Exception {
        Log.d(TAG, "getDailyTotals: reading row 3 from tab '" + date + "'");
        Sheets sheetsService = buildSheetsService();

        // Check if today's tab exists first
        Spreadsheet spreadsheet = sheetsService.spreadsheets()
                .get(spreadsheetId)
                .execute();

        boolean tabExists = false;
        for (Sheet sheet : spreadsheet.getSheets()) {
            if (date.equals(sheet.getProperties().getTitle())) {
                tabExists = true;
                break;
            }
        }

        if (!tabExists) {
            Log.d(TAG, "getDailyTotals: tab '" + date + "' does not exist, returning zeros");
            return DailyTotals.zero();
        }

        // Read row 3, columns D through O
        String range = date + "!D3:O3";
        Log.d(TAG, "getDailyTotals: calling values.get(range=" + range + ")");

        ValueRange response = sheetsService.spreadsheets().values()
                .get(spreadsheetId, range)
                .execute();

        List<List<Object>> values = response.getValues();
        if (values == null || values.isEmpty()) {
            Log.d(TAG, "getDailyTotals: no data in row 3, returning zeros");
            return DailyTotals.zero();
        }

        DailyTotals totals = parseDailyTotalsRow(values.get(0));
        Log.d(TAG, "getDailyTotals: calories=" + totals.getCalories()
                + " fatCal=" + totals.getFatCalories()
                + " protein=" + totals.getProtein()
                + " fiber=" + totals.getFiber());
        return totals;
    }

    @Override
    public void addFoodToList(NewFoodListEntry entry) throws Exception {
        Log.d(TAG, "addFoodToList: adding '" + entry.getName() + "' to List tab");
        Sheets sheetsService = buildSheetsService();

        String range = "List!A:Q";
        List<List<Object>> writeData = Arrays.asList(entry.toRowValues());
        ValueRange body = new ValueRange().setValues(writeData);

        sheetsService.spreadsheets().values()
                .append(spreadsheetId, range, body)
                .setValueInputOption("USER_ENTERED")
                .setInsertDataOption("INSERT_ROWS")
                .execute();

        // Sort List tab by column A (Food Name) ascending
        int listSheetId = getSheetId(sheetsService, spreadsheetId, "List");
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

        BatchUpdateSpreadsheetRequest sortBatch = new BatchUpdateSpreadsheetRequest()
                .setRequests(Collections.singletonList(
                        new Request().setSortRange(sortRequest)));

        sheetsService.spreadsheets().batchUpdate(spreadsheetId, sortBatch).execute();

        Log.d(TAG, "addFoodToList: SUCCESS - '" + entry.getName() + "' added and List sorted");
    }

    /**
     * Updates an existing food row in the "List" tab at the given 1-based sheet row number.
     * Writes all 17 columns (A–Q), with the Default column (D) set to the Serving value.
     * Scaffolded for future edit-food UI; no edit Activity calls this yet.
     */
    public void updateFoodInList(int sheetRow, NewFoodListEntry entry) throws Exception {
        Log.d(TAG, "updateFoodInList: updating row " + sheetRow + " with '" + entry.getName() + "'");
        Sheets sheetsService = buildSheetsService();

        String range = "List!A" + sheetRow + ":Q" + sheetRow;
        List<List<Object>> writeData = Arrays.asList(entry.toRowValues());
        ValueRange body = new ValueRange().setValues(writeData);

        sheetsService.spreadsheets().values()
                .update(spreadsheetId, range, body)
                .setValueInputOption("USER_ENTERED")
                .execute();

        Log.d(TAG, "updateFoodInList: SUCCESS - row " + sheetRow + " updated");
    }

    /**
     * Combined daily load: performs a single tab-existence check, then fetches both
     * the entries list and the nutrition totals in one operation.
     */
    public DailyData loadDailyData(String date) throws Exception {
        Log.d(TAG, "loadDailyData: loading entries and totals for tab '" + date + "'");
        Sheets sheetsService = buildSheetsService();

        // Single tab-existence check shared by both fetches
        Spreadsheet spreadsheet = sheetsService.spreadsheets()
                .get(spreadsheetId)
                .execute();

        boolean tabExists = false;
        for (Sheet sheet : spreadsheet.getSheets()) {
            if (date.equals(sheet.getProperties().getTitle())) {
                tabExists = true;
                break;
            }
        }

        if (!tabExists) {
            Log.d(TAG, "loadDailyData: tab '" + date + "' does not exist, returning empty data");
            return new DailyData(date, DailyTotals.zero(), new ArrayList<>());
        }

        // Fetch entries and totals in a single batchGet
        List<String> ranges = new ArrayList<>();
        ranges.add(date + "!A:P");   // entries
        ranges.add(date + "!D3:O3"); // totals row

        BatchGetValuesResponse batchResponse = sheetsService.spreadsheets().values()
                .batchGet(spreadsheetId)
                .setRanges(ranges)
                .execute();

        List<ValueRange> valueRanges = batchResponse.getValueRanges();

        List<SheetEntry> entries = new ArrayList<>();
        DailyTotals totals = DailyTotals.zero();

        if (valueRanges != null && valueRanges.size() >= 1) {
            entries = parseEntries(valueRanges.get(0).getValues());
        }
        if (valueRanges != null && valueRanges.size() >= 2) {
            List<List<Object>> totalsValues = valueRanges.get(1).getValues();
            if (totalsValues != null && !totalsValues.isEmpty()) {
                totals = parseDailyTotalsRow(totalsValues.get(0));
            }
        }

        Log.d(TAG, "loadDailyData: loaded " + entries.size() + " entries, calories=" + totals.getCalories());
        return new DailyData(date, totals, entries);
    }

    @Override
    public List<SheetEntry> getEntries(String date) throws Exception {
        Log.d(TAG, "getEntries: reading entries from tab '" + date + "'");
        Sheets sheetsService = buildSheetsService();

        // Check if tab exists
        Spreadsheet spreadsheet = sheetsService.spreadsheets()
                .get(spreadsheetId)
                .execute();

        boolean tabExists = false;
        for (Sheet sheet : spreadsheet.getSheets()) {
            if (date.equals(sheet.getProperties().getTitle())) {
                tabExists = true;
                break;
            }
        }

        if (!tabExists) {
            Log.d(TAG, "getEntries: tab '" + date + "' does not exist, returning empty list");
            return new ArrayList<>();
        }

        String range = date + "!A:P";
        ValueRange response = sheetsService.spreadsheets().values()
                .get(spreadsheetId, range)
                .execute();

        List<List<Object>> values = response.getValues();
        List<SheetEntry> entries = parseEntries(values);
        Log.d(TAG, "getEntries: found " + entries.size() + " entries in tab '" + date + "'");
        return entries;
    }

    @Override
    public void updateEntry(String date, SheetEntry oldEntry, double newServings, MealCategory newMeal) throws Exception {
        Log.d(TAG, "updateEntry: food=" + oldEntry.getFoodName() + " oldMeal=" + oldEntry.getMealCategory()
                + " newMeal=" + newMeal + " newServings=" + newServings);
        Sheets sheetsService = buildSheetsService();

        if (oldEntry.getMealCategory() == newMeal) {
            // Same meal — just update column C
            int sheetRow = oldEntry.getRowIndex() + 1; // convert 0-indexed to 1-indexed
            String range = date + "!C" + sheetRow;
            ValueRange body = new ValueRange().setValues(
                    Arrays.asList(Arrays.asList((Object) newServings)));

            sheetsService.spreadsheets().values()
                    .update(spreadsheetId, range, body)
                    .setValueInputOption("USER_ENTERED")
                    .execute();
            Log.d(TAG, "updateEntry: updated serving count at row " + sheetRow);
        } else {
            // Different meal — clear old row B:P, write to target section
            int oldSheetRow = oldEntry.getRowIndex() + 1;
            String clearRange = date + "!B" + oldSheetRow + ":P" + oldSheetRow;
            ValueRange clearBody = new ValueRange().setValues(
                    Arrays.asList(blankRow()));

            sheetsService.spreadsheets().values()
                    .update(spreadsheetId, clearRange, clearBody)
                    .setValueInputOption("USER_ENTERED")
                    .execute();
            Log.d(TAG, "updateEntry: cleared old row " + oldSheetRow);

            // Find next empty row in target meal section
            String readRange = date + "!A:C";
            ValueRange response = sheetsService.spreadsheets().values()
                    .get(spreadsheetId, readRange)
                    .execute();

            List<List<Object>> values = response.getValues();
            String mealLabel = newMeal.getDisplayLabel();
            InsertRowResult result = findInsertRow(values, mealLabel);

            if (result.needsNewRow) {
                insertBlankRow(sheetsService, spreadsheetId, date, result.row);
            }

            String writeRange = date + "!B" + result.row + ":P" + result.row;
            ValueRange writeBody = new ValueRange().setValues(
                    Arrays.asList(Arrays.asList(
                            oldEntry.getFoodName(), newServings, "",
                            oldEntry.getCaloriesTotal(), oldEntry.getFatCaloriesTotal(),
                            oldEntry.getProteinTotal(), oldEntry.getTotalFatTotal(),
                            oldEntry.getSatFatTotal(), oldEntry.getCarbohydratesTotal(),
                            oldEntry.getNetCarbsTotal(), oldEntry.getFiberTotal(),
                            oldEntry.getSugarTotal(), oldEntry.getCholesterolTotal(),
                            oldEntry.getSodiumTotal(), oldEntry.getPotassiumTotal())));

            sheetsService.spreadsheets().values()
                    .update(spreadsheetId, writeRange, writeBody)
                    .setValueInputOption("USER_ENTERED")
                    .execute();
            Log.d(TAG, "updateEntry: wrote to " + mealLabel + " section at row " + result.row);
        }
    }

    @Override
    public void deleteEntry(String date, SheetEntry entry) throws Exception {
        Log.d(TAG, "deleteEntry: clearing row " + entry.getRowIndex() + " for food '" + entry.getFoodName() + "'");
        Sheets sheetsService = buildSheetsService();

        int sheetRow = entry.getRowIndex() + 1; // convert 0-indexed to 1-indexed
        String range = date + "!B" + sheetRow + ":P" + sheetRow;
        ValueRange body = new ValueRange().setValues(
                Arrays.asList(blankRow()));

        sheetsService.spreadsheets().values()
                .update(spreadsheetId, range, body)
                .setValueInputOption("USER_ENTERED")
                .execute();
        Log.d(TAG, "deleteEntry: SUCCESS — cleared B:P at row " + sheetRow);
    }

    /**
     * 15 empty strings, one per cleared column (B through P).
     */
    private static List<Object> blankRow() {
        List<Object> row = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            row.add("");
        }
        return row;
    }

    @Override
    public List<DailyTotals> getWeeklyTotals(String endDate) throws Exception {
        Log.d(TAG, "getWeeklyTotals: fetching 7-day window ending at " + endDate);
        Sheets sheetsService = buildSheetsService();

        // Parse endDate to get the 7-day window
        int endMonth = parseMonth(endDate);
        int endDay = parseDay(endDate);

        // Get current year context
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.MONTH, endMonth - 1);
        cal.set(Calendar.DAY_OF_MONTH, endDay);

        // Get all tab names to find which ones exist
        Spreadsheet spreadsheet = sheetsService.spreadsheets()
                .get(spreadsheetId)
                .setFields("sheets.properties.title")
                .execute();

        List<String> existingTabs = new ArrayList<>();
        for (Sheet sheet : spreadsheet.getSheets()) {
            existingTabs.add(sheet.getProperties().getTitle());
        }

        // Build ranges for existing tabs in the 7-day window
        List<String> ranges = new ArrayList<>();
        List<String> matchedDates = new ArrayList<>();
        Calendar dayCal = (Calendar) cal.clone();
        dayCal.add(Calendar.DAY_OF_MONTH, -6); // go back 6 days for 7-day window

        for (int i = 0; i < 7; i++) {
            String tabName = (dayCal.get(Calendar.MONTH) + 1) + "/" + dayCal.get(Calendar.DAY_OF_MONTH);
            if (existingTabs.contains(tabName)) {
                ranges.add(tabName + "!D3:O3");
                matchedDates.add(tabName);
            }
            dayCal.add(Calendar.DAY_OF_MONTH, 1);
        }

        if (ranges.isEmpty()) {
            Log.d(TAG, "getWeeklyTotals: no tabs found in 7-day window");
            return new ArrayList<>();
        }

        Log.d(TAG, "getWeeklyTotals: fetching " + ranges.size() + " tabs via batchGet");
        BatchGetValuesResponse batchResponse = sheetsService.spreadsheets().values()
                .batchGet(spreadsheetId)
                .setRanges(ranges)
                .execute();

        List<DailyTotals> results = new ArrayList<>();
        List<ValueRange> valueRanges = batchResponse.getValueRanges();
        if (valueRanges != null) {
            for (ValueRange vr : valueRanges) {
                List<List<Object>> values = vr.getValues();
                if (values != null && !values.isEmpty()) {
                    results.add(parseDailyTotalsRow(values.get(0)));
                } else {
                    results.add(DailyTotals.zero());
                }
            }
        }

        Log.d(TAG, "getWeeklyTotals: fetched " + results.size() + " daily totals");
        return results;
    }

    @Override
    public List<CleanupCandidate> findCleanupCandidates(int tabDeleteCount) throws Exception {
        Log.d(TAG, "findCleanupCandidates: tabDeleteCount=" + tabDeleteCount);
        Sheets sheetsService = buildSheetsService();

        Spreadsheet spreadsheet = sheetsService.spreadsheets()
                .get(spreadsheetId)
                .setFields("sheets.properties")
                .execute();

        List<SheetCleanupService.TabInfo> allTabs = new ArrayList<>();
        for (Sheet sheet : spreadsheet.getSheets()) {
            SheetProperties props = sheet.getProperties();
            allTabs.add(new SheetCleanupService.TabInfo(
                    props.getTitle(), props.getSheetId(), props.getIndex()));
        }

        SheetCleanupService cleanupService = new SheetCleanupService();
        List<CleanupCandidate> candidates = cleanupService.findCandidates(allTabs, tabDeleteCount);
        Log.d(TAG, "findCleanupCandidates: found " + candidates.size() + " candidates");
        return candidates;
    }

    @Override
    public CleanupResult deleteSheets(List<CleanupCandidate> candidates) throws Exception {
        Log.d(TAG, "deleteSheets: attempting to delete " + candidates.size() + " tabs");
        Sheets sheetsService = buildSheetsService();

        List<String> deletedTabs = new ArrayList<>();
        List<String> failedTabs = new ArrayList<>();

        // Process in batches of 100
        int batchSize = 100;
        for (int start = 0; start < candidates.size(); start += batchSize) {
            int end = Math.min(start + batchSize, candidates.size());
            List<CleanupCandidate> batch = candidates.subList(start, end);

            List<Request> requests = new ArrayList<>();
            for (CleanupCandidate candidate : batch) {
                requests.add(new Request().setDeleteSheet(
                        new DeleteSheetRequest().setSheetId(candidate.getSheetId())));
            }

            try {
                sheetsService.spreadsheets()
                        .batchUpdate(spreadsheetId, new BatchUpdateSpreadsheetRequest().setRequests(requests))
                        .execute();
                for (CleanupCandidate candidate : batch) {
                    deletedTabs.add(candidate.getTabName());
                }
            } catch (Exception e) {
                Log.e(TAG, "deleteSheets: batch failed", e);
                for (CleanupCandidate candidate : batch) {
                    failedTabs.add(candidate.getTabName());
                }
            }
        }

        Log.d(TAG, "deleteSheets: deleted=" + deletedTabs.size() + " failed=" + failedTabs.size());
        return new CleanupResult(deletedTabs, failedTabs, candidates.size());
    }

    /**
     * Builds the B:O row values for an entry: food name, serving count, then
     * 12 snapshotted nutrition values (per-serving × actual servings), per
     * contracts/sheets-entry-row.md.
     *
     * Package-private for testing.
     */
    static FoodEntry sheetEntryToFoodEntryForPush(SheetEntry entry) {
        double servings = entry.getServingCount();
        if (servings <= 0) {
            return new FoodEntry(entry.getFoodName(), servings, entry.getMealCategory());
        }
        return new FoodEntry(entry.getFoodName(), servings, entry.getMealCategory(),
                entry.getCaloriesTotal() / servings,
                entry.getFatCaloriesTotal() / servings,
                entry.getProteinTotal() / servings,
                entry.getTotalFatTotal() / servings,
                entry.getSatFatTotal() / servings,
                entry.getCarbohydratesTotal() / servings,
                entry.getNetCarbsTotal() / servings,
                entry.getFiberTotal() / servings,
                entry.getSugarTotal() / servings,
                entry.getCholesterolTotal() / servings,
                entry.getSodiumTotal() / servings,
                entry.getPotassiumTotal() / servings);
    }

    /**
     * Package-private for testing.
     * Columns: B=name, C=servings, D=(unused), E=calories, F=fatCal, G=protein,
     * H=totalFat, I=satFat, J=carbs, K=netCarbs, L=sugar, M=cholesterol,
     * N=fiber, O=sodium, P=potassium.
     */
    static List<Object> buildEntryRowValues(FoodEntry entry) {
        double servings = entry.getActualServings();
        return Arrays.asList(
                entry.getFoodName(),                           // B
                servings,                                       // C
                "",                                             // D: unused placeholder
                entry.getCaloriesPerServing() * servings,       // E
                entry.getFatCaloriesPerServing() * servings,    // F
                entry.getProteinPerServing() * servings,        // G
                entry.getTotalFatPerServing() * servings,       // H
                entry.getSatFatPerServing() * servings,         // I
                entry.getCarbohydratesPerServing() * servings,  // J
                entry.getNetCarbsPerServing() * servings,       // K
                entry.getSugarPerServing() * servings,          // L
                entry.getCholesterolPerServing() * servings,    // M
                entry.getFiberPerServing() * servings,          // N
                entry.getSodiumPerServing() * servings,         // O
                entry.getPotassiumPerServing() * servings       // P
        );
    }

    // Package-private for testing
    List<SheetEntry> parseEntries(List<List<Object>> values) {
        List<SheetEntry> entries = new ArrayList<>();
        if (values == null) {
            return entries;
        }

        MealCategory currentMeal = null;
        for (int i = 0; i < values.size(); i++) {
            List<Object> row = values.get(i);
            if (row.isEmpty()) {
                continue;
            }

            String colA = String.valueOf(row.get(0)).trim();

            // Check if this row is a meal category header
            MealCategory headerMeal = MealCategory.fromDisplayLabel(colA);
            if (headerMeal != null) {
                currentMeal = headerMeal;
                // Check if the header row itself has a food entry in column B
                if (row.size() >= 2 && row.get(1) != null && !String.valueOf(row.get(1)).trim().isEmpty()) {
                    entries.add(buildSheetEntry(row, currentMeal, i));
                }
                continue;
            }

            // Non-header row in current section — check if column B has food
            if (currentMeal != null && row.size() >= 2 && row.get(1) != null
                    && !String.valueOf(row.get(1)).trim().isEmpty()) {
                entries.add(buildSheetEntry(row, currentMeal, i));
            }
        }

        return entries;
    }

    // Package-private for testing
    // Row layout: A(0)=meal header, B(1)=name, C(2)=servings, D(3)=unused,
    // E(4)=calories, F(5)=fatCal, G(6)=protein, H(7)=totalFat, I(8)=satFat,
    // J(9)=carbs, K(10)=netCarbs, L(11)=sugar, M(12)=cholesterol, N(13)=fiber,
    // O(14)=sodium, P(15)=potassium
    static SheetEntry buildSheetEntry(List<Object> row, MealCategory mealCategory, int rowIndex) {
        String foodName = String.valueOf(row.get(1)).trim();
        double servingCount = row.size() >= 3 ? safeDouble(row, 2) : 0;
        return new SheetEntry(foodName, servingCount, mealCategory, rowIndex,
                safeDouble(row, 4), safeDouble(row, 5), safeDouble(row, 6), safeDouble(row, 7),
                safeDouble(row, 8), safeDouble(row, 9), safeDouble(row, 10), safeDouble(row, 13),
                safeDouble(row, 11), safeDouble(row, 12), safeDouble(row, 14), safeDouble(row, 15));
    }

    // Package-private for testing
    static DailyTotals parseDailyTotalsRow(List<Object> row) {
        if (row == null || row.isEmpty()) {
            return DailyTotals.zero();
        }

        // Range D3:P3 → D=0 (unused), E=1 (calories), F=2 (fatCalories), G=3 (protein),
        // H=4 (totalFat), I=5 (satFat), J=6 (carbs), K=7 (netCarbs),
        // L=8 (sugar), M=9 (cholesterol), N=10 (fiber), O=11 (sodium), P=12 (potassium)
        double calories = safeDouble(row, 1);
        double fatCalories = safeDouble(row, 2);
        double protein = safeDouble(row, 3);
        double fiber = safeDouble(row, 10);
        double carbs = safeDouble(row, 6);
        double fat = safeDouble(row, 4);

        return new DailyTotals(calories, fatCalories, protein, fiber, carbs, fat);
    }

    private static double safeDouble(List<Object> row, int index) {
        if (index >= row.size() || row.get(index) == null) {
            return 0;
        }
        try {
            return Double.parseDouble(String.valueOf(row.get(index)).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // Package-private for testing
    static class InsertRowResult {
        final int row;       // 1-indexed row number
        final boolean needsNewRow; // true if a blank row must be inserted first

        InsertRowResult(int row, boolean needsNewRow) {
            this.row = row;
            this.needsNewRow = needsNewRow;
        }
    }

    // Package-private for testing
    InsertRowResult findInsertRow(List<List<Object>> values, String mealLabel) {
        if (values == null) {
            return new InsertRowResult(2, false);
        }

        boolean foundSection = false;
        for (int i = 0; i < values.size(); i++) {
            List<Object> row = values.get(i);
            if (!row.isEmpty()) {
                String cellValue = String.valueOf(row.get(0)).trim();
                if (cellValue.equals(mealLabel)) {
                    foundSection = true;
                    // Check if the header row itself has empty B/C columns — insert here
                    if (row.size() < 2 || row.get(1) == null || String.valueOf(row.get(1)).trim().isEmpty()) {
                        return new InsertRowResult(i + 1, false);
                    }
                    continue;
                }
                // If we found our section and hit another section header, section is full
                if (foundSection && isMealCategoryHeader(cellValue)) {
                    return new InsertRowResult(i + 1, true); // needs new row before next header
                }
            }
            // If in our section and row is empty in col B, this is the insert spot
            if (foundSection && (row.size() < 2 || row.get(1) == null || String.valueOf(row.get(1)).trim().isEmpty())) {
                return new InsertRowResult(i + 1, false);
            }
        }

        // If section found but no empty row, append after last row (no shift needed)
        return new InsertRowResult(values.size() + 1, false);
    }

    private void insertBlankRow(Sheets sheetsService, String spreadsheetId, String tabName, int row1Indexed) throws Exception {
        Log.d(TAG, "insertBlankRow: inserting blank row at position " + row1Indexed + " in tab '" + tabName + "'");

        // Find the sheetId for this tab
        Spreadsheet spreadsheet = sheetsService.spreadsheets()
                .get(spreadsheetId)
                .execute();

        Integer sheetId = null;
        for (Sheet sheet : spreadsheet.getSheets()) {
            if (tabName.equals(sheet.getProperties().getTitle())) {
                sheetId = sheet.getProperties().getSheetId();
                break;
            }
        }

        if (sheetId == null) {
            throw new IllegalStateException("Tab '" + tabName + "' not found.");
        }

        // InsertDimension uses 0-indexed row numbers
        int zeroIndexedRow = row1Indexed - 1;

        InsertDimensionRequest insertRequest = new InsertDimensionRequest()
                .setRange(new DimensionRange()
                        .setSheetId(sheetId)
                        .setDimension("ROWS")
                        .setStartIndex(zeroIndexedRow)
                        .setEndIndex(zeroIndexedRow + 1))
                .setInheritFromBefore(true);

        // Copy formulas from the row above (columns D=3 through P=15, exclusive end=16)
        int sourceRow = zeroIndexedRow - 1;
        CopyPasteRequest copyFormulas = new CopyPasteRequest()
                .setSource(new GridRange()
                        .setSheetId(sheetId)
                        .setStartRowIndex(sourceRow)
                        .setEndRowIndex(sourceRow + 1)
                        .setStartColumnIndex(3)   // column D
                        .setEndColumnIndex(16))    // column P (exclusive)
                .setDestination(new GridRange()
                        .setSheetId(sheetId)
                        .setStartRowIndex(zeroIndexedRow)
                        .setEndRowIndex(zeroIndexedRow + 1)
                        .setStartColumnIndex(3)
                        .setEndColumnIndex(16))
                .setPasteType("PASTE_FORMULA");

        List<Request> requests = new ArrayList<>();
        requests.add(new Request().setInsertDimension(insertRequest));
        requests.add(new Request().setCopyPaste(copyFormulas));

        sheetsService.spreadsheets()
                .batchUpdate(spreadsheetId, new BatchUpdateSpreadsheetRequest().setRequests(requests))
                .execute();

        Log.d(TAG, "insertBlankRow: SUCCESS, row inserted at position " + row1Indexed + " with formulas copied from row above (D-P)");
    }

    private boolean isMealCategoryHeader(String value) {
        return "Breakfast".equals(value) || "Snack 1".equals(value) ||
               "Lunch".equals(value) || "Snack 2".equals(value) ||
               "Dinner".equals(value) || "Snack 3".equals(value);
    }

    /**
     * Finds the correct sheet index for inserting a new date tab to maintain
     * reverse chronological order (newest first, right after "Base").
     *
     * Package-private for testing.
     */
    static int findTabInsertIndex(List<String> tabNames, List<Integer> tabIndices,
                                   String newDate, int baseTabIndex) {
        int newMonth = parseMonth(newDate);
        int newDay = parseDay(newDate);

        // Walk tabs after base in ascending index order (newest date first).
        // Track the last date tab seen so we know where the date section ends.
        int lastDateTabIndex = -1;
        for (int i = 0; i < tabNames.size(); i++) {
            int tabIdx = tabIndices.get(i);
            if (tabIdx <= baseTabIndex) {
                continue; // skip tabs at or before base
            }
            String name = tabNames.get(i);
            int month = parseMonth(name);
            int day = parseDay(name);
            if (month == -1 || day == -1) {
                continue; // skip non-date tabs
            }
            lastDateTabIndex = tabIdx;
            // If this tab's date is older than the new date, insert before it
            if (month < newMonth || (month == newMonth && day < newDay)) {
                return tabIdx;
            }
        }

        // No older date tab found: new date is the oldest existing date (or no date tabs exist).
        // Insert after the last date tab, or right after Base if no date tabs exist.
        if (lastDateTabIndex >= 0) {
            return lastDateTabIndex + 1;
        }
        return baseTabIndex + 1;
    }

    private static int parseMonth(String tabName) {
        try {
            int slash = tabName.indexOf('/');
            if (slash < 0) return -1;
            return Integer.parseInt(tabName.substring(0, slash));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static int parseDay(String tabName) {
        try {
            int slash = tabName.indexOf('/');
            if (slash < 0) return -1;
            return Integer.parseInt(tabName.substring(slash + 1));
        } catch (NumberFormatException e) {
            return -1;
        }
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

    public void pushDayToSheets(String date, List<SheetEntry> entries) throws Exception {
        Log.d(TAG, "pushDayToSheets: date=" + date + " entries=" + entries.size());
        Sheets sheetsService = buildSheetsService();
        Spreadsheet spreadsheet = sheetsService.spreadsheets().get(spreadsheetId)
                .setFields("sheets.properties")
                .execute();

        for (Sheet sheet : spreadsheet.getSheets()) {
            if (date.equals(sheet.getProperties().getTitle())) {
                deleteSheets(Collections.singletonList(new CleanupCandidate(
                        date,
                        sheet.getProperties().getSheetId(),
                        sheet.getProperties().getIndex())));
                break;
            }
        }

        ensureDailyTabExists(date);

        for (SheetEntry entry : entries) {
            insertEntry(sheetEntryToFoodEntryForPush(entry), date);
        }
        Log.d(TAG, "pushDayToSheets: SUCCESS");
    }

    private Sheets buildSheetsService() {
        return new Sheets.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance(),
                credential)
                .setApplicationName("NutriTrack")
                .build();
    }

    private int getSheetId(Sheets sheetsService, String spreadsheetId, String sheetName) throws Exception {
        Spreadsheet spreadsheet = sheetsService.spreadsheets()
                .get(spreadsheetId)
                .setFields("sheets.properties")
                .execute();

        for (Sheet sheet : spreadsheet.getSheets()) {
            if (sheetName.equals(sheet.getProperties().getTitle())) {
                return sheet.getProperties().getSheetId();
            }
        }
        throw new IllegalStateException("Sheet '" + sheetName + "' not found in spreadsheet.");
    }

}
