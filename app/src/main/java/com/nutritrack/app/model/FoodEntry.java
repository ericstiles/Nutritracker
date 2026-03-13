package com.nutritrack.app.model;

public class FoodEntry {
    private final String foodName;
    private final double actualServings;
    private final MealCategory mealCategory;

    public FoodEntry(String foodName, double actualServings, MealCategory mealCategory) {
        this.foodName = foodName;
        this.actualServings = actualServings;
        this.mealCategory = mealCategory;
    }

    public String getFoodName() { return foodName; }
    public double getActualServings() { return actualServings; }
    public MealCategory getMealCategory() { return mealCategory; }
}
