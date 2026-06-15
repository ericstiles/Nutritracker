package com.nutritrack.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.chip.Chip;
import com.google.gson.Gson;
import com.nutritrack.app.R;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodEntryDao;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.db.MealQuickPickDao;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.NutritionPreview;
import com.nutritrack.app.repository.SqliteEntryRepository;
import com.nutritrack.app.repository.SqliteQuickPickRepository;
import com.nutritrack.app.service.MealSyncService;
import com.nutritrack.app.service.NutritionCalculator;
import com.nutritrack.app.pubsub.InstallationIdProvider;
import com.nutritrack.app.pubsub.PubSubConfig;
import com.nutritrack.app.pubsub.PubSubPublisherAdapter;

import android.text.Editable;
import android.text.TextWatcher;

import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FoodDetailActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE_MODE = "recipe_mode";
    public static final String EXTRA_FOOD_NAME = "food_name";
    public static final String EXTRA_SERVING_COUNT = "serving_count";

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
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());
        TextView titleView = findViewById(R.id.textTitleName);
        if (titleView != null) titleView.setText(food.getName());

        currentServings = food.getDefaultServings() > 0 ? food.getDefaultServings() : 1.0;
        initViews();
        updateNutrition();
        setupStepper();
        setupMealSelection();
        if (getIntent().getStringExtra("meal_category") != null) {
            findViewById(R.id.mealSelectionGroup).setVisibility(android.view.View.GONE);
        }
        boolean recipeMode = getIntent().getBooleanExtra(EXTRA_RECIPE_MODE, false);
        if (recipeMode) {
            if (chipGroupMeal != null) chipGroupMeal.setVisibility(View.GONE);
            ViewGroup mealGroup = findViewById(R.id.mealSelectionGroup);
            if (mealGroup != null) mealGroup.setVisibility(View.GONE);
            btnInsert.setText("Add to Recipe");
        }
        setupInsertButton(recipeMode);
        setupCancelButton();
        setupQuickPicks();
        setupDefaultServings();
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

    static double parseServings(String raw) {
        if (raw == null || raw.isEmpty()) {
            throw new IllegalArgumentException("Servings field is empty");
        }
        double value;
        try {
            value = Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Servings is not a valid number: " + raw);
        }
        if (value < MIN_SERVINGS) {
            throw new IllegalArgumentException("Servings below minimum: " + value);
        }
        return value;
    }

    static MealCategory parseMealCategoryExtra(String extra) {
        if (extra == null) return null;
        try {
            return MealCategory.valueOf(extra);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private void setupInsertButton(boolean recipeMode) {
        btnInsert.setOnClickListener(v -> {
            double servings;
            try {
                servings = parseServings(editServings.getText().toString().trim());
            } catch (IllegalArgumentException e) {
                editServings.setError(getString(R.string.error_invalid_serving));
                btnInsert.setEnabled(true);
                return;
            }

            if (recipeMode) {
                Intent result = new Intent();
                result.putExtra(EXTRA_FOOD_NAME, food.getName());
                result.putExtra(EXTRA_SERVING_COUNT, servings);
                setResult(RESULT_OK, result);
                finish();
                return;
            }

            if (selectedMealCategory == null) {
                Toast.makeText(this, "Please select a meal category", Toast.LENGTH_SHORT).show();
                return;
            }

            Log.d(TAG, "insertEntry: meal=" + selectedMealCategory.getDisplayLabel() + " food=" + food.getName() + " servings=" + servings);
            btnInsert.setEnabled(false);

            FoodEntry entry = new FoodEntry(food.getName(), servings, selectedMealCategory,
                    food.getCalories(), food.getFatCalories(), food.getProtein(),
                    food.getTotalFat(), food.getSatFat(), food.getCarbohydrates(),
                    food.getCarbs(), food.getFiber(), food.getSugar(),
                    food.getCholesterol(), food.getSodium(), food.getPotassium());

            String date = DashboardActivity.selectedTabName != null
                    ? DashboardActivity.selectedTabName
                    : new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());

            Log.d(TAG, "insertEntry: saving to SQLite, date=" + date);

            try {
                FoodEntryDao entryDao = new FoodEntryDao(DatabaseProvider.getDatabase(this));
                FoodListDao foodListDao = new FoodListDao(DatabaseProvider.getDatabase(this));
                SqliteEntryRepository repo = new SqliteEntryRepository(entryDao, foodListDao);
                repo.insertEntry(entry, date);
                Log.d(TAG, "insertEntry: saved to SQLite, finishing");
                publishMealChange(date);
                Toast.makeText(this, R.string.entry_inserted, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } catch (Exception e) {
                Log.e(TAG, "insertEntry: FAILED", e);
                Toast.makeText(this, R.string.error_no_network, Toast.LENGTH_LONG).show();
                btnInsert.setEnabled(true);
            }
        });
    }

    private void setupQuickPicks() {
        SqliteQuickPickRepository repo = new SqliteQuickPickRepository(
                new MealQuickPickDao(DatabaseProvider.getDatabase(this)));

        Map<MealCategory, List<String>> allPicks = repo.getAllQuickPicks();

        Map<Integer, MealCategory> chipToQpCategory = new LinkedHashMap<>();
        chipToQpCategory.put(R.id.chipQpBreakfast, MealCategory.BREAKFAST);
        chipToQpCategory.put(R.id.chipQpSnack1, MealCategory.SNACK_1);
        chipToQpCategory.put(R.id.chipQpLunch, MealCategory.LUNCH);
        chipToQpCategory.put(R.id.chipQpSnack2, MealCategory.SNACK_2);
        chipToQpCategory.put(R.id.chipQpDinner, MealCategory.DINNER);
        chipToQpCategory.put(R.id.chipQpSnack3, MealCategory.SNACK_3);

        for (Map.Entry<Integer, MealCategory> entry : chipToQpCategory.entrySet()) {
            Chip chip = findViewById(entry.getKey());
            MealCategory category = entry.getValue();

            List<String> picks = allPicks.get(category);
            boolean isSet = picks != null && picks.contains(food.getName());
            chip.setChecked(isSet);

            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    repo.setQuickPick(food.getName(), category);
                    Toast.makeText(this, R.string.quick_pick_set_toast, Toast.LENGTH_SHORT).show();
                } else {
                    repo.removeQuickPick(food.getName(), category);
                    Toast.makeText(this, R.string.quick_pick_removed_toast, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void setupDefaultServings() {
        TextInputLayout layout = findViewById(R.id.layoutDefaultServings);
        EditText editDefaultServings = findViewById(R.id.editDefaultServings);
        double stored = food.getDefaultServings();
        if (stored > 0) {
            editDefaultServings.setText(String.valueOf(stored));
        }
        FoodListDao dao = new FoodListDao(DatabaseProvider.getDatabase(this));
        editDefaultServings.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString().trim();
                if (text.isEmpty()) {
                    layout.setError(null);
                    return;
                }
                try {
                    double value = Double.parseDouble(text);
                    if (value >= MIN_SERVINGS) {
                        layout.setError(null);
                        dao.updateDefaultServings(food.getName(), value);
                    } else {
                        layout.setError(getString(R.string.default_servings_error));
                    }
                } catch (NumberFormatException e) {
                    layout.setError(getString(R.string.default_servings_error));
                }
            }
        });
    }

    private void setupCancelButton() {
        View titleBack = findViewById(R.id.imgTitleBack);
        if (titleBack != null) titleBack.setOnClickListener(v -> {
            Log.d(TAG, "btnBack: returning to search screen without saving");
            finish();
        });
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

    private void publishMealChange(String date) {
        if (MainActivity.sharedCredential == null) return;
        if (!SettingsActivity.isPubSubEnabled(this)) return;
        String installId = InstallationIdProvider.getInstallationId(this);
        com.google.api.services.pubsub.Pubsub pubsub =
                new com.google.api.services.pubsub.Pubsub.Builder(
                        new com.google.api.client.http.javanet.NetHttpTransport(),
                        com.google.api.client.json.gson.GsonFactory.getDefaultInstance(),
                        MainActivity.sharedCredential)
                        .setApplicationName("NutriTrack")
                        .build();
        MealSyncService mealSync = new MealSyncService(
                new PubSubPublisherAdapter(pubsub, PubSubConfig.topicName(), installId),
                installId);
        new Thread(() -> mealSync.notifyChange(date)).start();
    }

    public Food getFood() {
        return food;
    }

    public double getCurrentServings() {
        return currentServings;
    }
}
