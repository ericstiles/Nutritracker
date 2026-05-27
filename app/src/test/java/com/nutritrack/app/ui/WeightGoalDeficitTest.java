package com.nutritrack.app.ui;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class WeightGoalDeficitTest {

    @Test
    public void maintain_returnsZeroDeficit() {
        assertEquals(0, SettingsActivity.deficitForGoalValue("MAINTAIN"));
    }

    @Test
    public void loseHalf_returns250Deficit() {
        assertEquals(250, SettingsActivity.deficitForGoalValue("LOSE_HALF"));
    }

    @Test
    public void loseOne_returns500Deficit() {
        assertEquals(500, SettingsActivity.deficitForGoalValue("LOSE_ONE"));
    }

    @Test
    public void loseOneHalf_returns750Deficit() {
        assertEquals(750, SettingsActivity.deficitForGoalValue("LOSE_ONE_HALF"));
    }

    @Test
    public void loseTwo_returns1000Deficit() {
        assertEquals(1000, SettingsActivity.deficitForGoalValue("LOSE_TWO"));
    }

    @Test
    public void emptySentinel_returnsZeroDeficit() {
        assertEquals(0, SettingsActivity.deficitForGoalValue(""));
    }

    @Test
    public void unrecognizedValue_returnsZeroDeficit() {
        assertEquals(0, SettingsActivity.deficitForGoalValue("UNKNOWN_GOAL"));
    }
}
