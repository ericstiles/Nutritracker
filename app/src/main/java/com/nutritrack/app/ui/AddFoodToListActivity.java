package com.nutritrack.app.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.nutritrack.app.R;
import com.nutritrack.app.model.NewFoodListEntry;
import com.nutritrack.app.repository.SheetsFoodRepository;
import com.nutritrack.app.repository.SheetsEntryRepository;

public class AddFoodToListActivity extends AppCompatActivity {

    private static final String TAG = "AddFoodToList";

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_food_to_list);
        Log.d(TAG, "onCreate: starting");

        initViews();
        setupFatCaloriesAutoCompute();
        setupSaveButton();
        setupCancelButton();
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

            GoogleAccountCredential credential = MainActivity.sharedCredential;
            if (credential == null) {
                Log.e(TAG, "save: no credential available");
                Toast.makeText(this, R.string.error_sign_in_required, Toast.LENGTH_LONG).show();
                btnSave.setEnabled(true);
                return;
            }

            SheetsEntryRepository entryRepository = new SheetsEntryRepository(this, credential);
            SheetsFoodRepository foodRepository = new SheetsFoodRepository(this, credential);

            new Thread(() -> {
                try {
                    entryRepository.addFoodToList(entry);
                    foodRepository.refreshFoodList();
                    Log.d(TAG, "save: SUCCESS");

                    runOnUiThread(() -> {
                        Toast.makeText(this, R.string.food_saved, Toast.LENGTH_SHORT).show();
                        finish();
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

    private String formatValue(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}
