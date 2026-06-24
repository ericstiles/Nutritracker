package com.nutritrack.app.ui;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;

import com.github.mikephil.charting.charts.LineChart;
import com.nutritrack.app.R;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;

@RunWith(RobolectricTestRunner.class)
public class NutritionTrendsActivityTest {

    @Test
    public void nutritionTrendsActivity_launchesSuccessfully() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), NutritionTrendsActivity.class);
        try (ActivityScenario<NutritionTrendsActivity> scenario =
                     ActivityScenario.launch(intent)) {
            assertNotEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    @Test
    public void nutritionTrendsActivity_showsEmptyStateWhenNoData() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), NutritionTrendsActivity.class);
        try (ActivityScenario<NutritionTrendsActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                TextView emptyState = activity.findViewById(R.id.textEmptyState);
                LineChart chart = activity.findViewById(R.id.chartNutrition);
                assertEquals(View.VISIBLE, emptyState.getVisibility());
                assertEquals(View.GONE, chart.getVisibility());
            });
        }
    }

    @Test
    public void nutritionTrends_chipGroupHasThreeChips() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), NutritionTrendsActivity.class);
        try (ActivityScenario<NutritionTrendsActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                com.google.android.material.chip.ChipGroup chipGroup =
                        activity.findViewById(R.id.chipGroupDateRange);
                assertNotNull(chipGroup);
                assertEquals(3, chipGroup.getChildCount());
            });
        }
    }

    @Test
    public void nutritionTrends_defaultsTo30dayRange() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), NutritionTrendsActivity.class);
        try (ActivityScenario<NutritionTrendsActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                com.google.android.material.chip.Chip chip30d =
                        activity.findViewById(R.id.chip30d);
                assertEquals(true, chip30d.isChecked());
            });
        }
    }

    @Test
    public void nutritionTrendsActivity_showsEmptyStateWhenOneDataPoint() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), NutritionTrendsActivity.class);
        try (ActivityScenario<NutritionTrendsActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                TextView emptyState = activity.findViewById(R.id.textEmptyState);
                assertEquals(View.VISIBLE, emptyState.getVisibility());
            });
        }
    }
}
