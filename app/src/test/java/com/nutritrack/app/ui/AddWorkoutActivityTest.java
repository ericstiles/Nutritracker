package com.nutritrack.app.ui;

import android.content.Intent;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;

import com.nutritrack.app.model.WorkoutEntry;
import com.nutritrack.app.model.WorkoutInputKind;
import com.nutritrack.app.model.WorkoutType;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
/**
 * Unit tests for AddWorkoutActivity's validation and date propagation logic.
 *
 * These tests verify the model-level contracts that AddWorkoutActivity depends on:
 * - WorkoutEntry uses the provided date (not today's date)
 * - Empty/blank values are rejected
 * - All workout types produce valid entries
 *
 * Full UI/Espresso tests are documented in quickstart.md scenarios 1-10.
 */
public class AddWorkoutActivityTest {

    // ── Activity lifecycle ───────────────────────────────────────────────────

    @Test
    public void onCreate_launchesWithoutCrash() {
        Intent intent = new Intent(
                androidx.test.core.app.ApplicationProvider.getApplicationContext(),
                AddWorkoutActivity.class);
        intent.putExtra(AddWorkoutActivity.EXTRA_DATE, "2026-06-16");
        try (ActivityScenario<AddWorkoutActivity> scenario =
                     ActivityScenario.launch(intent)) {
            assertNotEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    // ── Date propagation ─────────────────────────────────────────────────────

    @Test
    public void workoutEntry_usesProvidedDate_notToday() {
        String pastDate = "4/19";
        WorkoutEntry entry = new WorkoutEntry(pastDate, WorkoutType.WALKING, "2.5");
        assertEquals("WorkoutEntry must use the date passed in, not today's date",
                pastDate, entry.getDate());
    }

    @Test
    public void workoutEntry_preservesExactDateString() {
        String date = "12/31";
        WorkoutEntry entry = new WorkoutEntry(date, WorkoutType.ELLIPTICAL, "45");
        assertEquals("12/31", entry.getDate());
    }

    // ── Empty value validation ───────────────────────────────────────────────

    @Test(expected = IllegalArgumentException.class)
    public void emptyValue_throwsIllegalArgument() {
        new WorkoutEntry("4/21", WorkoutType.WALKING, "");
    }

    @Test(expected = IllegalArgumentException.class)
    public void whitespaceOnlyValue_throwsIllegalArgument() {
        new WorkoutEntry("4/21", WorkoutType.PILATES, "   ");
    }

    // ── All workout types produce valid entries ──────────────────────────────

    @Test
    public void walking_acceptsDecimalMiles() {
        WorkoutEntry entry = new WorkoutEntry("4/21", WorkoutType.WALKING, "3.25");
        assertEquals("Walking", entry.getWorkoutType().getDisplayLabel());
        assertEquals("3.25", entry.getValue());
    }

    @Test
    public void elliptical_acceptsMinutes() {
        WorkoutEntry entry = new WorkoutEntry("4/21", WorkoutType.ELLIPTICAL, "30");
        assertEquals("Elliptical", entry.getWorkoutType().getDisplayLabel());
        assertEquals("30", entry.getValue());
    }

    @Test
    public void workout_acceptsFreeText() {
        WorkoutEntry entry = new WorkoutEntry("4/21", WorkoutType.WORKOUT, "Yoga and stretching");
        assertEquals("Workout", entry.getWorkoutType().getDisplayLabel());
        assertEquals("Yoga and stretching", entry.getValue());
    }

    @Test
    public void pilates_acceptsDecimalMinutes() {
        WorkoutEntry entry = new WorkoutEntry("4/21", WorkoutType.PILATES, "30.5");
        assertEquals("Pilates", entry.getWorkoutType().getDisplayLabel());
        assertEquals("30.5", entry.getValue());
    }

    // ── Quick Rep Pushup ─────────────────────────────────────────────────────

    @Test
    public void quickRepPushup_acceptsRepCount() {
        WorkoutEntry entry = new WorkoutEntry("5/14", WorkoutType.QUICK_REP_PUSHUP, "15");
        assertEquals("Quick Rep Pushup", entry.getWorkoutType().getDisplayLabel());
        assertEquals("15", entry.getValue());
    }

    // ── Quick Rep Light Squat ────────────────────────────────────────────────

    @Test
    public void quickRepLightSquat_acceptsRepCount() {
        WorkoutEntry entry = new WorkoutEntry("5/14", WorkoutType.QUICK_REP_LIGHT_SQUAT, "20");
        assertEquals("Quick Rep Light Squat", entry.getWorkoutType().getDisplayLabel());
        assertEquals("20", entry.getValue());
    }

    // ── Burpees COUNT validator ──────────────────────────────────────────────

    @Test
    public void burpees_validator_rejectsZeroCount() {
        assertTrue(AddWorkoutActivity.isZeroCountRejected(WorkoutInputKind.COUNT, "0"));
    }

    @Test
    public void burpees_validator_acceptsPositiveCount() {
        assertFalse(AddWorkoutActivity.isZeroCountRejected(WorkoutInputKind.COUNT, "50"));
    }

    @Test
    public void burpees_validator_acceptsLargeCount() {
        assertFalse(AddWorkoutActivity.isZeroCountRejected(WorkoutInputKind.COUNT, "99999"));
    }

    @Test
    public void burpees_validator_nonCountKind_notRejected() {
        assertFalse(AddWorkoutActivity.isZeroCountRejected(WorkoutInputKind.MILES, "0"));
    }
}
