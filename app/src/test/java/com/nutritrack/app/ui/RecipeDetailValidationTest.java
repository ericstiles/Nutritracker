package com.nutritrack.app.ui;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class RecipeDetailValidationTest {

    @Test
    public void validDecimalServings_returnsValue() {
        assertEquals(1.5, RecipeDetailActivity.parseServings("1.5"), 0.001);
    }

    @Test
    public void validIntegerServings_returnsValue() {
        assertEquals(2.0, RecipeDetailActivity.parseServings("2.0"), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyServings_throwsException() {
        RecipeDetailActivity.parseServings("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullServings_throwsException() {
        RecipeDetailActivity.parseServings(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nonNumericServings_throwsException() {
        RecipeDetailActivity.parseServings("abc");
    }

    @Test(expected = IllegalArgumentException.class)
    public void belowMinimumServings_throwsException() {
        RecipeDetailActivity.parseServings("0.1");
    }

    @Test
    public void minimumServings_returnsValue() {
        assertEquals(0.25, RecipeDetailActivity.parseServings("0.25"), 0.001);
    }
}
