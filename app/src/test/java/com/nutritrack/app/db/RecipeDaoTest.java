package com.nutritrack.app.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.RecipeIngredient;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class RecipeDaoTest {

    private SQLiteDatabase db;
    private RecipeDao recipeDao;
    private FoodListDao foodListDao;

    @Before
    public void setUp() {
        Context context = RuntimeEnvironment.getApplication();
        NutriTrackDatabase helper = new NutriTrackDatabase(context);
        db = helper.getWritableDatabase();
        recipeDao = new RecipeDao(db);
        foodListDao = new FoodListDao(db);

        // Insert a recipe food_list row and an ingredient food_list row for testing
        db.execSQL("INSERT INTO food_list (name, serving_size, measurement, calories, fat_calories, protein, fiber, net_carbs, default_servings, is_recipe) " +
                "VALUES ('Test Recipe', 1.0, 'serving', 200, 20, 10, 3, 15, 1.0, 1)");
        db.execSQL("INSERT INTO food_list (name, serving_size, measurement, calories, fat_calories, protein, fiber, net_carbs, default_servings, is_recipe) " +
                "VALUES ('Oats', 1.0, 'cup', 150, 25, 5, 4, 25, 1.0, 0)");
    }

    @After
    public void tearDown() {
        db.close();
    }

    private int getRecipeId() {
        android.database.Cursor c = db.rawQuery("SELECT id FROM food_list WHERE name='Test Recipe'", null);
        try {
            c.moveToFirst();
            return c.getInt(0);
        } finally {
            c.close();
        }
    }

    private int getOatsId() {
        android.database.Cursor c = db.rawQuery("SELECT id FROM food_list WHERE name='Oats'", null);
        try {
            c.moveToFirst();
            return c.getInt(0);
        } finally {
            c.close();
        }
    }

    @Test
    public void insertIngredient_thenGetIngredients_returnsList() {
        int recipeId = getRecipeId();
        int oatsId = getOatsId();

        recipeDao.insertIngredient(recipeId, oatsId, "Oats", 2.0);

        List<RecipeIngredient> ingredients = recipeDao.getIngredients(recipeId);
        assertEquals(1, ingredients.size());
        assertEquals("Oats", ingredients.get(0).getFood().getName());
        assertEquals(2.0, ingredients.get(0).getServingCount(), 0.001);
    }

    @Test
    public void getIngredients_whenEmpty_returnsEmptyList() {
        int recipeId = getRecipeId();
        List<RecipeIngredient> ingredients = recipeDao.getIngredients(recipeId);
        assertTrue(ingredients.isEmpty());
    }

    @Test
    public void deleteIngredientsForRecipe_removesAll() {
        int recipeId = getRecipeId();
        int oatsId = getOatsId();

        recipeDao.insertIngredient(recipeId, oatsId, "Oats", 1.0);
        recipeDao.deleteIngredientsForRecipe(recipeId);

        List<RecipeIngredient> ingredients = recipeDao.getIngredients(recipeId);
        assertTrue(ingredients.isEmpty());
    }

    @Test
    public void uniqueConstraint_preventsDuplicateIngredient() {
        int recipeId = getRecipeId();
        int oatsId = getOatsId();

        recipeDao.insertIngredient(recipeId, oatsId, "Oats", 1.0);
        // Second insert of same pair should be ignored (CONFLICT_IGNORE)
        recipeDao.insertIngredient(recipeId, oatsId, "Oats", 2.0);

        List<RecipeIngredient> ingredients = recipeDao.getIngredients(recipeId);
        assertEquals(1, ingredients.size());
        assertEquals(1.0, ingredients.get(0).getServingCount(), 0.001);
    }

    @Test
    public void insertIngredient_persistsIngredientNameAndNotDeleted() {
        int recipeId = getRecipeId();
        int oatsId = getOatsId();

        recipeDao.insertIngredient(recipeId, oatsId, "Oats", 2.0);

        List<RecipeIngredient> ingredients = recipeDao.getIngredients(recipeId);
        assertEquals(1, ingredients.size());
        RecipeIngredient ingredient = ingredients.get(0);
        assertEquals("Oats", ingredient.getIngredientName());
        assertFalse(ingredient.isDeleted());
        assertEquals("Oats", ingredient.getFood().getName());
    }

    @Test
    public void getIngredients_whenFoodListRowDeleted_returnsDeletedPlaceholder() {
        int recipeId = getRecipeId();
        int oatsId = getOatsId();

        recipeDao.insertIngredient(recipeId, oatsId, "Oats", 2.0);
        db.execSQL("DELETE FROM food_list WHERE id = " + oatsId);

        List<RecipeIngredient> ingredients = recipeDao.getIngredients(recipeId);
        assertEquals(1, ingredients.size());
        RecipeIngredient ingredient = ingredients.get(0);
        assertTrue(ingredient.isDeleted());
        assertEquals("Oats", ingredient.getIngredientName());
        assertNull(ingredient.getFood());
        assertEquals(2.0, ingredient.getServingCount(), 0.001);
    }
}
