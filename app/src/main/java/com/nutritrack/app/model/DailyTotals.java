package com.nutritrack.app.model;

public class DailyTotals {
    private final double calories;
    private final double fatCalories;
    private final double protein;
    private final double fiber;
    private final double carbs;
    private final double fat;

    public DailyTotals(double calories, double fatCalories, double protein, double fiber,
                       double carbs, double fat) {
        this.calories = calories;
        this.fatCalories = fatCalories;
        this.protein = protein;
        this.fiber = fiber;
        this.carbs = carbs;
        this.fat = fat;
    }

    public static DailyTotals zero() {
        return new DailyTotals(0, 0, 0, 0, 0, 0);
    }

    public double getCalories() { return calories; }
    public double getFatCalories() { return fatCalories; }
    public double getProtein() { return protein; }
    public double getFiber() { return fiber; }
    public double getCarbs() { return carbs; }
    public double getFat() { return fat; }
}
