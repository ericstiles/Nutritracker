package com.nutritrack.app.model;

public enum MealCategory {
    BREAKFAST("Breakfast"),
    SNACK_1("Snack 1"),
    LUNCH("Lunch"),
    SNACK_2("Snack 2"),
    DINNER("Dinner"),
    SNACK_3("Snack 3");

    private final String displayLabel;

    MealCategory(String displayLabel) {
        this.displayLabel = displayLabel;
    }

    public String getDisplayLabel() {
        return displayLabel;
    }

    public static MealCategory fromDisplayLabel(String label) {
        for (MealCategory category : values()) {
            if (category.displayLabel.equals(label)) {
                return category;
            }
        }
        return null;
    }
}
