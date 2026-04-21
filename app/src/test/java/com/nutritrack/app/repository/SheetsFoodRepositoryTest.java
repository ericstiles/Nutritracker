package com.nutritrack.app.repository;

import com.nutritrack.app.model.Food;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SheetsFoodRepositoryTest {

    // New 9-column layout (no Category): Name, ServingSize, Default, ServingUnit, Calories, FatCal, Protein, Fiber, Carbs
    // New 10-column layout (with Category): Name, Category, ServingSize, Default, ServingUnit, Calories, FatCal, Protein, Fiber, Carbs

    @Test
    public void shouldParseValidRowIntoFood() {
        List<Object> row = Arrays.asList(
            "Banana", 1.0, "1", "Medium", 105.0, 3.0, 1.3, 3.1, 27.0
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
            "Egg - Medium", "1", "1", "Whole", "80", "50", "6", "0", "1"
        );

        Food food = SheetsFoodRepository.parseRow(row);

        assertNotNull(food);
        assertEquals("Egg - Medium", food.getName());
        assertEquals(1.0, food.getServingSize(), 0.001);
        assertEquals("Whole", food.getServingUnit());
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
            Arrays.asList("Banana", 1.0, "1", "Medium", 105.0, 3.0, 1.3, 3.1, 27.0),
            Arrays.asList("Egg - Medium", 1.0, "1", "Whole", 80.0, 50.0, 6.0, 0.0, 1.0)
        );

        List<Food> foods = SheetsFoodRepository.parseRows(rows);

        assertEquals(2, foods.size());
        assertEquals("Banana", foods.get(0).getName());
        assertEquals("Egg - Medium", foods.get(1).getName());
    }

    @Test
    public void shouldSkipInvalidRowsWhenParsingMultiple() {
        List<List<Object>> rows = Arrays.asList(
            Arrays.asList("Banana", 1.0, "1", "Medium", 105.0, 3.0, 1.3, 3.1, 27.0),
            Arrays.asList("Bad Row"),
            Arrays.asList("Egg - Medium", 1.0, "1", "Whole", 80.0, 50.0, 6.0, 0.0, 1.0)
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

    @Test
    public void shouldParseTenColumnRowWithCategoryColumn() {
        // Layout: Name, Category, ServingSize, Default, ServingUnit, Calories, FatCal, Protein, Fiber, Carbs
        List<Object> row = Arrays.asList(
            "A1 Steak Sauce Bold & Spicy", "Sauce", 1, "1", "Tablespoon", 20, 0, 0, 0, 3
        );

        Food food = SheetsFoodRepository.parseRow(row);

        assertNotNull(food);
        assertEquals("A1 Steak Sauce Bold & Spicy", food.getName());
        assertEquals(1.0, food.getServingSize(), 0.001);
        assertEquals("Tablespoon", food.getServingUnit());
        assertEquals(20.0, food.getCalories(), 0.001);
        assertEquals(0.0, food.getFatCalories(), 0.001);
        assertEquals(0.0, food.getProtein(), 0.001);
        assertEquals(0.0, food.getFiber(), 0.001);
        assertEquals(3.0, food.getCarbs(), 0.001);
    }

    @Test
    public void shouldParseMultipleTenColumnRows() {
        List<List<Object>> rows = Arrays.asList(
            Arrays.asList("A1 Steak Sauce Bold & Spicy", "Sauce", 1, "1", "Tablespoon", 20, 0, 0, 0, 3),
            Arrays.asList("Banana", "Fruit", 1.0, "1", "Medium", 105.0, 3.0, 1.3, 3.1, 27.0)
        );

        List<Food> foods = SheetsFoodRepository.parseRows(rows);

        assertEquals(2, foods.size());
        assertEquals("A1 Steak Sauce Bold & Spicy", foods.get(0).getName());
        assertEquals("Banana", foods.get(1).getName());
        assertEquals(105.0, foods.get(1).getCalories(), 0.001);
    }

    @Test
    public void shouldReadDefaultColumnValue() {
        // The Default column (index 2 for no-category) is parsed into defaultServings
        List<Object> row = Arrays.asList(
            "Chicken Breast", 4.0, "2", "oz", 187.0, 36.0, 35.0, 0.0, 0.0
        );

        Food food = SheetsFoodRepository.parseRow(row);

        assertNotNull(food);
        assertEquals("Chicken Breast", food.getName());
        assertEquals(4.0, food.getServingSize(), 0.001);
        assertEquals("oz", food.getServingUnit());
        assertEquals(187.0, food.getCalories(), 0.001);
        assertEquals(2.0, food.getDefaultServings(), 0.001);
    }

    @Test
    public void shouldDefaultToZeroWhenDefaultColumnIsBlank() {
        // Blank Default column → defaultServings = 0 (FoodDetailActivity will use 1.0)
        List<Object> row = Arrays.asList(
            "Banana", 1.0, "", "Medium", 105.0, 3.0, 1.3, 3.1, 27.0
        );

        Food food = SheetsFoodRepository.parseRow(row);

        assertNotNull(food);
        assertEquals(0.0, food.getDefaultServings(), 0.001);
    }
}
