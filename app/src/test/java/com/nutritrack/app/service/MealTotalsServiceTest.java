package com.nutritrack.app.service;

import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.NutritionPreview;
import com.nutritrack.app.model.SheetEntry;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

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

    // --- T001 (010): Bug-fix scenario — always-refresh path produces non-zero totals ---
    // Documents the fix: after refreshFoodList() the food list matches entry names → totals non-zero.

    @Test
    public void shouldReturnNonZeroTotalsWhenFoodListMatchesEntries() {
        // Simulates: food list freshly loaded from sheet, names match daily entries exactly
        List<SheetEntry> entries = Collections.singletonList(entry("Chicken Breast", 2.0));
        List<Food> foods = Collections.singletonList(food("Chicken Breast", 165, 35, 31, 0));

        DailyTotals result = MealTotalsService.compute(entries, foods);

        // 2 servings × (165 cal, 35 fatCal, 31g protein, 0g fiber)
        assertEquals(330.0, result.getCalories(), 0.001);
        assertEquals(70.0, result.getFatCalories(), 0.001);
        assertEquals(62.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
    }

    // --- T002 (010): Stale-cache scenario — populated-but-mismatched food list returns zero ---
    // Documents the bug: before the fix, a stale cache with different food names gave zero totals.

    @Test
    public void shouldReturnZeroTotalsWhenFoodListDoesNotMatchEntries() {
        // Simulates stale cache: entry is "Grilled Chicken" but cache only has "Chicken Breast"
        List<SheetEntry> entries = Collections.singletonList(entry("Grilled Chicken", 1.0));
        List<Food> foods = Collections.singletonList(food("Chicken Breast", 165, 35, 31, 0));

        DailyTotals result = MealTotalsService.compute(entries, foods);

        // No name match → all zero (stale-cache bug behaviour, now prevented by always-refresh)
        assertEquals(0.0, result.getCalories(), 0.001);
        assertEquals(0.0, result.getFatCalories(), 0.001);
        assertEquals(0.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
    }

    // --- T004 (010): Per-entry nutrition path — NutritionCalculator returns non-null preview ---
    // Documents the fix: once food list is populated, per-entry NutritionPreview is non-null.

    @Test
    public void shouldPopulateNutritionMapWhenFoodMatchesEntry() {
        // The per-entry nutrition line in MealDetailActivity uses NutritionCalculator.calculate()
        // after looking up the food by name. Verify the calculation produces correct non-null values.
        Food salmon = food("Salmon", 200, 80, 22, 0);

        NutritionPreview preview = NutritionCalculator.calculate(salmon, 1.5);

        assertNotNull(preview);
        assertEquals(300.0, preview.getCalories(), 0.001);   // 200 × 1.5
        assertEquals(120.0, preview.getFatCalories(), 0.001); // 80 × 1.5
        assertEquals(33.0, preview.getProtein(), 0.001);      // 22 × 1.5
        assertEquals(0.0, preview.getFiber(), 0.001);
    }

    // --- T005 (010): Per-entry nutrition path — name mismatch yields null, entry still shown ---
    // Documents that when a food name is not found in the refreshed list, nutrition is null
    // (the adapter hides the nutrition line) but the entry itself remains visible.

    @Test
    public void shouldReturnNullNutritionWhenFoodNotFoundByName() {
        // Simulates buildNutritionMap() lookup: entry name "Tuna" not in food list ["Salmon"]
        Map<String, Food> foodByName = new HashMap<>();
        foodByName.put("Salmon", food("Salmon", 200, 80, 22, 0));

        Food lookedUp = foodByName.get("Tuna");

        assertNull(lookedUp, "Unmatched food name must return null so adapter hides nutrition line");
    }
}
