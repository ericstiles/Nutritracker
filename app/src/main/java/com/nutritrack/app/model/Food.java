package com.nutritrack.app.model;

public class Food {
    private final String name;
    private final double servingSize;
    private final String servingUnit;
    private final double calories;
    private final double fatCalories;
    private final double protein;
    private final double fiber;
    private final double carbs;
    private final double defaultServings;
    private final boolean isRecipe;

    public Food(String name, double servingSize, String servingUnit,
                double calories, double fatCalories, double protein,
                double fiber, double carbs) {
        this(name, servingSize, servingUnit, calories, fatCalories, protein, fiber, carbs, 0, false);
    }

    public Food(String name, double servingSize, String servingUnit,
                double calories, double fatCalories, double protein,
                double fiber, double carbs, double defaultServings) {
        this(name, servingSize, servingUnit, calories, fatCalories, protein, fiber, carbs, defaultServings, false);
    }

    public Food(String name, double servingSize, String servingUnit,
                double calories, double fatCalories, double protein,
                double fiber, double carbs, double defaultServings, boolean isRecipe) {
        this.name = name;
        this.servingSize = servingSize;
        this.servingUnit = servingUnit;
        this.calories = calories;
        this.fatCalories = fatCalories;
        this.protein = protein;
        this.fiber = fiber;
        this.carbs = carbs;
        this.defaultServings = defaultServings;
        this.isRecipe = isRecipe;
    }

    public String getName() { return name; }
    public double getServingSize() { return servingSize; }
    public String getServingUnit() { return servingUnit; }
    public double getCalories() { return calories; }
    public double getFatCalories() { return fatCalories; }
    public double getProtein() { return protein; }
    public double getFiber() { return fiber; }
    public double getCarbs() { return carbs; }
    public double getDefaultServings() { return defaultServings; }
    public boolean isRecipe() { return isRecipe; }

    @Override
    public String toString() {
        return name + " (" + servingSize + " " + servingUnit + ")";
    }
}
