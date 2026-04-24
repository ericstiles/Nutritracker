package com.nutritrack.app.ui;

import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.service.MealSuggestions;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MainActivitySuggestionsTest {

    // --- MealCategory parsing ---

    @Test
    public void parseMealCategory_validDisplayLabel_returnsCategory() {
        MealCategory result = MealCategory.fromDisplayLabel("Breakfast");
        assertEquals(MealCategory.BREAKFAST, result);
    }

    @Test
    public void parseMealCategory_unknownLabel_returnsNull() {
        MealCategory result = MealCategory.fromDisplayLabel("Unknown");
        assertEquals(null, result);
    }

    @Test
    public void parseMealCategory_null_returnsNull() {
        MealCategory result = MealCategory.fromDisplayLabel(null);
        assertEquals(null, result);
    }

    // --- Suggestion filtering against food list ---

    @Test
    public void filterSuggestions_allNamesPresent_returnsAll() {
        List<Food> foodList = Arrays.asList(
                new Food("Coffee Creamer", 1, "tbsp", 35, 30, 0, 0, 1),
                new Food("Bacon", 1, "slice", 43, 30, 3, 0, 0),
                new Food("Eggs", 1, "egg", 70, 45, 6, 0, 0)
        );
        List<String> suggestions = Arrays.asList("Coffee Creamer", "Bacon", "Eggs");
        List<String> filtered = filterSuggestionsAgainstFoodList(suggestions, foodList);
        assertEquals(3, filtered.size());
    }

    @Test
    public void filterSuggestions_someMissing_excludesMissing() {
        List<Food> foodList = Arrays.asList(
                new Food("Coffee Creamer", 1, "tbsp", 35, 30, 0, 0, 1)
        );
        List<String> suggestions = Arrays.asList("Coffee Creamer", "Bacon", "Eggs");
        List<String> filtered = filterSuggestionsAgainstFoodList(suggestions, foodList);
        assertEquals(1, filtered.size());
        assertEquals("Coffee Creamer", filtered.get(0));
    }

    @Test
    public void filterSuggestions_nonePresent_returnsEmpty() {
        List<Food> foodList = Collections.emptyList();
        List<String> suggestions = Arrays.asList("Coffee Creamer", "Bacon");
        List<String> filtered = filterSuggestionsAgainstFoodList(suggestions, foodList);
        assertTrue(filtered.isEmpty());
    }

    @Test
    public void filterSuggestions_caseInsensitiveMatch() {
        List<Food> foodList = Arrays.asList(
                new Food("coffee creamer", 1, "tbsp", 35, 30, 0, 0, 1)
        );
        List<String> suggestions = Arrays.asList("Coffee Creamer");
        List<String> filtered = filterSuggestionsAgainstFoodList(suggestions, foodList);
        assertEquals(1, filtered.size());
    }

    @Test
    public void filterSuggestions_nullCategory_returnsEmpty() {
        List<String> suggestions = MealSuggestions.getSuggestionsForCategory(null);
        assertTrue(suggestions.isEmpty());
    }

    // --- Suggestion visibility rules ---

    @Test
    public void shouldShowSuggestions_emptyQueryAndHasSuggestions_returnsTrue() {
        assertTrue(shouldShowSuggestions("", Arrays.asList("Coffee Creamer")));
    }

    @Test
    public void shouldShowSuggestions_nonEmptyQuery_returnsFalse() {
        assertFalse(shouldShowSuggestions("cof", Arrays.asList("Coffee Creamer")));
    }

    @Test
    public void shouldShowSuggestions_emptyQueryButNoSuggestions_returnsFalse() {
        assertFalse(shouldShowSuggestions("", Collections.emptyList()));
    }

    // --- Helper methods (mirror what MainActivity will do) ---

    private List<String> filterSuggestionsAgainstFoodList(List<String> suggestions, List<Food> foodList) {
        java.util.List<String> result = new java.util.ArrayList<>();
        for (String name : suggestions) {
            for (Food food : foodList) {
                if (food.getName().equalsIgnoreCase(name)) {
                    result.add(name);
                    break;
                }
            }
        }
        return result;
    }

    private boolean shouldShowSuggestions(String query, List<String> filteredSuggestions) {
        return query.isEmpty() && !filteredSuggestions.isEmpty();
    }
}
