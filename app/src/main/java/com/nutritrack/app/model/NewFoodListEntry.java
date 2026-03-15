package com.nutritrack.app.model;

import java.util.Arrays;
import java.util.List;

public class NewFoodListEntry {

    private final String name;
    private final String category;
    private final double servingSize;
    private final String measurement;
    private final double calories;
    private final double protein;
    private final double totalFat;
    private final double satFat;
    private final double netCarbs;
    private final double carbohydrates;
    private final double fiber;
    private final double sugar;
    private final double cholesterol;
    private final double sodium;
    private final double potassium;

    public NewFoodListEntry(String name, String category, double servingSize, String measurement,
                            double calories, double protein, double totalFat, double satFat,
                            double netCarbs, double carbohydrates, double fiber, double sugar,
                            double cholesterol, double sodium, double potassium) {
        this.name = name;
        this.category = category;
        this.servingSize = servingSize;
        this.measurement = measurement;
        this.calories = calories;
        this.protein = protein;
        this.totalFat = totalFat;
        this.satFat = satFat;
        this.netCarbs = netCarbs;
        this.carbohydrates = carbohydrates;
        this.fiber = fiber;
        this.sugar = sugar;
        this.cholesterol = cholesterol;
        this.sodium = sodium;
        this.potassium = potassium;
    }

    public double getFatCalories() {
        return totalFat * 9;
    }

    public String validate() {
        if (name == null || name.trim().isEmpty()) {
            return "Food name is required.";
        }
        if (category == null || category.trim().isEmpty()) {
            return "Category is required.";
        }
        if (measurement == null || measurement.trim().isEmpty()) {
            return "Measurement unit is required.";
        }
        if (servingSize <= 0) {
            return "Serving size must be a positive number.";
        }
        return null;
    }

    public List<Object> toRowValues() {
        return Arrays.<Object>asList(
                name,           // A: Food Name
                category,       // B: Category
                servingSize,    // C: Serving
                measurement,    // D: Measurement
                calories,       // E: Calories
                getFatCalories(), // F: Fat Calories (auto-calculated)
                protein,        // G: Protein
                totalFat,       // H: Total Fat
                satFat,         // I: Sat Fat
                netCarbs,       // J: Net Carbs
                carbohydrates,  // K: Carbohydrates
                fiber,          // L: Fiber
                sugar,          // M: Sugar
                cholesterol,    // N: Cholesterol
                sodium,         // O: Sodium
                potassium       // P: Potassium
        );
    }

    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getServingSize() { return servingSize; }
    public String getMeasurement() { return measurement; }
    public double getCalories() { return calories; }
    public double getProtein() { return protein; }
    public double getTotalFat() { return totalFat; }
    public double getSatFat() { return satFat; }
    public double getNetCarbs() { return netCarbs; }
    public double getCarbohydrates() { return carbohydrates; }
    public double getFiber() { return fiber; }
    public double getSugar() { return sugar; }
    public double getCholesterol() { return cholesterol; }
    public double getSodium() { return sodium; }
    public double getPotassium() { return potassium; }
}
