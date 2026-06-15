package com.nutritrack.app.db;

import com.nutritrack.app.db.migrations.V1InitialSchema;
import com.nutritrack.app.db.migrations.V2DailySnapshot;
import com.nutritrack.app.db.migrations.V3RecipeIngredients;
import com.nutritrack.app.db.migrations.V4MealQuickPicks;
import com.nutritrack.app.db.migrations.V5WorkoutTime;
import com.nutritrack.app.db.migrations.V6FoodEntryNutritionSnapshot;

import java.util.Arrays;
import java.util.List;

public class MigrationRegistry {

    public static List<Migration> getMigrations() {
        return Arrays.asList(
                new V1InitialSchema(),
                new V2DailySnapshot(),
                new V3RecipeIngredients(),
                new V4MealQuickPicks(),
                new V5WorkoutTime(),
                new V6FoodEntryNutritionSnapshot()
        );
    }
}
