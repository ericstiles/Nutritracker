package com.nutritrack.app.model;

public class RecipeIngredient {
    private final Food food;
    private final double servingCount;

    public RecipeIngredient(Food food, double servingCount) {
        this.food = food;
        this.servingCount = servingCount;
    }

    public Food getFood() { return food; }
    public double getServingCount() { return servingCount; }
}
