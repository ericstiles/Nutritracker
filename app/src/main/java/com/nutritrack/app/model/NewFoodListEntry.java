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
        if (calories < 0) {
            return "Calories is required.";
        }
        if (protein < 0) {
            return "Protein is required.";
        }
        if (totalFat < 0) {
            return "Total Fat is required.";
        }
        if (satFat < 0) {
            return "Sat Fat is required.";
        }
        if (netCarbs < 0) {
            return "Net Carbs is required.";
        }
        if (carbohydrates < 0) {
            return "Carbohydrates is required.";
        }
        if (fiber < 0) {
            return "Fiber is required.";
        }
        if (sugar < 0) {
            return "Sugar is required.";
        }
        if (cholesterol < 0) {
            return "Cholesterol is required.";
        }
        if (sodium < 0) {
            return "Sodium is required.";
        }
        if (potassium < 0) {
            return "Potassium is required.";
        }
        return null;
    }

    public List<Object> toRowValues() {
        return Arrays.<Object>asList(
                name,             // A: Food Name
                category,         // B: Category
                servingSize,      // C: Serving
                servingSize,      // D: Default (mirrors Serving)
                measurement,      // E: Measurement
                calories,         // F: Calories
                getFatCalories(), // G: Fat Calories (auto-calculated)
                protein,          // H: Protein
                totalFat,         // I: Total Fat
                satFat,           // J: Sat Fat
                netCarbs,         // K: Net Carbs
                carbohydrates,    // L: Carbohydrates
                fiber,            // M: Fiber
                sugar,            // N: Sugar
                cholesterol,      // O: Cholesterol
                sodium,           // P: Sodium
                potassium         // Q: Potassium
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
