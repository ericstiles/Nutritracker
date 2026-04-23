package com.nutritrack.app.model;

import org.junit.Test;

import static org.junit.Assert.*;

public class WorkoutEntryTest {

    @Test
    public void constructor_storesDateTypeAndValue() {
        WorkoutEntry entry = new WorkoutEntry("4/21", WorkoutType.WALKING, "2.5");
        assertEquals("4/21", entry.getDate());
        assertEquals(WorkoutType.WALKING, entry.getWorkoutType());
        assertEquals("2.5", entry.getValue());
    }

    @Test
    public void constructor_trimsValue() {
        WorkoutEntry entry = new WorkoutEntry("4/21", WorkoutType.ELLIPTICAL, "  45  ");
        assertEquals("45", entry.getValue());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_throwsForNullDate() {
        new WorkoutEntry(null, WorkoutType.WALKING, "2.5");
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_throwsForEmptyDate() {
        new WorkoutEntry("", WorkoutType.WALKING, "2.5");
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_throwsForBlankDate() {
        new WorkoutEntry("   ", WorkoutType.WALKING, "2.5");
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_throwsForNullWorkoutType() {
        new WorkoutEntry("4/21", null, "2.5");
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_throwsForNullValue() {
        new WorkoutEntry("4/21", WorkoutType.WALKING, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_throwsForEmptyValue() {
        new WorkoutEntry("4/21", WorkoutType.WALKING, "");
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_throwsForBlankValue() {
        new WorkoutEntry("4/21", WorkoutType.WALKING, "   ");
    }

    @Test
    public void constructor_acceptsFreeTextValueForWorkoutType() {
        WorkoutEntry entry = new WorkoutEntry("4/21", WorkoutType.WORKOUT, "Yoga and stretching");
        assertEquals("Yoga and stretching", entry.getValue());
    }
}
