package com.nutritrack.app.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.nutritrack.app.R;

public class SettingsActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "nutritrack_settings";
    private static final String KEY_SPREADSHEET_ID = "spreadsheet_id";

    private EditText editSpreadsheetId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        editSpreadsheetId = findViewById(R.id.editSpreadsheetId);
        Button btnSave = findViewById(R.id.btnSave);

        String savedId = getSpreadsheetId(this);
        if (savedId != null) {
            editSpreadsheetId.setText(savedId);
        }

        btnSave.setOnClickListener(v -> {
            String spreadsheetId = editSpreadsheetId.getText().toString().trim();
            saveSpreadsheetId(this, spreadsheetId);
            Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    public static void saveSpreadsheetId(Context context, String id) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_SPREADSHEET_ID, id).apply();
    }

    public static String getSpreadsheetId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_SPREADSHEET_ID, null);
    }
}
