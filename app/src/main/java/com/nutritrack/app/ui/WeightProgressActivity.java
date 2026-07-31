package com.nutritrack.app.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.nutritrack.app.R;
import com.nutritrack.app.db.DailySnapshotDao;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.model.WeightEntry;
import com.nutritrack.app.repository.DailySnapshotRepository;
import com.nutritrack.app.util.WeightChartXAxisRenderer;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class WeightProgressActivity extends AppCompatActivity {

    public static final String EXTRA_DATE = "date";

    private LineChart chartWeight;
    private TextView textEmptyState;
    private ChipGroup chipGroupDateRange;
    private DailySnapshotRepository snapshotRepository;
    private String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weight_progress);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("Weight Trend");
        }

        String passedDate = getIntent().getStringExtra(EXTRA_DATE);
        selectedDate = (passedDate != null) ? passedDate
                : new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());

        chartWeight = findViewById(R.id.chartWeight);
        textEmptyState = findViewById(R.id.textEmptyState);
        chipGroupDateRange = findViewById(R.id.chipGroupDateRange);
        FloatingActionButton fabLogWeight = findViewById(R.id.fabLogWeight);

        snapshotRepository = new DailySnapshotRepository(new DailySnapshotDao(DatabaseProvider.getDatabase(this)));

        configureChart();

        chipGroupDateRange.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int days = daysForCheckedChip(checkedIds.get(0));
                loadWeightData(days);
            }
        });

        fabLogWeight.setOnClickListener(v -> {
            Intent intent = new Intent(this, WeightEntryActivity.class);
            intent.putExtra(WeightEntryActivity.EXTRA_DATE, selectedDate);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        int days = daysForCheckedChip(chipGroupDateRange.getCheckedChipId());
        loadWeightData(days);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void configureChart() {
        chartWeight.getDescription().setEnabled(false);
        chartWeight.setTouchEnabled(true);
        chartWeight.setDragEnabled(true);
        chartWeight.setScaleEnabled(false);
        chartWeight.getLegend().setEnabled(false);

        XAxis xAxis = chartWeight.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelRotationAngle(-45f);

        // MPAndroidChart's stock XAxisRenderer caps forced label positions at 25
        // and only draws text at near-exact integer axis positions, so it can
        // never place one label slot per day for a 30/90-day range. Swap in a
        // renderer that computes exactly one integer position per day instead.
        chartWeight.setXAxisRenderer(new WeightChartXAxisRenderer(
                chartWeight.getViewPortHandler(), xAxis, chartWeight.getTransformer(YAxis.AxisDependency.LEFT)));

        chartWeight.getAxisRight().setEnabled(false);
    }

    void loadWeightData(int days) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String endDate = sdf.format(Calendar.getInstance().getTime());

        List<WeightEntry> history = snapshotRepository.getWeightHistory(endDate, days);
        Collections.reverse(history); // repository returns most-recent-first; chart needs oldest-first

        chartWeight.setVisibility(View.VISIBLE);
        textEmptyState.setVisibility(View.GONE);

        List<Entry> entries = new ArrayList<>();
        List<String> dateLabels = new ArrayList<>();
        int labelInterval = labelIntervalForDays(days);
        int todayIndex = history.size() - 1;
        for (int dayIndex = 0; dayIndex < history.size(); dayIndex++) {
            WeightEntry weightEntry = history.get(dayIndex);
            if (weightEntry.weightLbs != null) {
                entries.add(new Entry(dayIndex, weightEntry.weightLbs.floatValue()));
            }
            // Anchor thinning to today (not period start) so the current day always keeps a label.
            int distanceFromToday = todayIndex - dayIndex;
            boolean onInterval = distanceFromToday % labelInterval == 0;
            boolean hasRecordedWeight = weightEntry.weightLbs != null;
            dateLabels.add((onInterval || hasRecordedWeight) ? formatDateLabel(weightEntry.date) : "");
        }

        LineDataSet dataSet = new LineDataSet(entries, "Weight (lbs)");
        dataSet.setColor(Color.parseColor("#1976D2"));
        dataSet.setCircleColor(Color.parseColor("#1976D2"));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(3f);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.LINEAR);

        XAxis xAxis = chartWeight.getXAxis();
        xAxis.setAxisMinimum(0f);
        xAxis.setAxisMaximum(days - 1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(dateLabels));
        chartWeight.setData(new LineData(dataSet));
        chartWeight.invalidate();
    }

    private int labelIntervalForDays(int days) {
        if (days <= 7) return 1;
        if (days <= 30) return 5;
        return 9;
    }

    private int daysForCheckedChip(int chipId) {
        if (chipId == R.id.chip7d) return 7;
        if (chipId == R.id.chip90d) return 90;
        return 30;
    }

    private String formatDateLabel(String isoDate) {
        if (isoDate.length() >= 10) {
            return isoDate.substring(5);
        }
        return isoDate;
    }
}
