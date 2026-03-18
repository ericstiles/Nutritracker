package com.nutritrack.app.model;

public class SheetEntry {

    private final String foodName;
    private final double servingCount;
    private final MealCategory mealCategory;
    private final int rowIndex;

    public SheetEntry(String foodName, double servingCount, MealCategory mealCategory, int rowIndex) {
        this.foodName = foodName;
        this.servingCount = servingCount;
        this.mealCategory = mealCategory;
        this.rowIndex = rowIndex;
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

    @Override
    public String toString() {
        return "SheetEntry{" +
                "foodName='" + foodName + '\'' +
                ", servingCount=" + servingCount +
                ", mealCategory=" + mealCategory +
                ", rowIndex=" + rowIndex +
                '}';
    }
}
