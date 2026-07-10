package com.nutritrack.app.repository;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import com.nutritrack.app.db.NutriTrackDatabase;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.NewFoodListEntry;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

public class SqliteFoodListRepositoryTest {

    private SqliteFoodListRepository repository;
    private Context context;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        NutriTrackDatabase.createSchema(NutriTrackDatabase.getDatabase(context)); // Ensure schema is created
        repository = new SqliteFoodListRepository(context);
    }

    @Test
    public void testUpdateFood() {
        // Arrange: Insert a food item first
        NewFoodListEntry initialEntry = new NewFoodListEntry("Apple", "", 1.0, "unit", 95.0, 0.3, 0.4, 0.0, 25.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        repository.importBatch(List.of(initialEntry));

        Food updatedFood = new Food("Apple", 1.0, "unit", 100.0, 0.5, 0.5, 0.0, 26.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);

        // Act: Update the food item
        repository.update(updatedFood);

        // Assert: Verify that the update was successful
        Food retrievedFood = repository.getAllFoods().stream().filter(f -> f.getName().equals("Apple")).findFirst().orElse(null);
        assertNotNull(retrievedFood);
        assertEquals(100.0, retrievedFood.getCalories(), 0.001);
    }

    @Test
    public void testDeleteById() {
        // Arrange: Insert a food item first
        NewFoodListEntry initialEntry = new NewFoodListEntry("Banana", "", 1.0, "unit", 105.0, 0.4, 1.3, 0.0, 27.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        repository.importBatch(List.of(initialEntry));
        int foodId = repository.getAllFoods().stream().filter(f -> f.getName().equals("Banana")).findFirst().get().getId();

        // Act: Delete the food item by ID
        repository.deleteById(foodId);

        // Assert: Verify that the food item is no longer present
        assertFalse(repository.getAllFoods().stream().anyMatch(f -> f.getName().equals("Banana")));
    }
}