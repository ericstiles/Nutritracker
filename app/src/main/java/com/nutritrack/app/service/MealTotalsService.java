package com.nutritrack.app.service;

import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.NutritionPreview;
import com.nutritrack.app.model.SheetEntry;

import java.util.List;

public class MealTotalsService {

    public static DailyTotals compute(List<SheetEntry> entries, List<Food> foods) {
        if (entries == null || entries.isEmpty() || foods == null || foods.isEmpty()) {
            return DailyTotals.zero();
        }

        double calories = 0;
        double fatCalories = 0;
        double protein = 0;
        double fiber = 0;

        for (SheetEntry entry : entries) {
            Food food = findFood(foods, entry.getFoodName());
            if (food == null) {
                continue;
            }
            NutritionPreview preview = NutritionCalculator.calculate(food, entry.getServingCount());
            calories += preview.getCalories();
            fatCalories += preview.getFatCalories();
            protein += preview.getProtein();
            fiber += preview.getFiber();
        }

        return new DailyTotals(calories, fatCalories, protein, fiber);
    }

    private static Food findFood(List<Food> foods, String name) {
        for (Food food : foods) {
            if (food.getName().equals(name)) {
                return food;
            }
        }
        return null;
    }
}
