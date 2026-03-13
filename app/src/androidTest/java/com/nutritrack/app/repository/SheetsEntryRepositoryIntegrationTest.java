package com.nutritrack.app.repository;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class SheetsEntryRepositoryIntegrationTest {

    // Integration tests require mock Sheets API or live connection
    // These validate the contract behaviors documented in google-sheets-contract.md

    @Test
    public void shouldCreateFoodEntryWithCorrectFields() {
        FoodEntry entry = new FoodEntry("Egg - Medium", 2.0, MealCategory.BREAKFAST);

        assertEquals("Egg - Medium", entry.getFoodName());
        assertEquals(2.0, entry.getActualServings(), 0.001);
        assertEquals(MealCategory.BREAKFAST, entry.getMealCategory());
    }

    @Test
    public void shouldGenerateCorrectTabNameFormat() {
        String tabName = SheetsEntryRepository.formatTabName(2026, 3, 12);

        assertEquals("3/12", tabName);
    }

    @Test
    public void shouldNotIncludeLeadingZerosInTabName() {
        String tabName = SheetsEntryRepository.formatTabName(2026, 1, 5);

        assertFalse(tabName.startsWith("0"));
        assertFalse(tabName.contains("/0"));
    }
}
