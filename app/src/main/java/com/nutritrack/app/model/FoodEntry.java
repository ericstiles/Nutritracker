package com.nutritrack.app.model;

public class FoodEntry {
    private final String foodName;
    private final double actualServings;
    private final MealCategory mealCategory;
    private final double caloriesPerServing;
    private final double fatCaloriesPerServing;
    private final double proteinPerServing;
    private final double totalFatPerServing;
    private final double satFatPerServing;
    private final double carbohydratesPerServing;
    private final double netCarbsPerServing;
    private final double fiberPerServing;
    private final double sugarPerServing;
    private final double cholesterolPerServing;
    private final double sodiumPerServing;
    private final double potassiumPerServing;

    public FoodEntry(String foodName, double actualServings, MealCategory mealCategory) {
        this(foodName, actualServings, mealCategory,
                0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
    }

    public FoodEntry(String foodName, double actualServings, MealCategory mealCategory,
                      double caloriesPerServing, double fatCaloriesPerServing, double proteinPerServing,
                      double totalFatPerServing, double satFatPerServing, double carbohydratesPerServing,
                      double netCarbsPerServing, double fiberPerServing, double sugarPerServing,
                      double cholesterolPerServing, double sodiumPerServing, double potassiumPerServing) {
        this.foodName = foodName;
        this.actualServings = actualServings;
        this.mealCategory = mealCategory;
        this.caloriesPerServing = caloriesPerServing;
        this.fatCaloriesPerServing = fatCaloriesPerServing;
        this.proteinPerServing = proteinPerServing;
        this.totalFatPerServing = totalFatPerServing;
        this.satFatPerServing = satFatPerServing;
        this.carbohydratesPerServing = carbohydratesPerServing;
        this.netCarbsPerServing = netCarbsPerServing;
        this.fiberPerServing = fiberPerServing;
        this.sugarPerServing = sugarPerServing;
        this.cholesterolPerServing = cholesterolPerServing;
        this.sodiumPerServing = sodiumPerServing;
        this.potassiumPerServing = potassiumPerServing;
    }

    public String getFoodName() { return foodName; }
    public double getActualServings() { return actualServings; }
    public MealCategory getMealCategory() { return mealCategory; }
    public double getCaloriesPerServing() { return caloriesPerServing; }
    public double getFatCaloriesPerServing() { return fatCaloriesPerServing; }
    public double getProteinPerServing() { return proteinPerServing; }
    public double getTotalFatPerServing() { return totalFatPerServing; }
    public double getSatFatPerServing() { return satFatPerServing; }
    public double getCarbohydratesPerServing() { return carbohydratesPerServing; }
    public double getNetCarbsPerServing() { return netCarbsPerServing; }
    public double getFiberPerServing() { return fiberPerServing; }
    public double getSugarPerServing() { return sugarPerServing; }
    public double getCholesterolPerServing() { return cholesterolPerServing; }
    public double getSodiumPerServing() { return sodiumPerServing; }
    public double getPotassiumPerServing() { return potassiumPerServing; }
}
