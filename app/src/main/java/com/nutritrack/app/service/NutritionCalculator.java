package com.nutritrack.app.service;

import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.NutritionPreview;

public class NutritionCalculator {

    public static NutritionPreview calculate(Food food, double servings) {
        return new NutritionPreview(
                food.getCalories() * servings,
                food.getFatCalories() * servings,
                food.getProtein() * servings,
                food.getFiber() * servings,
                food.getCarbs() * servings
        );
    }

    public static long calculatePercentageOfCalories(int grams, int totalCalories) {
        if (totalCalories == 0) {
            return 0;
        }
        return Math.round((grams * 4.0 / totalCalories) * 100);
    }

    public static long calculatePercentageOfGoal(int actual, int goal) {
        if (goal <= 0) {
            return 0;
        }
        return Math.round((actual * 100.0) / goal);
    }
}
