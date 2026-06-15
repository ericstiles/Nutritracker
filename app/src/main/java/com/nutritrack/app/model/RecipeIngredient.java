package com.nutritrack.app.model;

public class RecipeIngredient {
    private final Food food;
    private final String ingredientName;
    private final double servingCount;
    private final boolean deleted;

    public RecipeIngredient(Food food, double servingCount) {
        this(food, food.getName(), servingCount, false);
    }

    public RecipeIngredient(Food food, String ingredientName, double servingCount, boolean deleted) {
        this.food = food;
        this.ingredientName = ingredientName;
        this.servingCount = servingCount;
        this.deleted = deleted;
    }

    public Food getFood() { return food; }
    public String getIngredientName() { return ingredientName; }
    public double getServingCount() { return servingCount; }
    public boolean isDeleted() { return deleted; }
}
