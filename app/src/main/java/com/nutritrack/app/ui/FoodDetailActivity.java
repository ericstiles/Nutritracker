package com.nutritrack.app.ui;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import android.view.ViewGroup;

import com.google.android.material.chip.Chip;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.gson.Gson;
import com.nutritrack.app.R;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.NutritionPreview;
import com.nutritrack.app.repository.SheetsEntryRepository;
import com.nutritrack.app.service.NutritionCalculator;

import java.util.LinkedHashMap;
import java.util.Map;

public class FoodDetailActivity extends AppCompatActivity {

    private static final String TAG = "FoodDetailActivity";
    private static final double STEP = 0.25;
    private static final double MIN_SERVINGS = 0.25;

    private Food food;
    private double currentServings = 1.0;
    private MealCategory selectedMealCategory;

    private EditText editServings;
    private TextView textServingUnit;
    private TextView textCalories;
    private TextView textFatCalories;
    private TextView textProtein;
    private TextView textFiber;
    private TextView textCarbs;
    private Button btnInsert;
    private ViewGroup chipGroupMeal;

    private final Map<Integer, MealCategory> chipToCategory = new LinkedHashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_detail);

        String foodJson = getIntent().getStringExtra("food_json");
        Log.d(TAG, "onCreate: received food_json=" + foodJson);
        if (foodJson != null) {
            food = new Gson().fromJson(foodJson, Food.class);
        }

        if (food == null) {
            Log.e(TAG, "onCreate: food is null, finishing");
            finish();
            return;
        }
        Log.d(TAG, "onCreate: displaying food '" + food.getName() + "'");
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(food.getName());
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ImageButton btnBack = findViewById(R.id.imgTitleBack);
        btnBack.setOnClickListener(v -> finish());
        TextView titleView = findViewById(R.id.textTitleName);
        titleView.setText(food.getName());

        initViews();
        updateNutrition();
        setupStepper();
        setupMealSelection();
        if (getIntent().getStringExtra("meal_category") != null) {
            findViewById(R.id.mealSelectionGroup).setVisibility(android.view.View.GONE);
        }
        setupInsertButton();
        setupCancelButton();
    }

    private void initViews() {
        editServings = findViewById(R.id.editServings);
        textServingUnit = findViewById(R.id.textServingUnit);
        textCalories = findViewById(R.id.textCalories);
        textFatCalories = findViewById(R.id.textFatCalories);
        textProtein = findViewById(R.id.textProtein);
        textFiber = findViewById(R.id.textFiber);
        textCarbs = findViewById(R.id.textCarbs);
        btnInsert = findViewById(R.id.btnInsert);
        chipGroupMeal = findViewById(R.id.chipGroupMeal);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void setupStepper() {
        Button btnMinus = findViewById(R.id.btnMinus);
        Button btnPlus = findViewById(R.id.btnPlus);

        btnMinus.setOnClickListener(v -> {
            if (currentServings > MIN_SERVINGS) {
                currentServings = Math.max(MIN_SERVINGS, currentServings - STEP);
                updateNutrition();
            }
        });

        btnPlus.setOnClickListener(v -> {
            currentServings += STEP;
            updateNutrition();
        });
    }

    private void setupMealSelection() {
        chipToCategory.put(R.id.chipBreakfast, MealCategory.BREAKFAST);
        chipToCategory.put(R.id.chipSnack1, MealCategory.SNACK_1);
        chipToCategory.put(R.id.chipLunch, MealCategory.LUNCH);
        chipToCategory.put(R.id.chipSnack2, MealCategory.SNACK_2);
        chipToCategory.put(R.id.chipDinner, MealCategory.DINNER);
        chipToCategory.put(R.id.chipSnack3, MealCategory.SNACK_3);

        for (Map.Entry<Integer, MealCategory> entry : chipToCategory.entrySet()) {
            Chip chip = findViewById(entry.getKey());
            chip.setOnClickListener(v -> {
                // Uncheck all other chips
                for (int id : chipToCategory.keySet()) {
                    Chip other = findViewById(id);
                    other.setChecked(id == entry.getKey());
                }
                selectedMealCategory = entry.getValue();
            });
        }

        MealCategory preselected = parseMealCategoryExtra(getIntent().getStringExtra("meal_category"));
        if (preselected != null) {
            for (Map.Entry<Integer, MealCategory> entry : chipToCategory.entrySet()) {
                if (entry.getValue() == preselected) {
                    Chip chip = findViewById(entry.getKey());
                    chip.setChecked(true);
                    selectedMealCategory = preselected;
                    break;
                }
            }
        }
    }

    static MealCategory parseMealCategoryExtra(String extra) {
        if (extra == null) return null;
        try {
            return MealCategory.valueOf(extra);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private void setupInsertButton() {
        btnInsert.setOnClickListener(v -> {
            if (selectedMealCategory == null) {
                Toast.makeText(this, "Please select a meal category", Toast.LENGTH_SHORT).show();
                return;
            }

            Log.d(TAG, "insertEntry: meal=" + selectedMealCategory.getDisplayLabel() + " food=" + food.getName() + " servings=" + currentServings);
            btnInsert.setEnabled(false);

            FoodEntry entry = new FoodEntry(food.getName(), currentServings, selectedMealCategory);

            GoogleAccountCredential credential = getMainActivityCredential();
            if (credential == null) {
                Log.e(TAG, "insertEntry: no credential available");
                Toast.makeText(this, R.string.error_sign_in_required, Toast.LENGTH_LONG).show();
                btnInsert.setEnabled(true);
                return;
            }

            SheetsEntryRepository entryRepository = new SheetsEntryRepository(this, credential);
            String targetTab = DashboardActivity.selectedTabName != null
                    ? DashboardActivity.selectedTabName
                    : SheetsEntryRepository.todayTabName();

            Log.d(TAG, "insertEntry: starting background thread, targetTab=" + targetTab);
            new Thread(() -> {
                try {
                    entryRepository.ensureDailyTabExists(targetTab);
                    entryRepository.insertEntry(entry, targetTab);
                    Log.d(TAG, "insertEntry: SUCCESS");

                    runOnUiThread(() -> {
                        Toast.makeText(this, R.string.entry_inserted, Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    });
                } catch (IllegalStateException e) {
                    Log.e(TAG, "insertEntry: FAILED (state error)", e);
                    runOnUiThread(() -> {
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                        btnInsert.setEnabled(true);
                    });
                } catch (Exception e) {
                    Log.e(TAG, "insertEntry: FAILED", e);
                    runOnUiThread(() -> {
                        Toast.makeText(this, R.string.error_no_network, Toast.LENGTH_LONG).show();
                        btnInsert.setEnabled(true);
                    });
                }
            }).start();
        });
    }

    private GoogleAccountCredential getMainActivityCredential() {
        // Retrieve credential stored by MainActivity
        return MainActivity.sharedCredential;
    }

    private void setupCancelButton() {
        Button btnCancel = findViewById(R.id.btnCancelDetail);
        btnCancel.setOnClickListener(v -> {
            Log.d(TAG, "btnCancel: returning to search screen without saving");
            finish();
        });
    }

    private void updateNutrition() {
        editServings.setText(String.valueOf(currentServings));

        double adjustedSize = Math.round(food.getServingSize() * currentServings * 100.0) / 100.0;
        textServingUnit.setText(adjustedSize + " " + food.getServingUnit() + " per serving");

        NutritionPreview preview = NutritionCalculator.calculate(food, currentServings);

        textCalories.setText(String.valueOf(preview.getCalories()));
        textFatCalories.setText(String.valueOf(preview.getFatCalories()));
        textProtein.setText(String.valueOf(preview.getProtein()));
        textFiber.setText(String.valueOf(preview.getFiber()));
        textCarbs.setText(String.valueOf(preview.getCarbs()));
    }

    public Food getFood() {
        return food;
    }

    public double getCurrentServings() {
        return currentServings;
    }
}
