package com.nutritrack.app.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.nutritrack.app.BuildConfig;
import com.nutritrack.app.R;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.repository.SheetsFoodRepository;
import com.nutritrack.app.service.SheetsImportService;
import com.nutritrack.app.pubsub.PubSubConfig;

public class SettingsActivity extends AppCompatActivity {

    private static final String TAG = "SettingsActivity";

    public static final String EXTRA_FROM_SETUP = "from_setup";

    private static final String PREFS_NAME = "nutritrack_settings";
    private static final String KEY_SPREADSHEET_ID = "spreadsheet_id";
    private static final String KEY_GCP_PROJECT_ID = "gcp_project_id";
    private static final String KEY_PROTEIN_GOAL = "protein_goal_grams";
    private static final int DEFAULT_PROTEIN_GOAL = 100;
    private static final String KEY_FIBER_GOAL = "fiber_goal_grams";
    private static final int DEFAULT_FIBER_GOAL = 30;

    private static final String KEY_BODY_SEX = "body_sex";
    private static final String KEY_BODY_AGE = "body_age";
    private static final String KEY_BODY_WEIGHT_LBS = "body_weight_lbs";
    private static final String KEY_BODY_HEIGHT_FEET = "body_height_feet";
    private static final String KEY_BODY_HEIGHT_INCHES = "body_height_inches";
    private static final String KEY_BODY_ACTIVITY_LEVEL = "body_activity_level";
    private static final String KEY_BODY_WEIGHT_GOAL = "body_weight_goal";

    private boolean fromSetup;

    private EditText editSpreadsheetId;
    private EditText editGcpProjectId;
    private EditText editProteinGoal;
    private EditText editFiberGoal;
    private EditText editTabDeleteCount;
    private RadioGroup radioGroupSex;
    private EditText editBodyAge;
    private EditText editBodyWeightLbs;
    private EditText editBodyHeightFeet;
    private EditText editBodyHeightInches;
    private Spinner spinnerActivityLevel;
    private Spinner spinnerWeightGoal;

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
        editGcpProjectId = findViewById(R.id.editGcpProjectId);
        editProteinGoal = findViewById(R.id.editProteinGoal);
        editFiberGoal = findViewById(R.id.editFiberGoal);
        editTabDeleteCount = findViewById(R.id.editTabDeleteCount);
        radioGroupSex = findViewById(R.id.radioGroupSex);
        editBodyAge = findViewById(R.id.editBodyAge);
        editBodyWeightLbs = findViewById(R.id.editBodyWeightLbs);
        editBodyHeightFeet = findViewById(R.id.editBodyHeightFeet);
        editBodyHeightInches = findViewById(R.id.editBodyHeightInches);
        spinnerActivityLevel = findViewById(R.id.spinnerActivityLevel);
        spinnerWeightGoal = findViewById(R.id.spinnerWeightGoal);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnCleanup = findViewById(R.id.btnCleanup);

        SwitchCompat switchPubSub = findViewById(R.id.switchPubSubEnabled);
        switchPubSub.setChecked(isPubSubEnabled(this));
        switchPubSub.setOnCheckedChangeListener((btn, isChecked) -> setPubSubEnabled(this, isChecked));

        String savedId = getSpreadsheetId(this);
        if (savedId != null) {
            editSpreadsheetId.setText(savedId);
        } else if (!BuildConfig.DEFAULT_SHEETS_ID.isEmpty()) {
            saveSpreadsheetId(this, BuildConfig.DEFAULT_SHEETS_ID);
            editSpreadsheetId.setText(BuildConfig.DEFAULT_SHEETS_ID);
        }

        String savedProjectId = getGcpProjectId(this);
        if (!savedProjectId.isEmpty()) {
            editGcpProjectId.setText(savedProjectId);
        }

        editProteinGoal.setText(String.valueOf(getProteinGoal(this)));
        editFiberGoal.setText(String.valueOf(getFiberGoal(this)));

        populateBodyStatsFields();

