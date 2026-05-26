package com.nutritrack.app.service;

import org.junit.Test;
import static org.junit.Assert.*;

public class TdeeCalculatorTest {

    // --- calculateTdee: valid inputs ---

    @Test
    public void validMale_returnsCorrectTdee() {
        int tdee = TdeeCalculator.calculateTdee("MALE", 35, 185, 5, 11, "MODERATELY_ACTIVE");
        // BMR = (10 * 83.914) + (6.25 * 180.34) - (5 * 35) + 5 = 1796.27
        // TDEE = 1796.27 * 1.55 = 2784
        assertTrue("Expected ~2784, got " + tdee, Math.abs(tdee - 2784) <= 1);
    }

    @Test
    public void validFemale_returnsCorrectTdee() {
        int tdee = TdeeCalculator.calculateTdee("FEMALE", 28, 140, 5, 5, "LIGHTLY_ACTIVE");
        // weight_kg = 140 * 0.453592 = 63.503
        // height_cm = 65 * 2.54 = 165.1
        // BMR = (10 * 63.503) + (6.25 * 165.1) - (5 * 28) - 161 = 635.03 + 1031.875 - 140 - 161 = 1365.9
        // TDEE = 1365.9 * 1.375 = 1878
        assertTrue("Expected ~1878, got " + tdee, Math.abs(tdee - 1878) <= 1);
    }

    // --- calculateTdee: sentinel values return 0 ---

    @Test
    public void missingAge_returnsZero() {
        int tdee = TdeeCalculator.calculateTdee("MALE", 0, 185, 5, 11, "MODERATELY_ACTIVE");
        assertEquals(0, tdee);
    }

    @Test
    public void missingWeight_returnsZero() {
        int tdee = TdeeCalculator.calculateTdee("MALE", 35, 0, 5, 11, "MODERATELY_ACTIVE");
        assertEquals(0, tdee);
    }

    @Test
    public void missingHeight_returnsZero() {
        int tdee = TdeeCalculator.calculateTdee("MALE", 35, 185, -1, 11, "MODERATELY_ACTIVE");
        assertEquals(0, tdee);
    }

    @Test
    public void missingSex_returnsZero() {
        int tdee = TdeeCalculator.calculateTdee(null, 35, 185, 5, 11, "MODERATELY_ACTIVE");
        assertEquals(0, tdee);
    }

    @Test
    public void missingActivityLevel_returnsZero() {
        int tdee = TdeeCalculator.calculateTdee("MALE", 35, 185, 5, 11, "");
        assertEquals(0, tdee);
    }

    // --- calculateTdee: out-of-range values return 0 ---

    @Test
    public void ageTooLow_returnsZero() {
        int tdee = TdeeCalculator.calculateTdee("MALE", 9, 185, 5, 11, "MODERATELY_ACTIVE");
        assertEquals(0, tdee);
    }

    @Test
    public void ageTooHigh_returnsZero() {
        int tdee = TdeeCalculator.calculateTdee("MALE", 121, 185, 5, 11, "MODERATELY_ACTIVE");
        assertEquals(0, tdee);
    }

    @Test
    public void weightTooLow_returnsZero() {
        int tdee = TdeeCalculator.calculateTdee("MALE", 35, 49, 5, 11, "MODERATELY_ACTIVE");
        assertEquals(0, tdee);
    }

    @Test
    public void weightTooHigh_returnsZero() {
        int tdee = TdeeCalculator.calculateTdee("MALE", 35, 701, 5, 11, "MODERATELY_ACTIVE");
        assertEquals(0, tdee);
    }

    @Test
    public void heightTooShort_returnsZero() {
        // 2ft 11in = 35 inches, below the 36-inch minimum
        int tdee = TdeeCalculator.calculateTdee("MALE", 35, 185, 2, 11, "MODERATELY_ACTIVE");
        assertEquals(0, tdee);
    }

    // --- isComplete ---

    @Test
    public void isComplete_allValid_returnsTrue() {
        boolean result = TdeeCalculator.isComplete("MALE", 35, 185, 5, 11, "MODERATELY_ACTIVE");
        assertTrue(result);
    }

    @Test
    public void isComplete_anyMissing_returnsFalse() {
        // age sentinel
        assertFalse(TdeeCalculator.isComplete("MALE", 0, 185, 5, 11, "MODERATELY_ACTIVE"));
    }
}
