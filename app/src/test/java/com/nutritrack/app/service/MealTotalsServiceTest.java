package com.nutritrack.app.service;

import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.SheetEntry;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class MealTotalsServiceTest {

    // --- Test helpers ---

    private Food food(String name, double cal, double fatCal, double protein, double fiber) {
        return new Food(name, 1.0, "serving", cal, fatCal, protein, fiber, 0);
    }

    private SheetEntry entry(String foodName, double servings) {
        return new SheetEntry(foodName, servings, MealCategory.BREAKFAST, 0);
    }

    // --- T007: shouldReturnZeroTotalsWhenEntryListIsEmpty ---

    @Test
    public void shouldReturnZeroTotalsWhenEntryListIsEmpty() {
        List<Food> foods = Collections.singletonList(food("Egg", 80, 50, 6, 0));

        DailyTotals result = MealTotalsService.compute(Collections.emptyList(), foods);

        assertEquals(0.0, result.getCalories(), 0.001);
        assertEquals(0.0, result.getFatCalories(), 0.001);
        assertEquals(0.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
    }

    @Test
    public void shouldReturnZeroTotalsWhenEntryListIsNull() {
        List<Food> foods = Collections.singletonList(food("Egg", 80, 50, 6, 0));

        DailyTotals result = MealTotalsService.compute(null, foods);

        assertEquals(0.0, result.getCalories(), 0.001);
        assertEquals(0.0, result.getFatCalories(), 0.001);
        assertEquals(0.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
    }

    @Test
    public void shouldReturnZeroTotalsWhenFoodListIsNull() {
        List<SheetEntry> entries = Collections.singletonList(entry("Egg", 1.0));

        DailyTotals result = MealTotalsService.compute(entries, null);

        assertEquals(0.0, result.getCalories(), 0.001);
        assertEquals(0.0, result.getFatCalories(), 0.001);
        assertEquals(0.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
    }

    @Test
    public void shouldReturnZeroTotalsWhenFoodListIsEmpty() {
        List<SheetEntry> entries = Collections.singletonList(entry("Egg", 1.0));

        DailyTotals result = MealTotalsService.compute(entries, Collections.emptyList());

        assertEquals(0.0, result.getCalories(), 0.001);
        assertEquals(0.0, result.getFatCalories(), 0.001);
        assertEquals(0.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
    }

    // --- T008: shouldComputeCorrectTotalsForMatchingEntries ---

    @Test
    public void shouldComputeCorrectTotalsForSingleEntryOneServing() {
        List<SheetEntry> entries = Collections.singletonList(entry("Egg", 1.0));
        List<Food> foods = Collections.singletonList(food("Egg", 80, 50, 6, 0));

        DailyTotals result = MealTotalsService.compute(entries, foods);

        assertEquals(80.0, result.getCalories(), 0.001);
        assertEquals(50.0, result.getFatCalories(), 0.001);
        assertEquals(6.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
    }

    @Test
    public void shouldComputeCorrectTotalsForSingleEntryMultipleServings() {
        List<SheetEntry> entries = Collections.singletonList(entry("Egg", 3.0));
        List<Food> foods = Collections.singletonList(food("Egg", 80, 50, 6, 0));

        DailyTotals result = MealTotalsService.compute(entries, foods);

        assertEquals(240.0, result.getCalories(), 0.001);
        assertEquals(150.0, result.getFatCalories(), 0.001);
        assertEquals(18.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
    }

    @Test
    public void shouldSumTotalsAcrossMultipleEntries() {
        List<SheetEntry> entries = Arrays.asList(
                entry("Egg", 2.0),
                entry("Banana", 1.0)
        );
        List<Food> foods = Arrays.asList(
                food("Egg", 80, 50, 6, 0),
                food("Banana", 105, 3, 1.3, 3.1)
        );

        DailyTotals result = MealTotalsService.compute(entries, foods);

        assertEquals(265.0, result.getCalories(), 0.001);   // 80*2 + 105
        assertEquals(103.0, result.getFatCalories(), 0.001); // 50*2 + 3
        assertEquals(13.3, result.getProtein(), 0.001);      // 6*2 + 1.3
        assertEquals(3.1, result.getFiber(), 0.001);          // 0*2 + 3.1
    }

    // --- T009: shouldSkipEntryWhenFoodNotFoundInCache ---

    @Test
    public void shouldSkipEntryWhenFoodNotFoundInCache() {
        List<SheetEntry> entries = Arrays.asList(
                entry("Egg", 1.0),
                entry("UnknownFood", 2.0)
        );
        List<Food> foods = Collections.singletonList(food("Egg", 80, 50, 6, 0));

        DailyTotals result = MealTotalsService.compute(entries, foods);

        // Only Egg is counted; UnknownFood is skipped
        assertEquals(80.0, result.getCalories(), 0.001);
        assertEquals(50.0, result.getFatCalories(), 0.001);
        assertEquals(6.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
    }

    @Test
    public void shouldReturnZeroTotalsWhenNoEntriesMatchFoodCache() {
        List<SheetEntry> entries = Collections.singletonList(entry("UnknownFood", 1.0));
        List<Food> foods = Collections.singletonList(food("Egg", 80, 50, 6, 0));

        DailyTotals result = MealTotalsService.compute(entries, foods);

        assertEquals(0.0, result.getCalories(), 0.001);
        assertEquals(0.0, result.getFatCalories(), 0.001);
        assertEquals(0.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
    }
}
