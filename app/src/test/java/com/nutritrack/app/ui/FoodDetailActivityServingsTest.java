package com.nutritrack.app.ui;

import org.junit.Test;

import static org.junit.Assert.*;

public class FoodDetailActivityServingsTest {

    // SC-A: stepper sets EditText to "1.5" → parseServings reads it correctly (regression)
    @Test
    public void stepperServingsAreSaved() {
        double result = FoodDetailActivity.parseServings("1.5");
        assertEquals(1.5, result, 0.001);
    }

    // SC-B: user types "2.5" directly → parseServings returns 2.5
    @Test
    public void typedServingsAreSaved() {
        double result = FoodDetailActivity.parseServings("2.5");
        assertEquals(2.5, result, 0.001);
    }

    // SC-C: typed value below minimum → IllegalArgumentException
    @Test(expected = IllegalArgumentException.class)
    public void typedValueBelowMinimumShowsError() {
        FoodDetailActivity.parseServings("0.1");
    }

    // SC-D: empty field → IllegalArgumentException
    @Test(expected = IllegalArgumentException.class)
    public void emptyServingsFieldShowsError() {
        FoodDetailActivity.parseServings("");
    }
}
