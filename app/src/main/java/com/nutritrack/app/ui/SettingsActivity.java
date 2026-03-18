package com.nutritrack.app.ui;

import android.content.Context;
import android.content.Intent;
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
    private static final String KEY_RETENTION_DAYS = "retention_days";
    private static final int DEFAULT_RETENTION_DAYS = 90;
    private static final String KEY_PROTEIN_GOAL = "protein_goal_grams";
    private static final int DEFAULT_PROTEIN_GOAL = 100;
    private static final String KEY_FIBER_GOAL = "fiber_goal_grams";
    private static final int DEFAULT_FIBER_GOAL = 30;

    private EditText editSpreadsheetId;
    private EditText editRetentionDays;
    private EditText editProteinGoal;
    private EditText editFiberGoal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        editSpreadsheetId = findViewById(R.id.editSpreadsheetId);
        editRetentionDays = findViewById(R.id.editRetentionDays);
        editProteinGoal = findViewById(R.id.editProteinGoal);
        editFiberGoal = findViewById(R.id.editFiberGoal);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnCleanup = findViewById(R.id.btnCleanup);

        String savedId = getSpreadsheetId(this);
        if (savedId != null) {
            editSpreadsheetId.setText(savedId);
        }

        int savedRetention = getRetentionDays(this);
        editRetentionDays.setText(String.valueOf(savedRetention));

        editProteinGoal.setText(String.valueOf(getProteinGoal(this)));
        editFiberGoal.setText(String.valueOf(getFiberGoal(this)));

        btnSave.setOnClickListener(v -> {
            String spreadsheetId = editSpreadsheetId.getText().toString().trim();
            saveSpreadsheetId(this, spreadsheetId);

            String retentionText = editRetentionDays.getText().toString().trim();
            if (!retentionText.isEmpty()) {
                try {
                    int days = Integer.parseInt(retentionText);
                    if (days >= 1) {
                        saveRetentionDays(this, days);
                    } else {
                        Toast.makeText(this, R.string.retention_invalid, Toast.LENGTH_SHORT).show();
                        return;
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(this, R.string.retention_invalid, Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            String proteinText = editProteinGoal.getText().toString().trim();
            if (!proteinText.isEmpty()) {
                try {
                    int protein = Integer.parseInt(proteinText);
                    if (protein >= 1) {
                        saveProteinGoal(this, protein);
                    } else {
                        Toast.makeText(this, R.string.goal_invalid, Toast.LENGTH_SHORT).show();
                        return;
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(this, R.string.goal_invalid, Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            String fiberText = editFiberGoal.getText().toString().trim();
            if (!fiberText.isEmpty()) {
                try {
                    int fiber = Integer.parseInt(fiberText);
                    if (fiber >= 1) {
                        saveFiberGoal(this, fiber);
                    } else {
                        Toast.makeText(this, R.string.goal_invalid, Toast.LENGTH_SHORT).show();
                        return;
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(this, R.string.goal_invalid, Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show();
            finish();
        });

        btnCleanup.setOnClickListener(v -> {
            Intent intent = new Intent(this, CleanupConfirmActivity.class);
            intent.putExtra(CleanupConfirmActivity.EXTRA_RETENTION_DAYS, getRetentionDays(this));
            startActivity(intent);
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

    public static void saveRetentionDays(Context context, int days) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_RETENTION_DAYS, days).apply();
    }

    public static int getRetentionDays(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_RETENTION_DAYS, DEFAULT_RETENTION_DAYS);
    }

    public static void saveProteinGoal(Context context, int grams) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_PROTEIN_GOAL, grams).apply();
    }

    public static int getProteinGoal(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_PROTEIN_GOAL, DEFAULT_PROTEIN_GOAL);
    }

    public static void saveFiberGoal(Context context, int grams) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_FIBER_GOAL, grams).apply();
    }

    public static int getFiberGoal(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_FIBER_GOAL, DEFAULT_FIBER_GOAL);
    }
}
