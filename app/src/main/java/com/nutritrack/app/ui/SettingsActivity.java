package com.nutritrack.app.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.nutritrack.app.BuildConfig;
import com.nutritrack.app.R;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.repository.SheetsFoodRepository;
import com.nutritrack.app.service.SheetsImportService;

public class SettingsActivity extends AppCompatActivity {

    private static final String TAG = "SettingsActivity";

    public static final String EXTRA_FROM_SETUP = "from_setup";

    private static final String PREFS_NAME = "nutritrack_settings";
    private static final String CREDENTIALS_PREFS_NAME = "nutritrack_credentials";
    private static final String KEY_SPREADSHEET_ID = "spreadsheet_id";
    private static final String KEY_PROTEIN_GOAL = "protein_goal_grams";
    private static final int DEFAULT_PROTEIN_GOAL = 100;
    private static final String KEY_FIBER_GOAL = "fiber_goal_grams";
    private static final int DEFAULT_FIBER_GOAL = 30;

    private boolean fromSetup;

    private EditText editSpreadsheetId;
    private EditText editProteinGoal;
    private EditText editFiberGoal;
    private EditText editTabDeleteCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ImageButton btnBack = findViewById(R.id.imgTitleBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());
        TextView titleView = findViewById(R.id.textTitleName);
        if (titleView != null) titleView.setText(R.string.settings_title);

        fromSetup = getIntent().getBooleanExtra(EXTRA_FROM_SETUP, false);

        TextView textSetupMessage = findViewById(R.id.textSetupMessage);
        if (fromSetup) {
            textSetupMessage.setVisibility(View.VISIBLE);
        }

        editSpreadsheetId = findViewById(R.id.editSpreadsheetId);
        editProteinGoal = findViewById(R.id.editProteinGoal);
        editFiberGoal = findViewById(R.id.editFiberGoal);
        editTabDeleteCount = findViewById(R.id.editTabDeleteCount);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnCleanup = findViewById(R.id.btnCleanup);
        View settingsBack = findViewById(R.id.imgTitleBack);
        if (settingsBack != null) settingsBack.setOnClickListener(v -> finish());

        String savedId = getSpreadsheetId(this);
        if (savedId != null) {
            editSpreadsheetId.setText(savedId);
        } else if (!BuildConfig.DEFAULT_SHEETS_ID.isEmpty()) {
            saveSpreadsheetId(this, BuildConfig.DEFAULT_SHEETS_ID);
            editSpreadsheetId.setText(BuildConfig.DEFAULT_SHEETS_ID);
        }

        editProteinGoal.setText(String.valueOf(getProteinGoal(this)));
        editFiberGoal.setText(String.valueOf(getFiberGoal(this)));

        btnSave.setOnClickListener(v -> {
            String spreadsheetId = editSpreadsheetId.getText().toString().trim();
            saveSpreadsheetId(this, spreadsheetId);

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
            if (fromSetup) {
                Intent intent = new Intent(this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
            finish();
        });

        btnCleanup.setOnClickListener(v -> {
            String countText = editTabDeleteCount.getText().toString().trim();
            if (countText.isEmpty()) {
                Toast.makeText(this, R.string.tab_delete_count_invalid, Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                int count = Integer.parseInt(countText);
                if (count >= 1) {
                    Intent intent = new Intent(this, CleanupConfirmActivity.class);
                    intent.putExtra(CleanupConfirmActivity.EXTRA_TAB_DELETE_COUNT, count);
                    startActivity(intent);
                } else {
                    Toast.makeText(this, R.string.tab_delete_count_invalid, Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, R.string.tab_delete_count_invalid, Toast.LENGTH_SHORT).show();
            }
        });

        Button btnImport = findViewById(R.id.btnImportFromSheets);
        TextView textImportProgress = findViewById(R.id.textImportProgress);
        btnImport.setOnClickListener(v -> {
            if (MainActivity.sharedCredential == null) {
                Toast.makeText(this, R.string.import_food_list_no_account, Toast.LENGTH_LONG).show();
                return;
            }
            btnImport.setEnabled(false);
            textImportProgress.setVisibility(View.VISIBLE);
            Log.d(TAG, "btnImport: starting food list import from Sheets");

            new Thread(() -> {
                try {
                    SheetsFoodRepository sheetsRepo = new SheetsFoodRepository(this, MainActivity.sharedCredential);
                    FoodListDao dao = new FoodListDao(DatabaseProvider.getDatabase(this));
                    SheetsImportService importService = new SheetsImportService(sheetsRepo, dao);
                    int count = importService.importFoodList();
                    Log.d(TAG, "btnImport: imported " + count + " items");
                    runOnUiThread(() -> {
                        textImportProgress.setVisibility(View.GONE);
                        btnImport.setEnabled(true);
                        Toast.makeText(this,
                                getString(R.string.import_food_list_success, count),
                                Toast.LENGTH_LONG).show();
                    });
                } catch (Exception e) {
                    Log.e(TAG, "btnImport: import failed", e);
                    runOnUiThread(() -> {
                        textImportProgress.setVisibility(View.GONE);
                        btnImport.setEnabled(true);
                        Toast.makeText(this,
                                getString(R.string.import_food_list_error, e.getMessage()),
                                Toast.LENGTH_LONG).show();
                    });
                }
            }).start();
        });
    }

    public static void saveSpreadsheetId(Context context, String id) {
        SharedPreferences prefs = context.getSharedPreferences(CREDENTIALS_PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_SPREADSHEET_ID, id).apply();
    }

    @Override
    public void onBackPressed() {
        if (fromSetup) {
            moveTaskToBack(true);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        if (fromSetup) {
            moveTaskToBack(true);
            return true;
        }
        finish();
        return true;
    }

    public static String getSpreadsheetId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(CREDENTIALS_PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_SPREADSHEET_ID, null);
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
