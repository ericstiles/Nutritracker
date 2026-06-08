package com.nutritrack.app.ui;

import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.nutritrack.app.R;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.WorkoutEntryDao;
import com.nutritrack.app.model.WorkoutEntry;
import com.nutritrack.app.model.WorkoutInputKind;
import com.nutritrack.app.model.WorkoutType;
import com.nutritrack.app.repository.SqliteWorkoutRepository;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddWorkoutActivity extends AppCompatActivity {

    private static final String TAG = "AddWorkoutActivity";
    public static final String EXTRA_DATE = "extra_date";

    private String date;
    private WorkoutType selectedType;

    private LinearLayout layoutWorkoutHistory;
    private TextView textWorkoutNoEntries;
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

        layoutWorkoutHistory = findViewById(R.id.layoutWorkoutHistory);
        textWorkoutNoEntries = findViewById(R.id.textWorkoutNoEntries);
        layoutWorkoutValue = findViewById(R.id.layoutWorkoutValue);
        editWorkoutValue = findViewById(R.id.editWorkoutValue);
        btnSave = findViewById(R.id.btnSaveWorkout);

        setupWorkoutTypeSpinner();
        loadWorkoutHistory();

        btnSave.setOnClickListener(v -> onSaveClicked());
    }

    private void loadWorkoutHistory() {
        new Thread(() -> {
            WorkoutEntryDao dao = new WorkoutEntryDao(DatabaseProvider.getDatabase(this));
            List<WorkoutEntry> entries = dao.getByDate(date);
            runOnUiThread(() -> buildHistoryRows(entries));
        }).start();
    }

    private void buildHistoryRows(List<WorkoutEntry> entries) {
        layoutWorkoutHistory.removeAllViews();
        if (entries.isEmpty()) {
            textWorkoutNoEntries.setVisibility(View.VISIBLE);
            return;
        }
        textWorkoutNoEntries.setVisibility(View.GONE);
        for (WorkoutEntry entry : entries) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);

            TextView label = new TextView(this);
            label.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            String displayTime = formatTimeForDisplay(entry.getTime());
            String labelText = entry.getWorkoutType().getDisplayLabel() + ": " + entry.getValue();
            if (!displayTime.isEmpty()) {
                labelText += "  " + displayTime;
            }
            label.setText(labelText);
            label.setTextSize(14f);
            row.addView(label);

            ImageButton editBtn = new ImageButton(this);
            editBtn.setImageResource(android.R.drawable.ic_menu_edit);
            editBtn.setBackground(null);
            editBtn.setContentDescription(getString(R.string.workout_edit_title));
            editBtn.setOnClickListener(v -> showEditDialog(entry));
            row.addView(editBtn);

            ImageButton deleteBtn = new ImageButton(this);
            deleteBtn.setImageResource(android.R.drawable.ic_menu_delete);
            deleteBtn.setBackground(null);
            deleteBtn.setContentDescription(getString(R.string.workout_delete_confirm_title));
            deleteBtn.setOnClickListener(v -> showDeleteConfirmation(entry));
            row.addView(deleteBtn);

            layoutWorkoutHistory.addView(row);
        }
    }

    private void showDeleteConfirmation(WorkoutEntry entry) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.workout_delete_confirm_title)
                .setMessage(R.string.workout_delete_confirm_message)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    new Thread(() -> {
                        WorkoutEntryDao dao = new WorkoutEntryDao(DatabaseProvider.getDatabase(this));
                        dao.deleteById(entry.getId());
                        runOnUiThread(() -> {
                            Toast.makeText(this, R.string.workout_deleted_toast, Toast.LENGTH_SHORT).show();
                            loadWorkoutHistory();
                        });
                    }).start();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showEditDialog(WorkoutEntry entry) {
        EditText editText = new EditText(this);
        editText.setText(entry.getValue());
        editText.setInputType(InputType.TYPE_CLASS_TEXT);
        editText.setSelectAllOnFocus(true);

        new AlertDialog.Builder(this)
                .setTitle(R.string.workout_edit_title)
                .setView(editText)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    String newValue = editText.getText().toString().trim();
                    if (newValue.isEmpty()) return;
                    new Thread(() -> {
                        WorkoutEntryDao dao = new WorkoutEntryDao(DatabaseProvider.getDatabase(this));
                        dao.updateValue(entry.getId(), newValue);
                        runOnUiThread(() -> {
                            Toast.makeText(this, R.string.workout_updated_toast, Toast.LENGTH_SHORT).show();
                            loadWorkoutHistory();
                        });
                    }).start();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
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

    static String formatTimeForDisplay(String time) {
        if (time == null || time.isEmpty()) return "";
        try {
            Date parsed = new SimpleDateFormat("HH:mm", Locale.US).parse(time);
            return new SimpleDateFormat("h:mm a", Locale.getDefault()).format(parsed);
        } catch (ParseException e) {
            return "";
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

        String time = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
        WorkoutEntry entry = new WorkoutEntry(0L, date, selectedType, value, time);
        Log.d(TAG, "onSaveClicked: saving " + entry.getWorkoutType().getDisplayLabel()
                + " = " + entry.getValue() + " for date " + entry.getDate());

        try {
            WorkoutEntryDao dao = new WorkoutEntryDao(DatabaseProvider.getDatabase(this));
            new SqliteWorkoutRepository(dao).appendWorkout(entry);
            Toast.makeText(this, R.string.workout_saved_toast, Toast.LENGTH_SHORT).show();
            editWorkoutValue.setText("");
            Spinner spinner = findViewById(R.id.spinnerWorkoutType);
            spinner.setSelection(0);
            btnSave.setEnabled(true);
            loadWorkoutHistory();
        } catch (Exception e) {
            Log.e(TAG, "onSaveClicked: FAILED", e);
            Toast.makeText(this, R.string.workout_error_save_failed, Toast.LENGTH_LONG).show();
            btnSave.setEnabled(true);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
