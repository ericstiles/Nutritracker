package com.nutritrack.app.ui;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.nutritrack.app.R;
import com.nutritrack.app.db.DailySnapshotDao;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.model.WeightEntry;
import com.nutritrack.app.pubsub.InstallationIdProvider;
import com.nutritrack.app.pubsub.PubSubConfig;
import com.nutritrack.app.pubsub.PubSubPublisherAdapter;
import com.nutritrack.app.repository.DailySnapshotRepository;
import com.nutritrack.app.repository.SheetsWeightRepository;
import com.nutritrack.app.service.WeightSyncService;
import com.nutritrack.app.handler.WeightChangeHandler;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class WeightEntryActivity extends AppCompatActivity {

    public static final String EXTRA_DATE = "date";

    private String date;
    private DailySnapshotRepository repo;
    private BroadcastReceiver weightChangeReceiver;

    private TextInputEditText editTextWeightEntry;
    private TextView textWeightEntryDate;
    private TextView textWeightAvg;
    private RecyclerView recyclerWeightHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weight_entry);

        date = getIntent().getStringExtra(EXTRA_DATE);
        repo = new DailySnapshotRepository(
                new DailySnapshotDao(DatabaseProvider.getDatabase(this)));

        textWeightEntryDate = findViewById(R.id.textWeightEntryDate);
        editTextWeightEntry = findViewById(R.id.editTextWeightEntry);
        textWeightAvg = findViewById(R.id.textWeightAvg);
        recyclerWeightHistory = findViewById(R.id.recyclerWeightHistory);

        recyclerWeightHistory.setLayoutManager(new LinearLayoutManager(this));

        textWeightEntryDate.setText(formatDateForDisplay(date));

        Button btnSave = findViewById(R.id.btnSaveWeightEntry);
        btnSave.setOnClickListener(v -> saveAndFinish());

        loadCurrentWeight();
        loadWeightHistory();
        loadWeeklyAverage();
    }

    private void loadCurrentWeight() {
        new Thread(() -> {
            Double weight = repo.getWeightForDate(date);
            runOnUiThread(() -> {
                if (weight != null) {
                    editTextWeightEntry.setText(String.format(Locale.US, "%.1f", weight));
                }
            });
        }).start();
    }

    private void loadWeightHistory() {
        new Thread(() -> {
            List<WeightEntry> history = repo.getWeightHistory(date);
            runOnUiThread(() -> {
                WeightHistoryAdapter adapter = new WeightHistoryAdapter(history);
                recyclerWeightHistory.setAdapter(adapter);
            });
        }).start();
    }

    private void loadWeeklyAverage() {
        new Thread(() -> {
            Double avg = repo.getWeeklyAverageWeight(date);
            runOnUiThread(() -> {
                if (avg != null) {
                    textWeightAvg.setText(getString(R.string.weight_avg_label, avg));
                } else {
                    textWeightAvg.setText(R.string.weight_avg_no_data);
                }
            });
        }).start();
    }

    private void saveAndFinish() {
        String raw = editTextWeightEntry.getText() != null
                ? editTextWeightEntry.getText().toString().trim() : "";

        if (raw.isEmpty()) {
            new Thread(() -> repo.saveWeightForDate(date, null)).start();
            setResult(RESULT_OK);
            finish();
            return;
        }

        double value;
        try {
            value = Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            editTextWeightEntry.setError(getString(R.string.weight_error_invalid));
            return;
        }

        if (value < 150 || value > 250) {
            editTextWeightEntry.setError(getString(R.string.weight_error_range));
            return;
        }

        Button btnSave = findViewById(R.id.btnSaveWeightEntry);
        btnSave.setEnabled(false);

        WeightSyncService weightSync = buildWeightSyncService();
        weightSync.saveAndNotify(date, value,
                (d, w) -> {
                    repo.saveWeightForDate(d, w);
                    if (MainActivity.sharedCredential != null) {
                        SheetsWeightRepository sheetsWeight =
                                new SheetsWeightRepository(SettingsActivity.getSpreadsheetId(WeightEntryActivity.this),
                                        MainActivity.sharedCredential);
                        sheetsWeight.pushWeight(d, w);
                    }
                },
                () -> runOnUiThread(() -> {
                    Toast.makeText(WeightEntryActivity.this,
                            "Weight saved", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                }),
                () -> runOnUiThread(() ->
                        Toast.makeText(WeightEntryActivity.this,
                                "Weight saved — could not notify other apps",
                                Toast.LENGTH_SHORT).show()));
    }

    private WeightSyncService buildWeightSyncService() {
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
        return new WeightSyncService(publisher, installId);
    }

    @Override
    protected void onResume() {
        super.onResume();
        weightChangeReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context ctx, Intent intent) {
                loadCurrentWeight();
                loadWeightHistory();
                loadWeeklyAverage();
            }
        };
        registerReceiver(weightChangeReceiver,
                new IntentFilter(WeightChangeHandler.ACTION_WEIGHT_ENTRY_CHANGED),
                Context.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (weightChangeReceiver != null) {
            try { unregisterReceiver(weightChangeReceiver); } catch (IllegalArgumentException ignored) {}
            weightChangeReceiver = null;
        }
    }

    private String formatDateForDisplay(String isoDate) {
        try {
            String[] parts = isoDate.split("-");
            Calendar cal = Calendar.getInstance();
            cal.set(Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1]) - 1,
                    Integer.parseInt(parts[2]));
            return new SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(cal.getTime());
        } catch (Exception e) {
            return isoDate;
        }
    }
}