        btnSave.setOnClickListener(v -> {
            String spreadsheetId = editSpreadsheetId.getText().toString().trim();
            saveSpreadsheetId(this, spreadsheetId);

            String gcpProjectId = editGcpProjectId.getText().toString().trim();
            saveGcpProjectId(this, gcpProjectId);
            PubSubConfig.PROJECT_ID = gcpProjectId;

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

            if (!validateAndSaveBodyStats()) {
                return;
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
                    SheetsFoodRepository sheetsRepo = new SheetsFoodRepository(this, MainActivity.sharedCredential, getSpreadsheetId(this));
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

        Button btnManageQuickPicks = findViewById(R.id.btnManageQuickPicks);
        if (btnManageQuickPicks != null) {
            btnManageQuickPicks.setOnClickListener(v ->
                    startActivity(new Intent(this, ManageQuickPicksActivity.class)));
        }
    }

    public static void saveSpreadsheetId(Context context, String id) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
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
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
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

    private void populateBodyStatsFields() {
        String sex = getBodySex(this);
        if ("MALE".equals(sex)) {
            radioGroupSex.check(R.id.radioMale);
        } else if ("FEMALE".equals(sex)) {
            radioGroupSex.check(R.id.radioFemale);
        }

        int age = getBodyAge(this);
        if (age > 0) {
            editBodyAge.setText(String.valueOf(age));
        }

        int weight = getBodyWeightLbs(this);
        if (weight > 0) {
            editBodyWeightLbs.setText(String.valueOf(weight));
        }

        int feet = getBodyHeightFeet(this);
        if (feet >= 0) {
            editBodyHeightFeet.setText(String.valueOf(feet));
        }

        int inches = getBodyHeightInches(this);
        if (inches >= 0) {
            editBodyHeightInches.setText(String.valueOf(inches));
        }

        String activityLevel = getBodyActivityLevel(this);
        if (!activityLevel.isEmpty()) {
            String[] values = getResources().getStringArray(R.array.activity_level_values);
            for (int i = 0; i < values.length; i++) {
                if (values[i].equals(activityLevel)) {
                    spinnerActivityLevel.setSelection(i);
                    break;
                }
            }
        }

        String weightGoal = getBodyWeightGoal(this);
        if (!weightGoal.isEmpty()) {
            String[] goalValues = getResources().getStringArray(R.array.weight_goal_values);
            for (int i = 0; i < goalValues.length; i++) {
                if (goalValues[i].equals(weightGoal)) {
                    spinnerWeightGoal.setSelection(i);
                    break;
                }
            }
        }
    }

    private boolean validateAndSaveBodyStats() {
        String ageText = editBodyAge.getText().toString().trim();
        String weightText = editBodyWeightLbs.getText().toString().trim();
        String feetText = editBodyHeightFeet.getText().toString().trim();
        String inchesText = editBodyHeightInches.getText().toString().trim();

        boolean anyBodyStatEntered = !ageText.isEmpty() || !weightText.isEmpty()
                || !feetText.isEmpty() || !inchesText.isEmpty()
                || radioGroupSex.getCheckedRadioButtonId() != -1;

        if (!anyBodyStatEntered) {
            return true;
        }

        if (!ageText.isEmpty()) {
            try {
                int age = Integer.parseInt(ageText);
                if (age < 10 || age > 120) {
                    Toast.makeText(this, R.string.body_stats_error_age, Toast.LENGTH_SHORT).show();
                    return false;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, R.string.body_stats_error_age, Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        if (!weightText.isEmpty()) {
            try {
                int weight = Integer.parseInt(weightText);
                if (weight < 50 || weight > 700) {
                    Toast.makeText(this, R.string.body_stats_error_weight, Toast.LENGTH_SHORT).show();
                    return false;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, R.string.body_stats_error_weight, Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        if (!feetText.isEmpty() || !inchesText.isEmpty()) {
            try {
                int feet = feetText.isEmpty() ? 0 : Integer.parseInt(feetText);
                int inches = inchesText.isEmpty() ? 0 : Integer.parseInt(inchesText);
                int totalInches = (feet * 12) + inches;
                if (totalInches < 36 || totalInches > 107) {
                    Toast.makeText(this, R.string.body_stats_error_height, Toast.LENGTH_SHORT).show();
                    return false;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, R.string.body_stats_error_height, Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        int checkedId = radioGroupSex.getCheckedRadioButtonId();
        if (checkedId == R.id.radioMale) {
            saveBodySex(this, "MALE");
        } else if (checkedId == R.id.radioFemale) {
            saveBodySex(this, "FEMALE");
        }

        if (!ageText.isEmpty()) {
            saveBodyAge(this, Integer.parseInt(ageText));
        }

        if (!weightText.isEmpty()) {
            saveBodyWeightLbs(this, Integer.parseInt(weightText));
        }

        if (!feetText.isEmpty()) {
            saveBodyHeightFeet(this, Integer.parseInt(feetText));
        }

        if (!inchesText.isEmpty()) {
            saveBodyHeightInches(this, Integer.parseInt(inchesText));
        }

        int spinnerPos = spinnerActivityLevel.getSelectedItemPosition();
        String[] values = getResources().getStringArray(R.array.activity_level_values);
        if (spinnerPos >= 0 && spinnerPos < values.length) {
            saveBodyActivityLevel(this, values[spinnerPos]);
        }

        int goalPos = spinnerWeightGoal.getSelectedItemPosition();
        String[] goalValues = getResources().getStringArray(R.array.weight_goal_values);
        if (goalPos >= 0 && goalPos < goalValues.length) {
            saveBodyWeightGoal(this, goalValues[goalPos]);
        }

        return true;
    }

    public static void saveBodySex(Context context, String sex) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_BODY_SEX, sex).apply();
    }

    public static String getBodySex(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_BODY_SEX, "");
    }

    public static void saveBodyAge(Context context, int age) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_BODY_AGE, age).apply();
    }

    public static int getBodyAge(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_BODY_AGE, 0);
    }

    public static void saveBodyWeightLbs(Context context, int weightLbs) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_BODY_WEIGHT_LBS, weightLbs).apply();
    }

    public static int getBodyWeightLbs(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_BODY_WEIGHT_LBS, 0);
    }

    public static void saveBodyHeightFeet(Context context, int feet) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_BODY_HEIGHT_FEET, feet).apply();
    }

