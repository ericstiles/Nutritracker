package com.nutritrack.app.repository;

import android.content.Context;
import android.util.Log;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.nutritrack.app.ui.SettingsActivity;

import java.util.Collections;
import java.util.List;

public class SheetsWeightRepository {

    private static final String TAG = "SheetsWeightRepo";
    private static final String WT_TAB = "wt";
    private static final String WT_RANGE = WT_TAB + "!E:H";

    private final Sheets sheetsService;
    private final String spreadsheetId;

    /** Production constructor — builds Sheets service from credential. */
    public SheetsWeightRepository(Context context, GoogleAccountCredential credential) {
        this.sheetsService = new Sheets.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance(),
                credential)
                .setApplicationName("NutriTrack")
                .build();
        this.spreadsheetId = SettingsActivity.getSpreadsheetId(context);
    }

    /** Test constructor — accepts pre-built Sheets mock and explicit spreadsheet ID. */
    SheetsWeightRepository(Sheets sheetsService, String spreadsheetId) {
        this.sheetsService = sheetsService;
        this.spreadsheetId = spreadsheetId;
    }

    /**
     * Pushes a weight entry to the "wt" tab.
     * Column E holds the date (yyyy-MM-dd), column H holds the weight in lbs.
     *
     * @return true if an existing row for the date was overwritten; false if a new row was appended.
     */
    public boolean pushWeight(String date, double weightLbs) throws Exception {
        Log.d(TAG, "pushWeight: date=" + date + " weight=" + weightLbs);

        ValueRange response = sheetsService.spreadsheets().values()
                .get(spreadsheetId, WT_RANGE)
                .execute();

        List<List<Object>> rows = response.getValues();

        if (rows != null) {
            for (int i = 0; i < rows.size(); i++) {
                List<Object> row = rows.get(i);
                if (!row.isEmpty() && date.equals(String.valueOf(row.get(0)).trim())) {
                    int sheetRow = i + 1;
                    Log.d(TAG, "pushWeight: overwriting existing row " + sheetRow);
                    writeCell("wt!H" + sheetRow, weightLbs);
                    return true;
                }
            }
        }

        int nextRow = (rows == null ? 0 : rows.size()) + 1;
        Log.d(TAG, "pushWeight: appending new row at " + nextRow);
        writeCell("wt!E" + nextRow, date);
        writeCell("wt!H" + nextRow, weightLbs);
        return false;
    }

    private void writeCell(String range, Object value) throws Exception {
        ValueRange body = new ValueRange().setValues(
                Collections.singletonList(Collections.singletonList(value)));
        sheetsService.spreadsheets().values()
                .update(spreadsheetId, range, body)
                .setValueInputOption("USER_ENTERED")
                .execute();
    }
}
