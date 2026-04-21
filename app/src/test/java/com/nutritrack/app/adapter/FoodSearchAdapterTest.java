package com.nutritrack.app.adapter;

import com.nutritrack.app.model.Food;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FoodSearchAdapterTest {

    private List<Food> testFoods;

    @BeforeEach
    public void setUp() {
        testFoods = Arrays.asList(
            new Food("Banana", 1.0, "Medium", 105, 3, 1.3, 3.1, 27),
            new Food("Egg - Medium", 1.0, "Whole", 80, 50, 6, 0, 1),
            new Food("Chicken Breast", 4.0, "oz", 187, 36, 35, 0, 0),
            new Food("Brown Rice", 0.5, "Cup", 108, 7, 2.5, 1.8, 22)
        );
    }

    @Test
    public void shouldFilterByPartialNameMatch() {
        List<Food> result = FoodSearchAdapter.filterFoods(testFoods, "ban");

        assertEquals(1, result.size());
        assertEquals("Banana", result.get(0).getName());
    }

    @Test
    public void shouldFilterCaseInsensitively() {
        List<Food> result = FoodSearchAdapter.filterFoods(testFoods, "EGG");

        assertEquals(1, result.size());
        assertEquals("Egg - Medium", result.get(0).getName());
    }

    @Test
    public void shouldReturnEmptyListForEmptyQuery() {
        List<Food> result = FoodSearchAdapter.filterFoods(testFoods, "");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void shouldReturnEmptyListForNullQuery() {
        List<Food> result = FoodSearchAdapter.filterFoods(testFoods, null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void shouldReturnEmptyListWhenNoMatch() {
        List<Food> result = FoodSearchAdapter.filterFoods(testFoods, "pizza");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void shouldReturnMultipleMatchesWhenQueryMatchesSeveral() {
        List<Food> result = FoodSearchAdapter.filterFoods(testFoods, "e");

        // Banana doesn't have 'e', but "Egg - Medium", "Chicken Breast", "Brown Rice" do
        assertEquals(3, result.size());
    }

    @Test
    public void shouldHandleEmptyFoodList() {
        List<Food> result = FoodSearchAdapter.filterFoods(Collections.emptyList(), "banana");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