    public static int getBodyHeightFeet(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_BODY_HEIGHT_FEET, -1);
    }

    public static void saveBodyHeightInches(Context context, int inches) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_BODY_HEIGHT_INCHES, inches).apply();
    }

    public static int getBodyHeightInches(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_BODY_HEIGHT_INCHES, -1);
    }

    public static void saveBodyActivityLevel(Context context, String activityLevel) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_BODY_ACTIVITY_LEVEL, activityLevel).apply();
    }

    public static String getBodyActivityLevel(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_BODY_ACTIVITY_LEVEL, "");
    }

    public static void saveBodyWeightGoal(Context context, String goal) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_BODY_WEIGHT_GOAL, goal).apply();
    }

    public static String getBodyWeightGoal(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_BODY_WEIGHT_GOAL, "");
    }

    public static int getWeightGoalDeficit(Context context) {
        return deficitForGoalValue(getBodyWeightGoal(context));
    }

    static int deficitForGoalValue(String goalValue) {
        if (goalValue == null) return 0;
        switch (goalValue) {
            case "LOSE_HALF":     return 250;
            case "LOSE_ONE":      return 500;
            case "LOSE_ONE_HALF": return 750;
            case "LOSE_TWO":      return 1000;
            default:              return 0;
        }
    }

    public static void saveGcpProjectId(Context context, String projectId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_GCP_PROJECT_ID, projectId).apply();
    }

    public static String getGcpProjectId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_GCP_PROJECT_ID, "");
    }

    public static boolean isPubSubEnabled(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean("pubsub_enabled", true);
    }

    public static void setPubSubEnabled(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean("pubsub_enabled", enabled).apply();
    }
}
