package com.nutritrack.app.ui;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.nutritrack.app.R;
import com.nutritrack.app.db.DailySnapshotDao;
import com.nutritrack.app.db.DatabaseProvider;

import org.junit.After;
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
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class WeightProgressActivityTest {

    @After
    public void tearDown() {
        // DatabaseProvider caches a singleton SQLiteDatabase across tests in this run,
        // so seeded weights must be cleared to keep tests isolated from each other.
        DatabaseProvider.getDatabase(RuntimeEnvironment.getApplication())
                .execSQL("DELETE FROM daily_snapshots");
    }

    @Test
    public void weightProgressActivity_launchesSuccessfully() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        try (ActivityScenario<WeightProgressActivity> scenario =
                     ActivityScenario.launch(intent)) {
            assertNotEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    @Test
    public void weightProgressActivity_showsChartWhenNoData() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        try (ActivityScenario<WeightProgressActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                TextView emptyState = activity.findViewById(R.id.textEmptyState);
                LineChart chart = activity.findViewById(R.id.chartWeight);
                assertEquals("Chart must stay visible even with zero recorded weights (FR-004)",
                        View.VISIBLE, chart.getVisibility());
                assertEquals(View.GONE, emptyState.getVisibility());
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
    public void weightProgressActivity_showsChartWhenOneDataPoint() {
        seedWeight(today(), 180.0);
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        try (ActivityScenario<WeightProgressActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                TextView emptyState = activity.findViewById(R.id.textEmptyState);
                LineChart chart = activity.findViewById(R.id.chartWeight);
                assertEquals("Chart must stay visible with a single recorded weight (FR-004)",
                        View.VISIBLE, chart.getVisibility());
                assertEquals(View.GONE, emptyState.getVisibility());
            });
        }
    }

    @Test
    public void weightProgress_sevenDayChart_spansFullWeekWithSparseEntries() {
        seedWeight(today(), 180.0);
        seedWeight(daysAgo(4), 182.0);
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        try (ActivityScenario<WeightProgressActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                activity.findViewById(R.id.chip7d).performClick();
                LineChart chart = activity.findViewById(R.id.chartWeight);
                assertEquals("Only recorded days should have a plotted point (FR-002)",
                        2, chart.getData().getDataSetByIndex(0).getEntryCount());
                assertEquals("Axis must span the full 7-day period regardless of sparse data (FR-001/FR-003)",
                        0f, chart.getXAxis().getAxisMinimum(), 0.01f);
                assertEquals(6f, chart.getXAxis().getAxisMaximum(), 0.01f);
                IndexAxisValueFormatter formatter =
                        (IndexAxisValueFormatter) chart.getXAxis().getValueFormatter();
                assertEquals(7, formatter.getValues().length);
            });
        }
    }

    @Test
    public void weightProgress_singleRecordedWeight_producesOneEntryNoLine() {
        seedWeight(today(), 180.0);
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        try (ActivityScenario<WeightProgressActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                activity.findViewById(R.id.chip7d).performClick();
                LineChart chart = activity.findViewById(R.id.chartWeight);
                assertEquals("A single recorded weight yields exactly one entry (FR-004a)",
                        1, chart.getData().getDataSetByIndex(0).getEntryCount());
            });
        }
    }

    @Test
    public void weightProgress_thirtyDayChart_thinsAxisLabelsButKeepsFullDayCount() {
        seedWeight(today(), 180.0);
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        try (ActivityScenario<WeightProgressActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                activity.findViewById(R.id.chip30d).performClick();
                LineChart chart = activity.findViewById(R.id.chartWeight);
                IndexAxisValueFormatter formatter =
                        (IndexAxisValueFormatter) chart.getXAxis().getValueFormatter();
                String[] labels = formatter.getValues();
                assertEquals("Every day still reserves an axis label slot (FR-007)", 30, labels.length);
                int nonEmpty = 0;
                for (String label : labels) {
                    if (label != null && !label.isEmpty()) {
                        nonEmpty++;
                    }
                }
                assertTrue("Labels must be thinned for the 30-day view, not all 30 printed (FR-007)",
                        nonEmpty < 30);
                assertTrue("Today (the last axis position) must always keep a label so users can see "
                                + "the axis truly reaches the current day, not just the last recorded date",
                        !labels[29].isEmpty());
            });
        }
    }

    @Test
    public void weightProgress_ninetyDayChart_thinsAxisLabelsButKeepsFullDayCount() {
        seedWeight(today(), 180.0);
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        try (ActivityScenario<WeightProgressActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                activity.findViewById(R.id.chip90d).performClick();
                LineChart chart = activity.findViewById(R.id.chartWeight);
                IndexAxisValueFormatter formatter =
                        (IndexAxisValueFormatter) chart.getXAxis().getValueFormatter();
                String[] labels = formatter.getValues();
                assertEquals("Every day still reserves an axis label slot (FR-007)", 90, labels.length);
                int nonEmpty = 0;
                for (String label : labels) {
                    if (label != null && !label.isEmpty()) {
                        nonEmpty++;
                    }
                }
                assertTrue("Labels must be thinned for the 90-day view, not all 90 printed (FR-007)",
                        nonEmpty < 90);
                assertTrue("Today (the last axis position) must always keep a label so users can see "
                                + "the axis truly reaches the current day, not just the last recorded date",
                        !labels[89].isEmpty());
            });
        }
    }

    @Test
    public void weightProgress_thirtyDayChart_forcesLabelForRecordedDayOffInterval() {
        seedWeight(today(), 180.0);
        seedWeight(daysAgo(2), 181.0); // distanceFromToday=2, not a multiple of the 5-day interval
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        try (ActivityScenario<WeightProgressActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                activity.findViewById(R.id.chip30d).performClick();
                LineChart chart = activity.findViewById(R.id.chartWeight);
                IndexAxisValueFormatter formatter =
                        (IndexAxisValueFormatter) chart.getXAxis().getValueFormatter();
                String[] labels = formatter.getValues();
                assertEquals("Recorded day off the thinning interval must still show its date label (FR-001)",
                        expectedLabel(daysAgo(2)), labels[27]);
                assertTrue("Unrelated non-recorded day off the interval (3 days ago) must stay unlabeled (FR-002)",
                        labels[26].isEmpty());
            });
        }
    }

    @Test
    public void weightProgress_ninetyDayChart_forcesLabelForRecordedDayOffInterval() {
        seedWeight(today(), 180.0);
        seedWeight(daysAgo(4), 181.0); // distanceFromToday=4, not a multiple of the 9-day interval
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), WeightProgressActivity.class);
        try (ActivityScenario<WeightProgressActivity> scenario =
                     ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                activity.findViewById(R.id.chip90d).performClick();
                LineChart chart = activity.findViewById(R.id.chartWeight);
                IndexAxisValueFormatter formatter =
                        (IndexAxisValueFormatter) chart.getXAxis().getValueFormatter();
                String[] labels = formatter.getValues();
                assertEquals("Recorded day off the thinning interval must still show its date label (FR-001)",
                        expectedLabel(daysAgo(4)), labels[85]);
                assertTrue("Unrelated non-recorded day off the interval (5 days ago) must stay unlabeled (FR-002)",
                        labels[84].isEmpty());
            });
        }
    }

    private String expectedLabel(String isoDate) {
        return isoDate.substring(5);
    }

    private void seedWeight(String date, double weightLbs) {
        DailySnapshotDao dao = new DailySnapshotDao(
                DatabaseProvider.getDatabase(RuntimeEnvironment.getApplication()));
        dao.saveWeight(date, weightLbs);
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private String daysAgo(int days) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.DAY_OF_YEAR, -days);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
    }
}
