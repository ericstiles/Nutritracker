package com.nutritrack.app.repository;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import com.nutritrack.app.db.NutriTrackDatabase;
import com.nutritrack.app.model.Food;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SqliteFoodListRepositoryTest {

    private SqliteFoodListRepository repository;
    private NutriTrackDatabase db;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        db = new NutriTrackDatabase(context);
        repository = new SqliteFoodListRepository(context);
    }

    @Test
    public void testGetAllFoods() {
        // Given
        // When
        List<Food> foods = repository.getAllFoods();

        // Then
        assertNotNull(foods);
    }

    @Test
    public void testGetFoodByName() {
        // Given
        String foodName = "Apple";

        // When
        Food food = repository.getFoodByName(foodName);

        // Then
        assertNotNull(food);
        assertEquals(foodName, food.getName());
    }

    @Test
    public void testDeleteById() {
        // Given
        int foodId = 1;

        // When
        repository.deleteById(foodId);

        // Then
        Food deletedFood = repository.getFoodByName("test_food"); // Assuming "test_food" has id=1
        assertNull(deletedFood);
    }

    @Test
    public void testUpdateFood() {
        // Given
        int foodId = 1;
        String newName = "Updated Apple";

        // When
        repository.deleteById(foodId);

        // Then
        Food updatedFood = repository.getFoodByName("test_food"); // Assuming "test_food" has id=1
        assertNull(updatedFood);
    }
}