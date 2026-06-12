package com.nutritrack.app.ui;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.nutritrack.app.R;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodEntryDao;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.NewFoodListEntry;
import com.nutritrack.app.model.NutritionLabelData;
import com.nutritrack.app.pubsub.InstallationIdProvider;
import com.nutritrack.app.pubsub.PubSubConfig;
import com.nutritrack.app.pubsub.PubSubPublisherAdapter;
import com.nutritrack.app.pubsub.PublishException;
import com.nutritrack.app.repository.SheetsFoodRepository;
import com.nutritrack.app.repository.SqliteEntryRepository;
import com.nutritrack.app.service.FoodListSyncService;
import com.nutritrack.app.handler.FoodListChangeHandler;

public class AddFoodToListActivity extends AppCompatActivity {

    private static final String TAG = "AddFoodToList";

    private BroadcastReceiver foodListChangeReceiver;

    private EditText editFoodName;
    private EditText editCategory;
    private EditText editServingSize;
    private EditText editMeasurement;
    private EditText editCalories;
    private EditText editProtein;
    private EditText editTotalFat;
    private EditText editSatFat;
    private EditText editNetCarbs;
    private EditText editCarbohydrates;
    private EditText editFiber;
    private EditText editSugar;
    private EditText editCholesterol;
    private EditText editSodium;
    private EditText editPotassium;
    private TextView textFatCaloriesComputed;
    private Button btnSave;

    private final ActivityResultLauncher<Intent> scanLabelLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    NutritionLabelData data = (NutritionLabelData)
                            result.getData().getSerializableExtra(ScanLabelActivity.EXTRA_LABEL_DATA);
                    if (data != null) {
                        Log.d(TAG, "scanLabel: received label data");
                        populateFromLabelData(data);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_food_to_list);
        Log.d(TAG, "onCreate: starting");
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ImageButton btnBack = findViewById(R.id.imgTitleBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());
        TextView titleView = findViewById(R.id.textTitleName);
        if (titleView != null) titleView.setText(R.string.add_food_to_list_title);

        initViews();
        applyNumericFilters();
        applyTextFieldSelectAll();
        setupFatCaloriesAutoCompute();
        setupNetCarbsAutoCompute();
        setupScanLabelButton();
        setupSaveButton();
        setupCancelButton();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void initViews() {
        editFoodName = findViewById(R.id.editFoodName);
        editCategory = findViewById(R.id.editCategory);
        editServingSize = findViewById(R.id.editServingSize);
        editMeasurement = findViewById(R.id.editMeasurement);
        editCalories = findViewById(R.id.editCalories);
        editProtein = findViewById(R.id.editProtein);
        editTotalFat = findViewById(R.id.editTotalFat);
        editSatFat = findViewById(R.id.editSatFat);
        editNetCarbs = findViewById(R.id.editNetCarbs);
        editCarbohydrates = findViewById(R.id.editCarbohydrates);
        editFiber = findViewById(R.id.editFiber);
        editSugar = findViewById(R.id.editSugar);
        editCholesterol = findViewById(R.id.editCholesterol);
        editSodium = findViewById(R.id.editSodium);
        editPotassium = findViewById(R.id.editPotassium);
        textFatCaloriesComputed = findViewById(R.id.textFatCaloriesComputed);
        btnSave = findViewById(R.id.btnSaveFood);
    }

