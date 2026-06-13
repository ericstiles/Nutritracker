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
import com.nutritrack.app.R;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodEntryDao;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.repository.SqliteEntryRepository;
import com.nutritrack.app.service.MealSyncService;
import com.nutritrack.app.pubsub.InstallationIdProvider;
import com.nutritrack.app.pubsub.PubSubConfig;
import com.nutritrack.app.pubsub.PubSubPublisherAdapter;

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

    private void setupButtons() {
        btnSave.setOnClickListener(v -> {
            double servings;
            try {
                servings = parseServings(editServings.getText().toString().trim());
            } catch (IllegalArgumentException e) {
                editServings.setError(getString(R.string.error_invalid_serving));
                btnSave.setEnabled(true);
                return;
            }

            Log.d(TAG, "btnSave: saving entry, newServings=" + servings + " newMeal=" + selectedMealCategory);
            btnSave.setEnabled(false);

            try {
                FoodEntryDao entryDao = new FoodEntryDao(DatabaseProvider.getDatabase(this));
                FoodListDao foodListDao = new FoodListDao(DatabaseProvider.getDatabase(this));
                SqliteEntryRepository repo = new SqliteEntryRepository(entryDao, foodListDao);
                repo.updateEntry(date, originalEntry, servings, selectedMealCategory);
                Log.d(TAG, "btnSave: saved to SQLite, finishing");
                publishMealChange(date);
                Toast.makeText(this, R.string.entry_updated, Toast.LENGTH_SHORT).show();
                finish();
            } catch (Exception e) {
                Log.e(TAG, "btnSave: FAILED", e);
                Toast.makeText(this, R.string.error_no_network, Toast.LENGTH_LONG).show();
                btnSave.setEnabled(true);
            }
        });

        Button btnCancel = findViewById(R.id.btnEditCancel);
        btnCancel.setOnClickListener(v -> {
            Log.d(TAG, "btnCancel: returning without saving");
            finish();
        });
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
}
