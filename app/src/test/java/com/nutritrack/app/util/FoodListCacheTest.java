package com.nutritrack.app.util;

import com.nutritrack.app.model.Food;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FoodListCacheTest {

    // Note: FoodListCache uses SharedPreferences which requires Android context.
    // These tests verify the serialization/deserialization logic using a testable
    // design where the cache accepts a storage interface.

    @Test
    public void shouldSerializeFoodListToJson() {
        List<Food> foods = Arrays.asList(
            new Food("Banana", 1.0, "Medium", 105, 3, 1.3, 3.1, 27),
            new Food("Egg - Medium", 1.0, "Whole", 80, 50, 6, 0, 1)
        );

        String json = FoodListCache.toJson(foods);

        assertNotNull(json);
        assertTrue(json.contains("Banana"));
        assertTrue(json.contains("Egg - Medium"));
    }

    @Test
    public void shouldDeserializeFoodListFromJson() {
        List<Food> original = Arrays.asList(
            new Food("Banana", 1.0, "Medium", 105, 3, 1.3, 3.1, 27),
            new Food("Egg - Medium", 1.0, "Whole", 80, 50, 6, 0, 1)
        );

        String json = FoodListCache.toJson(original);
        List<Food> restored = FoodListCache.fromJson(json);

        assertNotNull(restored);
        assertEquals(2, restored.size());
        assertEquals("Banana", restored.get(0).getName());
        assertEquals("Egg - Medium", restored.get(1).getName());
        assertEquals(105, restored.get(0).getCalories(), 0.001);
    }

    @Test
    public void shouldReturnEmptyListForNullJson() {
        List<Food> result = FoodListCache.fromJson(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void shouldReturnEmptyListForEmptyJson() {
        List<Food> result = FoodListCache.fromJson("");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