    private void applyNumericFilters() {
        InputFilter decimalFilter = new InputFilter() {
            @Override
            public CharSequence filter(CharSequence source, int start, int end,
                                       Spanned dest, int dstart, int dend) {
                String result = dest.toString().substring(0, dstart)
                        + source.subSequence(start, end)
                        + dest.toString().substring(dend);
                if (result.isEmpty() || result.equals(".")) return null;
                try {
                    Double.parseDouble(result);
                    return null;
                } catch (NumberFormatException e) {
                    return "";
                }
            }
        };
        EditText[] numericFields = {
                editServingSize, editCalories, editProtein, editTotalFat,
                editSatFat, editNetCarbs, editCarbohydrates, editFiber,
                editSugar, editCholesterol, editSodium, editPotassium
        };
        for (EditText field : numericFields) {
            field.setFilters(new InputFilter[]{decimalFilter});
            field.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) v.post(() -> ((EditText) v).selectAll());
            });
        }
    }

    private void applyTextFieldSelectAll() {
        EditText[] textFields = {editFoodName, editCategory, editMeasurement};
        for (EditText field : textFields) {
            field.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) v.post(() -> ((EditText) v).selectAll());
            });
        }
    }

    private void setupFatCaloriesAutoCompute() {
        editTotalFat.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                double totalFat = parseDouble(editTotalFat);
                double fatCalories = totalFat * 9;
                textFatCaloriesComputed.setText("Fat Calories: " + formatValue(fatCalories) + " (auto: Total Fat × 9)");
            }
        });
    }

    private void setupSaveButton() {
        btnSave.setOnClickListener(v -> {
            NewFoodListEntry entry = buildEntry();
            String validationError = entry.validate();

            if (validationError != null) {
                Toast.makeText(this, validationError, Toast.LENGTH_SHORT).show();
                return;
            }

            Log.d(TAG, "save: food='" + entry.getName() + "' category='" + entry.getCategory() + "'");
            btnSave.setEnabled(false);

            new Thread(() -> {
                try {
                    FoodEntryDao entryDao = new FoodEntryDao(DatabaseProvider.getDatabase(this));
                    FoodListDao foodListDao = new FoodListDao(DatabaseProvider.getDatabase(this));
                    SqliteEntryRepository sqliteRepo = new SqliteEntryRepository(entryDao, foodListDao);
                    FoodListSyncService syncService = buildFoodListSyncService();

                    syncService.addFoodItem(
                            entry,
                            (e) -> sqliteRepo.addFoodToList(e),
                            (e) -> {
                                if (MainActivity.sharedCredential != null) {
                                    SheetsFoodRepository sheetsFood =
                                            new SheetsFoodRepository(this, MainActivity.sharedCredential);
                                    sheetsFood.addFoodToList(e);
                                }
                            });

                    Log.d(TAG, "save: SUCCESS");
                    runOnUiThread(() -> {
                        Toast.makeText(this, R.string.food_saved, Toast.LENGTH_SHORT).show();
                        finish();
                    });
                } catch (PublishException e) {
                    Log.e(TAG, "save: publish FAILED", e);
                    runOnUiThread(() -> {
                        Toast.makeText(this,
                                "Sync failed — could not notify other apps",
                                Toast.LENGTH_LONG).show();
                        btnSave.setEnabled(true);
                    });
                } catch (Exception e) {
                    Log.e(TAG, "save: FAILED", e);
                    runOnUiThread(() -> {
                        Toast.makeText(this, R.string.error_no_network, Toast.LENGTH_LONG).show();
                        btnSave.setEnabled(true);
                    });
                }
            }).start();
        });
    }

    private void setupCancelButton() {
        Button btnCancel = findViewById(R.id.btnCancelAddFood);
        btnCancel.setOnClickListener(v -> {
            Log.d(TAG, "cancel: returning to dashboard");
            finish();
        });
    }

    private void setupNetCarbsAutoCompute() {
        TextWatcher netCarbsWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String carbsText = editCarbohydrates.getText().toString().trim();
                String fiberText = editFiber.getText().toString().trim();
                if (carbsText.isEmpty() || fiberText.isEmpty()) return;
                try {
                    double carbs = Double.parseDouble(carbsText);
                    double fiber = Double.parseDouble(fiberText);
                    double netCarbs = Math.max(0, carbs - fiber);
                    editNetCarbs.setText(formatValue(netCarbs));
                } catch (NumberFormatException e) {
                    // leave Net Carbs unchanged if either field is invalid
                }
            }
        };
        editCarbohydrates.addTextChangedListener(netCarbsWatcher);
        editFiber.addTextChangedListener(netCarbsWatcher);
    }

    private void setupScanLabelButton() {
        Button btnScanLabel = findViewById(R.id.btnScanLabel);
        btnScanLabel.setOnClickListener(v -> {
            Log.d(TAG, "scanLabel: launching ScanLabelActivity");
            Intent intent = new Intent(this, ScanLabelActivity.class);
            scanLabelLauncher.launch(intent);
        });
    }

    private void populateFromLabelData(NutritionLabelData data) {
        if (data.getServingSize() != null) {
            editServingSize.setText(formatValue(data.getServingSize()));
        }
        if (data.getMeasurement() != null) {
            editMeasurement.setText(data.getMeasurement());
        }
        if (data.getCalories() != null) {
            editCalories.setText(formatValue(data.getCalories()));
        }
        if (data.getProtein() != null) {
            editProtein.setText(formatValue(data.getProtein()));
        }
        if (data.getTotalFat() != null) {
            editTotalFat.setText(formatValue(data.getTotalFat()));
        }
        if (data.getSatFat() != null) {
            editSatFat.setText(formatValue(data.getSatFat()));
        }
        if (data.getNetCarbs() != null) {
            editNetCarbs.setText(formatValue(data.getNetCarbs()));
        }
        if (data.getCarbohydrates() != null) {
            editCarbohydrates.setText(formatValue(data.getCarbohydrates()));
        }
        if (data.getFiber() != null) {
            editFiber.setText(formatValue(data.getFiber()));
        }
        if (data.getSugar() != null) {
            editSugar.setText(formatValue(data.getSugar()));
        }
        if (data.getCholesterol() != null) {
            editCholesterol.setText(formatValue(data.getCholesterol()));
        }
        if (data.getSodium() != null) {
            editSodium.setText(formatValue(data.getSodium()));
        }
        if (data.getPotassium() != null) {
            editPotassium.setText(formatValue(data.getPotassium()));
        }
    }

    private NewFoodListEntry buildEntry() {
        return new NewFoodListEntry(
                getText(editFoodName),
                getText(editCategory),
                parseDouble(editServingSize),
                getText(editMeasurement),
                parseDouble(editCalories),
                parseDouble(editProtein),
                parseDouble(editTotalFat),
                parseDouble(editSatFat),
                parseDouble(editNetCarbs),
                parseDouble(editCarbohydrates),
                parseDouble(editFiber),
                parseDouble(editSugar),
                parseDouble(editCholesterol),
                parseDouble(editSodium),
                parseDouble(editPotassium)
        );
    }

    private FoodListSyncService buildFoodListSyncService() {
        String installId = InstallationIdProvider.getInstallationId(this);
        com.google.api.client.http.javanet.NetHttpTransport transport =
                new com.google.api.client.http.javanet.NetHttpTransport();
        com.google.api.client.json.gson.GsonFactory jsonFactory =
                com.google.api.client.json.gson.GsonFactory.getDefaultInstance();
        com.google.api.services.pubsub.Pubsub pubsub =
                new com.google.api.services.pubsub.Pubsub.Builder(
                        transport, jsonFactory, MainActivity.sharedCredential)
                        .setApplicationName("NutriTrack")
                        .build();
        PubSubPublisherAdapter publisher =
                new PubSubPublisherAdapter(pubsub, PubSubConfig.topicName(), installId);
        return new FoodListSyncService(publisher, installId);
    }

    private String getText(EditText editText) {
        return editText.getText().toString().trim();
    }

    private double parseDouble(EditText editText) {
        String text = editText.getText().toString().trim();
        if (text.isEmpty()) return 0;
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        foodListChangeReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context ctx, Intent intent) {
                Log.d(TAG, "onReceive: food list item changed by another device");
            }
        };
        registerReceiver(foodListChangeReceiver,
                new IntentFilter(FoodListChangeHandler.ACTION_FOOD_LIST_ITEM_CHANGED),
                Context.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (foodListChangeReceiver != null) {
            try { unregisterReceiver(foodListChangeReceiver); } catch (IllegalArgumentException ignored) {}
            foodListChangeReceiver = null;
        }
    }

    private String formatValue(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}
