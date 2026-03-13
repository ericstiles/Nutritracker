package com.nutritrack.app.model;

public class NutritionPreview {
    private final double calories;
    private final double fatCalories;
    private final double protein;
    private final double fiber;
    private final double carbs;

    public NutritionPreview(double calories, double fatCalories, double protein,
                            double fiber, double carbs) {
        this.calories = calories;
        this.fatCalories = fatCalories;
        this.protein = protein;
        this.fiber = fiber;
        this.carbs = carbs;
    }

    public double getCalories() { return calories; }
    public double getFatCalories() { return fatCalories; }
    public double getProtein() { return protein; }
    public double getFiber() { return fiber; }
    public double getCarbs() { return carbs; }
}
