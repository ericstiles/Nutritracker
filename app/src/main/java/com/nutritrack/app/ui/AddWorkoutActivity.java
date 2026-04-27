package com.nutritrack.app.ui;

import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.nutritrack.app.R;
import com.nutritrack.app.model.WorkoutEntry;
import com.nutritrack.app.model.WorkoutInputKind;
import com.nutritrack.app.model.WorkoutType;
import com.nutritrack.app.repository.SheetsWorkoutRepository;

public class AddWorkoutActivity extends AppCompatActivity {

    private static final String TAG = "AddWorkoutActivity";
    public static final String EXTRA_DATE = "extra_date";

    private String date;
    private WorkoutType selectedType;

    private TextInputLayout layoutWorkoutValue;
    private TextInputEditText editWorkoutValue;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_workout);

        date = getIntent().getStringExtra(EXTRA_DATE);
        if (date == null) {
            Log.e(TAG, "onCreate: missing EXTRA_DATE, finishing");
            finish();
            return;
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.add_workout_button);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView textDate = findViewById(R.id.textWorkoutDate);
        textDate.setText(date);

        layoutWorkoutValue = findViewById(R.id.layoutWorkoutValue);
        editWorkoutValue = findViewById(R.id.editWorkoutValue);
        btnSave = findViewById(R.id.btnSaveWorkout);

        setupWorkoutTypeSpinner();

        btnSave.setOnClickListener(v -> onSaveClicked());
    }

    private void setupWorkoutTypeSpinner() {
        Spinner spinner = findViewById(R.id.spinnerWorkoutType);
        ArrayAdapter<WorkoutType> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                WorkoutType.values());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedType = WorkoutType.values()[position];
                updateInputField(selectedType.getInputKind());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // no-op
            }
        });
    }

    private void updateInputField(WorkoutInputKind inputKind) {
        editWorkoutValue.setText("");
        layoutWorkoutValue.setError(null);

        switch (inputKind) {
            case MILES:
                layoutWorkoutValue.setHint(getString(R.string.workout_label_miles));
                editWorkoutValue.setInputType(
                        InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
                break;
            case MINUTES:
                layoutWorkoutValue.setHint(getString(R.string.workout_label_minutes));
                editWorkoutValue.setInputType(
                        InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
                break;
            case TEXT:
                layoutWorkoutValue.setHint(getString(R.string.workout_label_notes));
                editWorkoutValue.setInputType(InputType.TYPE_CLASS_TEXT);
                break;
            case COUNT:
                layoutWorkoutValue.setHint(getString(R.string.workout_label_count));
                editWorkoutValue.setInputType(InputType.TYPE_CLASS_NUMBER);
                break;
        }
    }

    static boolean isZeroCountRejected(WorkoutInputKind kind, String value) {
        if (kind != WorkoutInputKind.COUNT) return false;
        try {
            return Integer.parseInt(value) <= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void onSaveClicked() {
        String value = editWorkoutValue.getText() != null
                ? editWorkoutValue.getText().toString().trim()
                : "";

        if (value.isEmpty()) {
            layoutWorkoutValue.setError(getString(R.string.workout_error_empty_value));
            return;
        }

        if (isZeroCountRejected(selectedType.getInputKind(), value)) {
            layoutWorkoutValue.setError(getString(R.string.workout_error_zero_count));
            return;
        }

        layoutWorkoutValue.setError(null);
        btnSave.setEnabled(false);

        GoogleAccountCredential credential = MainActivity.sharedCredential;
        if (credential == null) {
            Toast.makeText(this, R.string.error_sign_in_required, Toast.LENGTH_LONG).show();
            btnSave.setEnabled(true);
            return;
        }

        WorkoutEntry entry = new WorkoutEntry(date, selectedType, value);
        Log.d(TAG, "onSaveClicked: saving " + entry.getWorkoutType().getDisplayLabel()
                + " = " + entry.getValue() + " for date " + entry.getDate());

        new Thread(() -> {
            try {
                new SheetsWorkoutRepository(this, credential).appendWorkout(entry);
                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.workout_saved_toast, Toast.LENGTH_SHORT).show();
                    finish();
                });
            } catch (Exception e) {
                Log.e(TAG, "onSaveClicked: FAILED", e);
                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.workout_error_save_failed,
                            Toast.LENGTH_LONG).show();
                    btnSave.setEnabled(true);
                });
            }
        }).start();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
