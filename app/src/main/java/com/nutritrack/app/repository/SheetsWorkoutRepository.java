package com.nutritrack.app.repository;

import android.content.Context;
import android.util.Log;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.AddSheetRequest;
import com.google.api.services.sheets.v4.model.BatchUpdateSpreadsheetRequest;
import com.google.api.services.sheets.v4.model.Request;
import com.google.api.services.sheets.v4.model.SheetProperties;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.nutritrack.app.model.WorkoutEntry;
import com.nutritrack.app.model.WorkoutType;
import com.nutritrack.app.ui.SettingsActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SheetsWorkoutRepository implements WorkoutRepository {

    private static final String TAG = "SheetsWorkoutRepo";
    private static final String WORKOUTS_TAB = "Workouts";
    private static final String WORKOUTS_RANGE = WORKOUTS_TAB + "!A:D";

    private final Sheets sheetsService;
    private final String spreadsheetId;

    /** Production constructor — builds Sheets service from credential. */
    public SheetsWorkoutRepository(Context context, GoogleAccountCredential credential) {
        this.sheetsService = new Sheets.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance(),
                credential)
                .setApplicationName("NutriTrack")
                .build();
        this.spreadsheetId = SettingsActivity.getSpreadsheetId(context);
    }

    /** Test constructor — accepts pre-built Sheets mock and explicit spreadsheet ID. */
    SheetsWorkoutRepository(Sheets sheetsService, String spreadsheetId) {
        this.sheetsService = sheetsService;
        this.spreadsheetId = spreadsheetId;
    }

    @Override
    public void appendWorkout(WorkoutEntry entry) throws Exception {
        Log.d(TAG, "appendWorkout: date=" + entry.getDate()
                + " type=" + entry.getWorkoutType().getDisplayLabel()
                + " value=" + entry.getValue());

        List<Object> row = Arrays.asList(
                entry.getDate(),
                entry.getWorkoutType().getDisplayLabel(),
                entry.getValue());

        List<List<Object>> writeData = Collections.singletonList(row);
        ValueRange body = new ValueRange().setValues(writeData);

        sheetsService.spreadsheets().values()
                .append(spreadsheetId, WORKOUTS_TAB + "!A:C", body)
                .setValueInputOption("USER_ENTERED")
                .setInsertDataOption("INSERT_ROWS")
                .execute();

        Log.d(TAG, "appendWorkout: SUCCESS — row appended to Workouts tab");
    }

    /**
     * Pushes all local workout entries to the Workouts tab, appending only entries
     * not already present (stateless deduplication via composite key set-intersection).
     * Auto-creates the Workouts tab if it doesn't exist.
     */
    public void pushAllWorkouts(List<WorkoutEntry> localEntries) throws Exception {
        Log.d(TAG, "pushAllWorkouts: localEntries=" + localEntries.size());

        ValueRange existing = sheetsService.spreadsheets().values()
                .get(spreadsheetId, WORKOUTS_RANGE)
                .execute();

        List<List<Object>> existingRows = existing.getValues();
        if (existingRows == null || existingRows.isEmpty()) {
            ensureWorkoutsTabExists();
            existingRows = new ArrayList<>();
        }

        Set<String> existingKeys = buildCompositeKeySet(existingRows);

        List<List<Object>> toAppend = new ArrayList<>();
        for (WorkoutEntry entry : localEntries) {
            String key = compositeKey(entry);
            if (!existingKeys.contains(key)) {
                toAppend.add(entryToRow(entry));
            }
        }

        if (toAppend.isEmpty()) {
            Log.d(TAG, "pushAllWorkouts: nothing new to push");
            return;
        }

        ValueRange body = new ValueRange().setValues(toAppend);
        sheetsService.spreadsheets().values()
                .append(spreadsheetId, WORKOUTS_RANGE, body)
                .setValueInputOption("USER_ENTERED")
                .setInsertDataOption("INSERT_ROWS")
                .execute();

        Log.d(TAG, "pushAllWorkouts: pushed " + toAppend.size() + " new entries");
    }

    /**
     * Reads all rows from the Workouts tab and returns them as WorkoutEntry objects.
     * Returns an empty list (no error) if the tab is absent or empty.
     * Rows with unrecognized workout types are skipped.
     * Rows with only 3 columns (no time) are handled — time is set to null.
     */
    public List<WorkoutEntry> pullWorkoutsFromSheets() throws Exception {
        Log.d(TAG, "pullWorkoutsFromSheets: reading " + WORKOUTS_RANGE);

        ValueRange response = sheetsService.spreadsheets().values()
                .get(spreadsheetId, WORKOUTS_RANGE)
                .execute();

        List<List<Object>> rows = response.getValues();
        if (rows == null || rows.isEmpty()) {
            Log.d(TAG, "pullWorkoutsFromSheets: no rows found");
            return new ArrayList<>();
        }

        List<WorkoutEntry> entries = new ArrayList<>();
        for (List<Object> row : rows) {
            if (row.size() < 3) continue;
            String date = String.valueOf(row.get(0)).trim();
            String typeLabel = String.valueOf(row.get(1)).trim();
            String value = String.valueOf(row.get(2)).trim();
            String time = row.size() >= 4 ? nullIfEmpty(String.valueOf(row.get(3)).trim()) : null;

            WorkoutType workoutType = WorkoutType.fromDisplayLabel(typeLabel);
            if (workoutType == null) {
                Log.w(TAG, "pullWorkoutsFromSheets: skipping unrecognized type '" + typeLabel + "'");
                continue;
            }

            entries.add(new WorkoutEntry(0L, date, workoutType, value, time));
        }

        Log.d(TAG, "pullWorkoutsFromSheets: parsed " + entries.size() + " entries");
        return entries;
    }

    private void ensureWorkoutsTabExists() throws Exception {
        Log.d(TAG, "ensureWorkoutsTabExists: creating Workouts tab");
        Request addSheet = new Request().setAddSheet(
                new AddSheetRequest().setProperties(
                        new SheetProperties().setTitle(WORKOUTS_TAB)));
        sheetsService.spreadsheets()
                .batchUpdate(spreadsheetId,
                        new BatchUpdateSpreadsheetRequest()
                                .setRequests(Collections.singletonList(addSheet)))
                .execute();
        Log.d(TAG, "ensureWorkoutsTabExists: Workouts tab created");
    }

    private Set<String> buildCompositeKeySet(List<List<Object>> rows) {
        Set<String> keys = new HashSet<>();
        for (List<Object> row : rows) {
            if (row.size() < 3) continue;
            String date = String.valueOf(row.get(0)).trim();
            String typeLabel = String.valueOf(row.get(1)).trim();
            String value = String.valueOf(row.get(2)).trim();
            String time = row.size() >= 4 ? String.valueOf(row.get(3)).trim() : "";
            keys.add(date + "|" + typeLabel + "|" + value + "|" + time);
        }
        return keys;
    }

    private String compositeKey(WorkoutEntry entry) {
        String time = entry.getTime() != null ? entry.getTime() : "";
        return entry.getDate() + "|"
                + entry.getWorkoutType().getDisplayLabel() + "|"
                + entry.getValue() + "|"
                + time;
    }

    private List<Object> entryToRow(WorkoutEntry entry) {
        return Arrays.asList(
                entry.getDate(),
                entry.getWorkoutType().getDisplayLabel(),
                entry.getValue(),
                entry.getTime() != null ? entry.getTime() : ""
        );
    }

    private static String nullIfEmpty(String s) {
        return (s == null || s.isEmpty()) ? null : s;
    }
}
