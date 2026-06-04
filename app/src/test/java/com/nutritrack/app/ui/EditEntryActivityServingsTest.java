package com.nutritrack.app.ui;

import org.junit.Test;

import static org.junit.Assert.*;

public class EditEntryActivityServingsTest {

    // SC-E: stepper sets EditText to "1.25" → parseServings reads it correctly (regression)
    @Test
    public void stepperServingsAreSavedOnEdit() {
        double result = EditEntryActivity.parseServings("1.25");
        assertEquals(1.25, result, 0.001);
    }

    // SC-F: user types "3.0" directly → parseServings returns 3.0
    @Test
    public void typedServingsAreSavedOnEdit() {
        double result = EditEntryActivity.parseServings("3.0");
        assertEquals(3.0, result, 0.001);
    }

    // SC-G: typed value of 0.0 → IllegalArgumentException (below minimum)
    @Test(expected = IllegalArgumentException.class)
    public void typedValueBelowMinimumShowsErrorOnEdit() {
        EditEntryActivity.parseServings("0.0");
    }
}
