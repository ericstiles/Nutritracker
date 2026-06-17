package com.nutritrack.app.service;

import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.SheetEntry;

import java.util.List;

public class MealTotalsService {

    public static DailyTotals compute(List<SheetEntry> entries, List<Food> foods) {
        if (entries == null || entries.isEmpty()) {
            return DailyTotals.zero();
        }

        double calories = 0;
        double fatCalories = 0;
        double protein = 0;
        double fiber = 0;
        double carbs = 0;
        double fat = 0;

        for (SheetEntry entry : entries) {
            calories += entry.getCaloriesTotal();
            fatCalories += entry.getFatCaloriesTotal();
            protein += entry.getProteinTotal();
            fiber += entry.getFiberTotal();
            carbs += entry.getCarbohydratesTotal();
            fat += entry.getTotalFatTotal();
        }

        return new DailyTotals(calories, fatCalories, protein, fiber, carbs, fat);
    }
}
