package com.nutritrack.app.model;

public class SheetEntry {

    private final String foodName;
    private final double servingCount;
    private final MealCategory mealCategory;
    private final int rowIndex;
    private final double caloriesTotal;
    private final double fatCaloriesTotal;
    private final double proteinTotal;
    private final double totalFatTotal;
    private final double satFatTotal;
    private final double carbohydratesTotal;
    private final double netCarbsTotal;
    private final double fiberTotal;
    private final double sugarTotal;
    private final double cholesterolTotal;
    private final double sodiumTotal;
    private final double potassiumTotal;

    public SheetEntry(String foodName, double servingCount, MealCategory mealCategory, int rowIndex) {
        this(foodName, servingCount, mealCategory, rowIndex,
                0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
    }

    public SheetEntry(String foodName, double servingCount, MealCategory mealCategory, int rowIndex,
                       double caloriesTotal, double fatCaloriesTotal, double proteinTotal,
                       double totalFatTotal, double satFatTotal, double carbohydratesTotal,
                       double netCarbsTotal, double fiberTotal, double sugarTotal,
                       double cholesterolTotal, double sodiumTotal, double potassiumTotal) {
        this.foodName = foodName;
        this.servingCount = servingCount;
        this.mealCategory = mealCategory;
        this.rowIndex = rowIndex;
        this.caloriesTotal = caloriesTotal;
        this.fatCaloriesTotal = fatCaloriesTotal;
        this.proteinTotal = proteinTotal;
        this.totalFatTotal = totalFatTotal;
        this.satFatTotal = satFatTotal;
        this.carbohydratesTotal = carbohydratesTotal;
        this.netCarbsTotal = netCarbsTotal;
        this.fiberTotal = fiberTotal;
        this.sugarTotal = sugarTotal;
        this.cholesterolTotal = cholesterolTotal;
        this.sodiumTotal = sodiumTotal;
        this.potassiumTotal = potassiumTotal;
    }

    public String getFoodName() {
        return foodName;
    }

    public double getServingCount() {
        return servingCount;
    }

    public MealCategory getMealCategory() {
        return mealCategory;
    }

    public int getRowIndex() {
        return rowIndex;
    }

    public double getCaloriesTotal() {
        return caloriesTotal;
    }

    public double getFatCaloriesTotal() {
        return fatCaloriesTotal;
    }

    public double getProteinTotal() {
        return proteinTotal;
    }

    public double getTotalFatTotal() {
        return totalFatTotal;
    }

    public double getSatFatTotal() {
        return satFatTotal;
    }

    public double getCarbohydratesTotal() {
        return carbohydratesTotal;
    }

    public double getNetCarbsTotal() {
        return netCarbsTotal;
    }

    public double getFiberTotal() {
        return fiberTotal;
    }

    public double getSugarTotal() {
        return sugarTotal;
    }

    public double getCholesterolTotal() {
        return cholesterolTotal;
    }

    public double getSodiumTotal() {
        return sodiumTotal;
    }

    public double getPotassiumTotal() {
        return potassiumTotal;
    }

    @Override
    public String toString() {
        return "SheetEntry{" +
                "foodName='" + foodName + '\'' +
                ", servingCount=" + servingCount +
                ", mealCategory=" + mealCategory +
                ", rowIndex=" + rowIndex +
                ", caloriesTotal=" + caloriesTotal +
                '}';
    }
}
