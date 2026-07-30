package com.nutritrack.app.ui;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.nutritrack.app.R;
import com.nutritrack.app.db.DailySnapshotDao;
import com.nutritrack.app.db.DatabaseProvider;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

/**
 * Instrumented UI tests for 077-weight-graph-missing-dates.
 *
 * Verifies the chart renders (not the hidden "empty state") even when the
 * selected period has zero recorded weights, per FR-004 — a change Robolectric
 * unit tests exercise at the data/view-visibility level, but real on-device
 * chart rendering is confirmed here.
 *
 * Requires a connected device/emulator.
 */
@RunWith(AndroidJUnit4.class)
public class WeightProgressActivityEspressoTest {

    @Test
    public void weightProgressActivity_chartVisibleWithZeroRecordedWeights() {
        // Ensure no weight is recorded for "today" so the selected period is empty.
        String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                .format(new java.util.Date());
        DailySnapshotDao dao = new DailySnapshotDao(
                DatabaseProvider.getDatabase(InstrumentationRegistry.getInstrumentation().getTargetContext()));
        dao.saveWeight(today, null);

        try (ActivityScenario<WeightProgressActivity> ignored =
                     ActivityScenario.launch(WeightProgressActivity.class)) {
            onView(withId(R.id.chartWeight)).check(matches(isDisplayed()));
        }
    }
}
