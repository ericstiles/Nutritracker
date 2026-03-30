package com.nutritrack.app.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.nutritrack.app.R;
import com.nutritrack.app.cache.DailyDataCache;
import com.nutritrack.app.cache.SyncFailureCallback;
import com.nutritrack.app.cache.SyncOperationType;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.SheetEntry;

import java.util.LinkedHashMap;
import java.util.Map;

public class EditEntryActivity extends AppCompatActivity {

    private static final String TAG = "EditEntryActivity";
    private static final double STEP = 0.25;
    private static final double MIN_SERVINGS = 0.25;

    public static final String EXTRA_DATE = "extra_date";
    public static final String EXTRA_FOOD_NAME = "extra_food_name";
    public static final String EXTRA_SERVING_COUNT = "extra_serving_count";
    public static final String EXTRA_MEAL_CATEGORY = "extra_meal_category";
    public static final String EXTRA_ROW_INDEX = "extra_row_index";

    private String date;
    private SheetEntry originalEntry;
    private double currentServings;
    private MealCategory selectedMealCategory;

    private EditText editServings;
    private Button btnSave;
    private ViewGroup chipGroupMeal;

    private final Map<Integer, MealCategory> chipToCategory = new LinkedHashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_entry);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        date = getIntent().getStringExtra(EXTRA_DATE);
        String foodName = getIntent().getStringExtra(EXTRA_FOOD_NAME);
        double servingCount = getIntent().getDoubleExtra(EXTRA_SERVING_COUNT, 1.0);
        String mealCategoryName = getIntent().getStringExtra(EXTRA_MEAL_CATEGORY);
        int rowIndex = getIntent().getIntExtra(EXTRA_ROW_INDEX, -1);

        if (date == null || foodName == null || mealCategoryName == null || rowIndex < 0) {
            Log.e(TAG, "onCreate: missing required extras, finishing");
            finish();
            return;
        }

        MealCategory mealCategory = MealCategory.valueOf(mealCategoryName);
        originalEntry = new SheetEntry(foodName, servingCount, mealCategory, rowIndex);
        currentServings = servingCount;
        selectedMealCategory = mealCategory;

        Log.d(TAG, "onCreate: editing entry '" + foodName + "' servings=" + servingCount + " meal=" + mealCategory);

        ImageButton btnBack = findViewById(R.id.imgTitleBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        initViews();
        displayEntryInfo();
        setupStepper();
        setupMealSelection();
        setupButtons();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void initViews() {
        editServings = findViewById(R.id.editEditServings);
        btnSave = findViewById(R.id.btnEditSave);
        chipGroupMeal = findViewById(R.id.chipGroupEditMeal);
        View initBack = findViewById(R.id.imgTitleBack);
        if (initBack != null) initBack.setOnClickListener(v -> finish());
    }

    private void displayEntryInfo() {
        TextView titleView = findViewById(R.id.textTitleName);
        if (titleView != null) titleView.setText(originalEntry.getFoodName());
        editServings.setText(String.valueOf(currentServings));
    }

    private void setupStepper() {
        Button btnMinus = findViewById(R.id.btnEditMinus);
        Button btnPlus = findViewById(R.id.btnEditPlus);

        btnMinus.setOnClickListener(v -> {
            if (currentServings > MIN_SERVINGS) {
                currentServings = Math.max(MIN_SERVINGS, currentServings - STEP);
                editServings.setText(String.valueOf(currentServings));
            }
        });

        btnPlus.setOnClickListener(v -> {
            currentServings += STEP;
            editServings.setText(String.valueOf(currentServings));
        });
    }

    private void setupMealSelection() {
        chipToCategory.put(R.id.chipEditBreakfast, MealCategory.BREAKFAST);
        chipToCategory.put(R.id.chipEditSnack1, MealCategory.SNACK_1);
        chipToCategory.put(R.id.chipEditLunch, MealCategory.LUNCH);
        chipToCategory.put(R.id.chipEditSnack2, MealCategory.SNACK_2);
        chipToCategory.put(R.id.chipEditDinner, MealCategory.DINNER);
        chipToCategory.put(R.id.chipEditSnack3, MealCategory.SNACK_3);

        for (Map.Entry<Integer, MealCategory> entry : chipToCategory.entrySet()) {
            Chip chip = findViewById(entry.getKey());
            // Pre-select current meal category
            chip.setChecked(entry.getValue() == selectedMealCategory);

            chip.setOnClickListener(v -> {
                for (int id : chipToCategory.keySet()) {
                    Chip other = findViewById(id);
                    other.setChecked(id == entry.getKey());
                }
                selectedMealCategory = entry.getValue();
            });
        }
    }

    private void setupButtons() {
        btnSave.setOnClickListener(v -> {
            Log.d(TAG, "btnSave: saving entry, newServings=" + currentServings + " newMeal=" + selectedMealCategory);
            btnSave.setEnabled(false);

            GoogleAccountCredential credential = MainActivity.sharedCredential;
            if (credential == null) {
                Log.e(TAG, "btnSave: no credential available");
                Toast.makeText(this, R.string.error_sign_in_required, Toast.LENGTH_LONG).show();
                btnSave.setEnabled(true);
                return;
            }

            SyncFailureCallback syncFailureCallback = (failDate, opType) ->
                    Toast.makeText(this, R.string.sync_failed_toast, Toast.LENGTH_LONG).show();

            // Write-through: update cache immediately, then sync in background
            DailyDataCache.getInstance().applyEdit(
                    date, originalEntry, currentServings, selectedMealCategory,
                    credential, this, syncFailureCallback);

            Log.d(TAG, "btnSave: cache updated, finishing");
            Toast.makeText(this, R.string.entry_updated, Toast.LENGTH_SHORT).show();
            finish();
        });

        Button btnCancel = findViewById(R.id.btnEditCancel);
        btnCancel.setOnClickListener(v -> {
            Log.d(TAG, "btnCancel: returning without saving");
            finish();
        });
    }
}
