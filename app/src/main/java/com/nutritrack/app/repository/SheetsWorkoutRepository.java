package com.nutritrack.app.repository;

import android.content.Context;
import android.util.Log;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.nutritrack.app.model.WorkoutEntry;
import com.nutritrack.app.ui.SettingsActivity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SheetsWorkoutRepository implements WorkoutRepository {

    private static final String TAG = "SheetsWorkoutRepo";

    private final Context context;
    private final GoogleAccountCredential credential;

    public SheetsWorkoutRepository(Context context, GoogleAccountCredential credential) {
        this.context = context;
        this.credential = credential;
    }

    @Override
    public void appendWorkout(WorkoutEntry entry) throws Exception {
        Log.d(TAG, "appendWorkout: date=" + entry.getDate()
                + " type=" + entry.getWorkoutType().getDisplayLabel()
                + " value=" + entry.getValue());

        Sheets sheetsService = new Sheets.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance(),
                credential)
                .setApplicationName("NutriTrack")
                .build();

        String spreadsheetId = SettingsActivity.getSpreadsheetId(context);

        List<Object> row = Arrays.asList(
                entry.getDate(),
                entry.getWorkoutType().getDisplayLabel(),
                entry.getValue());

        List<List<Object>> writeData = Collections.singletonList(row);
        ValueRange body = new ValueRange().setValues(writeData);

        sheetsService.spreadsheets().values()
                .append(spreadsheetId, "Workouts!A:C", body)
                .setValueInputOption("USER_ENTERED")
                .setInsertDataOption("INSERT_ROWS")
                .execute();

        Log.d(TAG, "appendWorkout: SUCCESS — row appended to Workouts tab");
    }
}
