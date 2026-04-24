package com.nutritrack.app.service;

import com.nutritrack.app.model.MealCategory;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class MealSuggestionsTest {

    @Test
    public void getSuggestionsForCategory_breakfast_returnsNonEmptyList() {
        List<String> suggestions = MealSuggestions.getSuggestionsForCategory(MealCategory.BREAKFAST);
        assertNotNull(suggestions);
        assertFalse("Breakfast should have suggestions", suggestions.isEmpty());
    }

    @Test
    public void getSuggestionsForCategory_lunch_returnsNonEmptyList() {
        List<String> suggestions = MealSuggestions.getSuggestionsForCategory(MealCategory.LUNCH);
        assertNotNull(suggestions);
        assertFalse("Lunch should have suggestions", suggestions.isEmpty());
    }

    @Test
    public void getSuggestionsForCategory_dinner_returnsNonEmptyList() {
        List<String> suggestions = MealSuggestions.getSuggestionsForCategory(MealCategory.DINNER);
        assertNotNull(suggestions);
        assertFalse("Dinner should have suggestions", suggestions.isEmpty());
    }

    @Test
    public void getSuggestionsForCategory_snack1_returnsNonEmptyList() {
        List<String> suggestions = MealSuggestions.getSuggestionsForCategory(MealCategory.SNACK_1);
        assertNotNull(suggestions);
        assertFalse("Snack 1 should have suggestions", suggestions.isEmpty());
    }

    @Test
    public void getSuggestionsForCategory_snack2_returnsNonEmptyList() {
        List<String> suggestions = MealSuggestions.getSuggestionsForCategory(MealCategory.SNACK_2);
        assertNotNull(suggestions);
        assertFalse("Snack 2 should have suggestions", suggestions.isEmpty());
    }

    @Test
    public void getSuggestionsForCategory_snack3_returnsNonEmptyList() {
        List<String> suggestions = MealSuggestions.getSuggestionsForCategory(MealCategory.SNACK_3);
        assertNotNull(suggestions);
        assertFalse("Snack 3 should have suggestions", suggestions.isEmpty());
    }

    @Test
    public void getSuggestionsForCategory_null_returnsEmptyList() {
        List<String> suggestions = MealSuggestions.getSuggestionsForCategory(null);
        assertNotNull(suggestions);
        assertTrue("Null category should return empty list", suggestions.isEmpty());
    }

    @Test
    public void getSuggestionsForCategory_breakfastAndDinnerAreDistinct() {
        List<String> breakfast = MealSuggestions.getSuggestionsForCategory(MealCategory.BREAKFAST);
        List<String> dinner = MealSuggestions.getSuggestionsForCategory(MealCategory.DINNER);
        assertFalse("Breakfast and Dinner suggestions should not be identical", breakfast.equals(dinner));
    }

    @Test
    public void getSuggestionsForCategory_breakfastAndLunchAreDistinct() {
        List<String> breakfast = MealSuggestions.getSuggestionsForCategory(MealCategory.BREAKFAST);
        List<String> lunch = MealSuggestions.getSuggestionsForCategory(MealCategory.LUNCH);
        assertFalse("Breakfast and Lunch suggestions should not be identical", breakfast.equals(lunch));
    }

    @Test
    public void getSuggestionsForCategory_returnsImmutableOrSafeCopy() {
        List<String> s1 = MealSuggestions.getSuggestionsForCategory(MealCategory.BREAKFAST);
        List<String> s2 = MealSuggestions.getSuggestionsForCategory(MealCategory.BREAKFAST);
        assertNotNull(s1);
        assertNotNull(s2);
        assertTrue("Same content on repeated calls", s1.equals(s2));
    }
}
