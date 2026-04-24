package com.nutritrack.app.service;

import com.nutritrack.app.model.MealCategory;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MealSuggestions {

    private static final Map<MealCategory, List<String>> SUGGESTIONS;

    static {
        Map<MealCategory, List<String>> map = new HashMap<>();
        map.put(MealCategory.BREAKFAST, Arrays.asList("Coffee", "Atkins high protein shake chai latte", "Kitu Super Creamer - Sweet Cream"));
        map.put(MealCategory.SNACK_1,   Arrays.asList("Almonds", "String Cheese"));
        map.put(MealCategory.LUNCH,     Arrays.asList("Floura - Blueberry Matcha Bar"));
        map.put(MealCategory.SNACK_2,   Arrays.asList("Almonds", "String Cheese"));
        map.put(MealCategory.DINNER,    Arrays.asList("Broccoli"));
        map.put(MealCategory.SNACK_3,   Arrays.asList("Greek Yogurt"));
        SUGGESTIONS = Collections.unmodifiableMap(map);
    }

    public static List<String> getSuggestionsForCategory(MealCategory category) {
        if (category == null) {
            return Collections.emptyList();
        }
        List<String> result = SUGGESTIONS.get(category);
        return result != null ? result : Collections.emptyList();
    }
}
