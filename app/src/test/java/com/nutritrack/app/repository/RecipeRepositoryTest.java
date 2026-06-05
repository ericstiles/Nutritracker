package com.nutritrack.app.repository;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.db.NutriTrackDatabase;
import com.nutritrack.app.db.RecipeDao;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.RecipeIngredient;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class RecipeRepositoryTest {

    private SQLiteDatabase db;
    private RecipeRepository recipeRepository;

    private Food oats;
    private Food proteinPowder;

    @Before
    public void setUp() {
        Context context = RuntimeEnvironment.getApplication();
        NutriTrackDatabase helper = new NutriTrackDatabase(context);
        db = helper.getWritableDatabase();

        FoodListDao foodListDao = new FoodListDao(db);
        RecipeDao recipeDao = new RecipeDao(db);
        recipeRepository = new RecipeRepository(foodListDao, recipeDao);

        // Insert ingredient foods
        db.execSQL("INSERT INTO food_list (name, serving_size, measurement, calories, fat_calories, protein, fiber, net_carbs, default_servings, is_recipe) " +
                "VALUES ('Oats', 1.0, 'cup', 150, 25, 5, 4, 25, 1.0, 0)");
        db.execSQL("INSERT INTO food_list (name, serving_size, measurement, calories, fat_calories, protein, fiber, net_carbs, default_servings, is_recipe) " +
                "VALUES ('Protein Powder', 1.0, 'scoop', 120, 10, 25, 1, 3, 1.0, 0)");

        oats = foodListDao.findByName("Oats");
        proteinPowder = foodListDao.findByName("Protein Powder");
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void createRecipe_aggregatesNutritionCorrectly() {
        List<RecipeIngredient> ingredients = Arrays.asList(
                new RecipeIngredient(oats, 1.0),
                new RecipeIngredient(proteinPowder, 1.5)
        );

        recipeRepository.createRecipe("Morning Mix", ingredients);

        List<Food> recipes = recipeRepository.getRecipes();
        assertEquals(1, recipes.size());
        Food recipe = recipes.get(0);
        assertEquals("Morning Mix", recipe.getName());
        // calories: 150*1 + 120*1.5 = 150 + 180 = 330
        assertEquals(330.0, recipe.getCalories(), 0.001);
        // protein: 5*1 + 25*1.5 = 5 + 37.5 = 42.5
        assertEquals(42.5, recipe.getProtein(), 0.001);
        // fiber: 4*1 + 1*1.5 = 4 + 1.5 = 5.5
        assertEquals(5.5, recipe.getFiber(), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createRecipe_withEmptyName_throwsException() {
        recipeRepository.createRecipe("", Arrays.asList(new RecipeIngredient(oats, 1.0)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void createRecipe_withNoIngredients_throwsException() {
        recipeRepository.createRecipe("Empty Recipe", Collections.emptyList());
    }

    @Test
    public void updateRecipe_updatesNutritionAndIngredients() {
        List<RecipeIngredient> original = Arrays.asList(new RecipeIngredient(oats, 1.0));
        int recipeId = recipeRepository.createRecipe("My Recipe", original);

        // Insert Banana into food_list so getIdByName finds it during updateRecipe
        db.execSQL("INSERT INTO food_list (name, serving_size, measurement, calories, fat_calories, protein, fiber, net_carbs, default_servings, is_recipe) " +
                "VALUES ('Banana', 1.0, 'unit', 90, 5, 1, 3, 20, 1.0, 0)");
        Food banana = new FoodListDao(db).findByName("Banana");

        List<RecipeIngredient> updated = Arrays.asList(
                new RecipeIngredient(oats, 1.0),
                new RecipeIngredient(banana, 1.0)
        );
        recipeRepository.updateRecipe(recipeId, "My Recipe", updated);

        List<RecipeIngredient> ingredients = recipeRepository.getRecipeIngredients(recipeId);
        assertEquals(2, ingredients.size());

        List<Food> recipes = recipeRepository.getRecipes();
        // calories: 150 + 90 = 240
        assertEquals(240.0, recipes.get(0).getCalories(), 0.001);
    }

    @Test
    public void deleteRecipe_removesFromFoodListAndIngredients() {
        List<RecipeIngredient> ingredients = Arrays.asList(new RecipeIngredient(oats, 1.0));
        int recipeId = recipeRepository.createRecipe("To Delete", ingredients);

        recipeRepository.deleteRecipe(recipeId);

        List<Food> recipes = recipeRepository.getRecipes();
        assertTrue(recipes.isEmpty());
        List<RecipeIngredient> remaining = recipeRepository.getRecipeIngredients(recipeId);
        assertTrue(remaining.isEmpty());
    }

    @Test
    public void aggregateCalories_computesCorrectly() {
        List<RecipeIngredient> ingredients = Arrays.asList(
                new RecipeIngredient(oats, 2.0),
                new RecipeIngredient(proteinPowder, 0.5)
        );
        double total = RecipeRepository.aggregateCalories(ingredients);
        // 150*2 + 120*0.5 = 300 + 60 = 360
        assertEquals(360.0, total, 0.001);
    }
}
