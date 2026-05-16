package com.nutritrack.app.model;

import org.junit.Test;

import static org.junit.Assert.*;

public class WorkoutTypeTest {

    @Test
    public void values_containsExactlySevenTypes() {
        assertEquals(7, WorkoutType.values().length);
    }

    @Test
    public void quickRepPushup_hasDisplayLabelAndCountInputKind() {
        assertEquals("Quick Rep Pushup", WorkoutType.QUICK_REP_PUSHUP.getDisplayLabel());
        assertEquals(WorkoutInputKind.COUNT, WorkoutType.QUICK_REP_PUSHUP.getInputKind());
    }

    @Test
    public void quickRepLightSquat_hasDisplayLabelAndCountInputKind() {
        assertEquals("Quick Rep Light Squat", WorkoutType.QUICK_REP_LIGHT_SQUAT.getDisplayLabel());
        assertEquals(WorkoutInputKind.COUNT, WorkoutType.QUICK_REP_LIGHT_SQUAT.getInputKind());
    }

    @Test
    public void burpees_hasDisplayLabelBurpeesAndCountInputKind() {
        assertEquals("Burpees", WorkoutType.BURPEES.getDisplayLabel());
        assertEquals(WorkoutInputKind.COUNT, WorkoutType.BURPEES.getInputKind());
    }

    @Test
    public void walking_hasCorrectDisplayLabelAndInputKind() {
        assertEquals("Walking", WorkoutType.WALKING.getDisplayLabel());
        assertEquals(WorkoutInputKind.MILES, WorkoutType.WALKING.getInputKind());
    }

    @Test
    public void elliptical_hasCorrectDisplayLabelAndInputKind() {
        assertEquals("Elliptical", WorkoutType.ELLIPTICAL.getDisplayLabel());
        assertEquals(WorkoutInputKind.MINUTES, WorkoutType.ELLIPTICAL.getInputKind());
    }

    @Test
    public void workout_hasCorrectDisplayLabelAndInputKind() {
        assertEquals("Workout", WorkoutType.WORKOUT.getDisplayLabel());
        assertEquals(WorkoutInputKind.TEXT, WorkoutType.WORKOUT.getInputKind());
    }

    @Test
    public void pilates_hasCorrectDisplayLabelAndInputKind() {
        assertEquals("Pilates", WorkoutType.PILATES.getDisplayLabel());
        assertEquals(WorkoutInputKind.MINUTES, WorkoutType.PILATES.getInputKind());
    }

    @Test
    public void toString_returnsDisplayLabel() {
        assertEquals("Walking", WorkoutType.WALKING.toString());
        assertEquals("Elliptical", WorkoutType.ELLIPTICAL.toString());
        assertEquals("Workout", WorkoutType.WORKOUT.toString());
        assertEquals("Pilates", WorkoutType.PILATES.toString());
    }
}
