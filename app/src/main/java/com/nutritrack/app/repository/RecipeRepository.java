package com.nutritrack.app.repository;

import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.db.RecipeDao;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.RecipeIngredient;

import java.util.List;

public class RecipeRepository {

    private final FoodListDao foodListDao;
    private final RecipeDao recipeDao;

    public RecipeRepository(FoodListDao foodListDao, RecipeDao recipeDao) {
        this.foodListDao = foodListDao;
        this.recipeDao = recipeDao;
    }

    public int createRecipe(String name, List<RecipeIngredient> ingredients) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Recipe name must not be empty");
        }
        if (ingredients == null || ingredients.isEmpty()) {
            throw new IllegalArgumentException("Recipe must have at least one ingredient");
        }

        double calories = aggregateCalories(ingredients);
        double fatCalories = aggregateFatCalories(ingredients);
        double protein = aggregateProtein(ingredients);
        double fiber = aggregateFiber(ingredients);
        double netCarbs = aggregateNetCarbs(ingredients);

        int recipeId = foodListDao.insertRecipe(name.trim(), calories, fatCalories, protein, fiber, netCarbs);

        for (RecipeIngredient ri : ingredients) {
            int ingredientId = foodListDao.getIdByName(ri.getFood().getName());
            if (ingredientId != -1) {
                recipeDao.insertIngredient(recipeId, ingredientId, ri.getFood().getName(), ri.getServingCount());
            }
        }

        return recipeId;
    }

    public void updateRecipe(int foodListId, String name, List<RecipeIngredient> ingredients) {
        double calories = aggregateCalories(ingredients);
        double fatCalories = aggregateFatCalories(ingredients);
        double protein = aggregateProtein(ingredients);
        double fiber = aggregateFiber(ingredients);
        double netCarbs = aggregateNetCarbs(ingredients);

        foodListDao.updateRecipeNutrition(foodListId, calories, fatCalories, protein, fiber, netCarbs);

        recipeDao.deleteIngredientsForRecipe(foodListId);
        for (RecipeIngredient ri : ingredients) {
            int ingredientId = foodListDao.getIdByName(ri.getFood().getName());
            if (ingredientId != -1) {
                recipeDao.insertIngredient(foodListId, ingredientId, ri.getFood().getName(), ri.getServingCount());
            }
        }
    }

    public void deleteRecipe(int foodListId) {
        recipeDao.deleteIngredientsForRecipe(foodListId);
        foodListDao.deleteFoodListItem(foodListId);
    }

    public List<Food> getRecipes() {
        return foodListDao.getRecipes();
    }

    public List<RecipeIngredient> getRecipeIngredients(int foodListId) {
        return recipeDao.getIngredients(foodListId);
    }

    public static double aggregateCalories(List<RecipeIngredient> ingredients) {
        double total = 0;
        for (RecipeIngredient ri : ingredients) {
            total += ri.getFood().getCalories() * ri.getServingCount();
        }
        return total;
    }

    public static double aggregateFatCalories(List<RecipeIngredient> ingredients) {
        double total = 0;
        for (RecipeIngredient ri : ingredients) {
            total += ri.getFood().getFatCalories() * ri.getServingCount();
        }
        return total;
    }

    public static double aggregateProtein(List<RecipeIngredient> ingredients) {
        double total = 0;
        for (RecipeIngredient ri : ingredients) {
            total += ri.getFood().getProtein() * ri.getServingCount();
        }
        return total;
    }

    public static double aggregateFiber(List<RecipeIngredient> ingredients) {
        double total = 0;
        for (RecipeIngredient ri : ingredients) {
            total += ri.getFood().getFiber() * ri.getServingCount();
        }
        return total;
    }

    public static double aggregateNetCarbs(List<RecipeIngredient> ingredients) {
        double total = 0;
        for (RecipeIngredient ri : ingredients) {
            total += ri.getFood().getCarbs() * ri.getServingCount();
        }
        return total;
    }
}
