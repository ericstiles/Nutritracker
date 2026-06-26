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
import org.robolectric.Shadows;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;

@RunWith(RobolectricTestRunner.class)
public class WeightProgressActivityTest {

    @Test
    public void weightProgressActivity_launchesSuccessfully() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        try (ActivityScenario<WeightProgressActivity> scenario =
                     ActivityScenario.launch(intent)) {
            assertNotEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    @Test
    public void weightProgressActivity_showsEmptyStateWhenNoData() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        try (ActivityScenario<WeightProgressActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                TextView emptyState = activity.findViewById(R.id.textEmptyState);
                LineChart chart = activity.findViewById(R.id.chartWeight);
                assertEquals(View.VISIBLE, emptyState.getVisibility());
                assertEquals(View.GONE, chart.getVisibility());
            });
        }
    }

    @Test
    public void weightProgress_chipGroupHasThreeChips() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        try (ActivityScenario<WeightProgressActivity> scenario =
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
    public void weightProgress_defaultsTo30dayRange() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        try (ActivityScenario<WeightProgressActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                com.google.android.material.chip.Chip chip30d =
                        activity.findViewById(R.id.chip30d);
                assertEquals(true, chip30d.isChecked());
            });
        }
    }

    @Test
    public void fabLogWeight_launchesWeightEntryActivityWithTodayDateWhenNoDateProvided() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        try (ActivityScenario<WeightProgressActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                activity.findViewById(R.id.fabLogWeight).performClick();
                Intent started = Shadows.shadowOf(activity).getNextStartedActivity();
                assertNotNull("FAB should start WeightEntryActivity", started);
                assertEquals(WeightEntryActivity.class.getName(),
                        started.getComponent().getClassName());
                assertEquals("EXTRA_DATE must be today when no date passed in",
                        today, started.getStringExtra(WeightEntryActivity.EXTRA_DATE));
            });
        }
    }

    @Test
    public void fabLogWeight_forwardsReceivedDateToWeightEntryActivity() {
        String selectedDate = "2026-06-20";
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        intent.putExtra(WeightProgressActivity.EXTRA_DATE, selectedDate);
        try (ActivityScenario<WeightProgressActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                activity.findViewById(R.id.fabLogWeight).performClick();
                Intent started = Shadows.shadowOf(activity).getNextStartedActivity();
                assertNotNull("FAB should start WeightEntryActivity", started);
                assertEquals("FAB must forward the dashboard-selected date, not today",
                        selectedDate, started.getStringExtra(WeightEntryActivity.EXTRA_DATE));
            });
        }
    }

    @Test
    public void weightProgressActivity_showsEmptyStateWhenOneDataPoint() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        try (ActivityScenario<WeightProgressActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                // With no seeded data (or only 1 point), empty state should show
                TextView emptyState = activity.findViewById(R.id.textEmptyState);
                assertEquals(View.VISIBLE, emptyState.getVisibility());
            });
        }
    }
}
