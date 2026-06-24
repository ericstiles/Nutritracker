package com.nutritrack.app.ui;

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
import com.nutritrack.app.R;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodEntryDao;
import com.nutritrack.app.model.DailyTotals;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class NutritionTrendsActivity extends AppCompatActivity {

    private static final int COLOR_CALORIES = Color.parseColor("#E53935");
    private static final int COLOR_PROTEIN = Color.parseColor("#1E88E5");
    private static final int COLOR_CARBS = Color.parseColor("#43A047");
    private static final int COLOR_FAT = Color.parseColor("#FB8C00");

    private LineChart chartNutrition;
    private TextView textEmptyState;
    private ChipGroup chipGroupDateRange;
    private FoodEntryDao foodEntryDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nutrition_trends);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("Nutrition Trends");
        }

        chartNutrition = findViewById(R.id.chartNutrition);
        textEmptyState = findViewById(R.id.textEmptyState);
        chipGroupDateRange = findViewById(R.id.chipGroupDateRange);

        foodEntryDao = new FoodEntryDao(DatabaseProvider.getDatabase(this));

        configureChart();

        chipGroupDateRange.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int days = daysForCheckedChip(checkedIds.get(0));
                loadNutritionData(days);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        int days = daysForCheckedChip(chipGroupDateRange.getCheckedChipId());
        loadNutritionData(days);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void configureChart() {
        chartNutrition.getDescription().setEnabled(false);
        chartNutrition.setTouchEnabled(true);
        chartNutrition.setDragEnabled(true);
        chartNutrition.setScaleEnabled(false);

        XAxis xAxis = chartNutrition.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelRotationAngle(-45f);

        chartNutrition.getAxisRight().setEnabled(false);
    }

    void loadNutritionData(int days) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        Calendar cal = Calendar.getInstance();
        String endDate = sdf.format(cal.getTime());
        cal.add(Calendar.DAY_OF_YEAR, -(days - 1));
        String startDate = sdf.format(cal.getTime());

        Map<String, DailyTotals> totalsMap = new TreeMap<>(
                foodEntryDao.getDailyTotalsForDateRange(startDate, endDate));

        if (totalsMap.size() < 2) {
            chartNutrition.setVisibility(View.GONE);
            textEmptyState.setVisibility(View.VISIBLE);
            chartNutrition.clear();
            return;
        }

        chartNutrition.setVisibility(View.VISIBLE);
        textEmptyState.setVisibility(View.GONE);

        List<Entry> caloriesEntries = new ArrayList<>();
        List<Entry> proteinEntries = new ArrayList<>();
        List<Entry> carbsEntries = new ArrayList<>();
        List<Entry> fatEntries = new ArrayList<>();
        List<String> dateLabels = new ArrayList<>();

        int index = 0;
        for (Map.Entry<String, DailyTotals> entry : totalsMap.entrySet()) {
            DailyTotals t = entry.getValue();
            caloriesEntries.add(new Entry(index, (float) t.getCalories()));
            proteinEntries.add(new Entry(index, (float) t.getProtein()));
            carbsEntries.add(new Entry(index, (float) t.getCarbs()));
            fatEntries.add(new Entry(index, (float) t.getFat()));
            dateLabels.add(formatDateLabel(entry.getKey()));
            index++;
        }

        LineDataSet caloriesSet = createDataSet(caloriesEntries, "Calories", COLOR_CALORIES);
        LineDataSet proteinSet = createDataSet(proteinEntries, "Protein (g)", COLOR_PROTEIN);
        LineDataSet carbsSet = createDataSet(carbsEntries, "Carbs (g)", COLOR_CARBS);
        LineDataSet fatSet = createDataSet(fatEntries, "Fat (g)", COLOR_FAT);

        chartNutrition.getXAxis().setValueFormatter(new IndexAxisValueFormatter(dateLabels));
        chartNutrition.setData(new LineData(caloriesSet, proteinSet, carbsSet, fatSet));
        chartNutrition.invalidate();
    }

    private LineDataSet createDataSet(List<Entry> entries, String label, int color) {
        LineDataSet dataSet = new LineDataSet(entries, label);
        dataSet.setColor(color);
        dataSet.setCircleColor(color);
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(2f);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.LINEAR);
        return dataSet;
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
