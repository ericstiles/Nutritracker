package com.nutritrack.app.repository;

import com.nutritrack.app.model.Food;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SheetsFoodRepositoryTest {

    @Test
    public void shouldParseValidRowIntoFood() {
        List<Object> row = Arrays.asList(
            "Banana", 1.0, "Medium", 105.0, 3.0, 1.3, 3.1, 27.0
        );

        Food food = SheetsFoodRepository.parseRow(row);

        assertNotNull(food);
        assertEquals("Banana", food.getName());
        assertEquals(1.0, food.getServingSize(), 0.001);
        assertEquals("Medium", food.getServingUnit());
        assertEquals(105.0, food.getCalories(), 0.001);
        assertEquals(3.0, food.getFatCalories(), 0.001);
        assertEquals(1.3, food.getProtein(), 0.001);
        assertEquals(3.1, food.getFiber(), 0.001);
        assertEquals(27.0, food.getCarbs(), 0.001);
    }

    @Test
    public void shouldParseStringNumbersIntoDoubles() {
        List<Object> row = Arrays.asList(
            "Egg - Medium", "1", "Whole", "80", "50", "6", "0", "1"
        );

        Food food = SheetsFoodRepository.parseRow(row);

        assertNotNull(food);
        assertEquals("Egg - Medium", food.getName());
        assertEquals(1.0, food.getServingSize(), 0.001);
        assertEquals(80.0, food.getCalories(), 0.001);
        assertEquals(50.0, food.getFatCalories(), 0.001);
        assertEquals(6.0, food.getProtein(), 0.001);
        assertEquals(0.0, food.getFiber(), 0.001);
        assertEquals(1.0, food.getCarbs(), 0.001);
    }

    @Test
    public void shouldReturnNullForRowWithTooFewColumns() {
        List<Object> row = Arrays.asList("Banana", 1.0, "Medium");

        Food food = SheetsFoodRepository.parseRow(row);

        assertNull(food);
    }

    @Test
    public void shouldParseMultipleRows() {
        List<List<Object>> rows = Arrays.asList(
            Arrays.asList("Banana", 1.0, "Medium", 105.0, 3.0, 1.3, 3.1, 27.0),
            Arrays.asList("Egg - Medium", 1.0, "Whole", 80.0, 50.0, 6.0, 0.0, 1.0)
        );

        List<Food> foods = SheetsFoodRepository.parseRows(rows);

        assertEquals(2, foods.size());
        assertEquals("Banana", foods.get(0).getName());
        assertEquals("Egg - Medium", foods.get(1).getName());
    }

    @Test
    public void shouldSkipInvalidRowsWhenParsingMultiple() {
        List<List<Object>> rows = Arrays.asList(
            Arrays.asList("Banana", 1.0, "Medium", 105.0, 3.0, 1.3, 3.1, 27.0),
            Arrays.asList("Bad Row"),
            Arrays.asList("Egg - Medium", 1.0, "Whole", 80.0, 50.0, 6.0, 0.0, 1.0)
        );

        List<Food> foods = SheetsFoodRepository.parseRows(rows);

        assertEquals(2, foods.size());
    }

    @Test
    public void shouldReturnEmptyListForEmptyRows() {
        List<Food> foods = SheetsFoodRepository.parseRows(Collections.emptyList());

        assertNotNull(foods);
        assertTrue(foods.isEmpty());
    }
}
