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
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.nutritrack.app.R;
import com.nutritrack.app.db.DailySnapshotDao;
import com.nutritrack.app.db.DatabaseProvider;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class WeightProgressActivity extends AppCompatActivity {

    public static final String EXTRA_DATE = "date";

    private LineChart chartWeight;
    private TextView textEmptyState;
    private ChipGroup chipGroupDateRange;
    private DailySnapshotDao snapshotDao;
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

        snapshotDao = new DailySnapshotDao(DatabaseProvider.getDatabase(this));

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

        chartWeight.getAxisRight().setEnabled(false);
    }

    void loadWeightData(int days) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        Calendar cal = Calendar.getInstance();
        String endDate = sdf.format(cal.getTime());
        cal.add(Calendar.DAY_OF_YEAR, -(days - 1));
        String startDate = sdf.format(cal.getTime());

        Map<String, Double> weights = new TreeMap<>(
                snapshotDao.getWeightsForDateRange(startDate, endDate));

        if (weights.size() < 2) {
            chartWeight.setVisibility(View.GONE);
            textEmptyState.setVisibility(View.VISIBLE);
            chartWeight.clear();
            return;
        }

        chartWeight.setVisibility(View.VISIBLE);
        textEmptyState.setVisibility(View.GONE);

        List<Entry> entries = new ArrayList<>();
        List<String> dateLabels = new ArrayList<>();
        int index = 0;
        for (Map.Entry<String, Double> entry : weights.entrySet()) {
            entries.add(new Entry(index, entry.getValue().floatValue()));
            dateLabels.add(formatDateLabel(entry.getKey()));
            index++;
        }

        LineDataSet dataSet = new LineDataSet(entries, "Weight (lbs)");
        dataSet.setColor(Color.parseColor("#1976D2"));
        dataSet.setCircleColor(Color.parseColor("#1976D2"));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(3f);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.LINEAR);

        chartWeight.getXAxis().setValueFormatter(new IndexAxisValueFormatter(dateLabels));
        chartWeight.setData(new LineData(dataSet));
        chartWeight.invalidate();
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
