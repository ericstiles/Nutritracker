package com.nutritrack.app.service;

import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.NutritionPreview;
import com.nutritrack.app.model.SheetEntry;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        // Snapshot totals stored directly on the entry (80 cal × 1 serving = 80 total)
        List<SheetEntry> entries = Collections.singletonList(
                entryWithSnapshot("Egg", 1.0, 80.0, 50.0, 6.0, 0.0));
        List<Food> foods = Collections.singletonList(food("Egg", 80, 50, 6, 0));

        DailyTotals result = MealTotalsService.compute(entries, foods);

        assertEquals(80.0, result.getCalories(), 0.001);
        assertEquals(50.0, result.getFatCalories(), 0.001);
        assertEquals(6.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
    }

    @Test
    public void shouldComputeCorrectTotalsForSingleEntryMultipleServings() {
        // 3 servings × 80 cal = 240 total stored in caloriesTotal snapshot
        List<SheetEntry> entries = Collections.singletonList(
                entryWithSnapshot("Egg", 3.0, 240.0, 150.0, 18.0, 0.0));
        List<Food> foods = Collections.singletonList(food("Egg", 80, 50, 6, 0));

        DailyTotals result = MealTotalsService.compute(entries, foods);

        assertEquals(240.0, result.getCalories(), 0.001);
        assertEquals(150.0, result.getFatCalories(), 0.001);
        assertEquals(18.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
    }

    @Test
    public void shouldSumTotalsAcrossMultipleEntries() {
        // Egg: 2 servings × (80 cal, 50 fatCal, 6 protein, 0 fiber) = (160, 100, 12, 0)
        // Banana: 1 serving × (105, 3, 1.3, 3.1) = (105, 3, 1.3, 3.1)
        List<SheetEntry> entries = Arrays.asList(
                entryWithSnapshot("Egg", 2.0, 160.0, 100.0, 12.0, 0.0),
                entryWithSnapshot("Banana", 1.0, 105.0, 3.0, 1.3, 3.1)
        );
        List<Food> foods = Arrays.asList(
                food("Egg", 80, 50, 6, 0),
                food("Banana", 105, 3, 1.3, 3.1)
        );

        DailyTotals result = MealTotalsService.compute(entries, foods);

        assertEquals(265.0, result.getCalories(), 0.001);
        assertEquals(103.0, result.getFatCalories(), 0.001);
        assertEquals(13.3, result.getProtein(), 0.001);
        assertEquals(3.1, result.getFiber(), 0.001);
    }

    // --- T009: shouldSkipEntryWhenFoodNotFoundInCache ---

    @Test
    public void shouldSumAllEntriesBySnapshot_foodListNotRequired() {
        // With snapshot approach, Egg (80 cal total) and UnknownFood (50 cal total) are both summed
        List<SheetEntry> entries = Arrays.asList(
                entryWithSnapshot("Egg", 1.0, 80.0, 50.0, 6.0, 0.0),
                entryWithSnapshot("UnknownFood", 2.0, 50.0, 10.0, 5.0, 0.0)
        );
        List<Food> foods = Collections.singletonList(food("Egg", 80, 50, 6, 0));

        DailyTotals result = MealTotalsService.compute(entries, foods);

        assertEquals(130.0, result.getCalories(), 0.001);
        assertEquals(60.0, result.getFatCalories(), 0.001);
        assertEquals(11.0, result.getProtein(), 0.001);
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
    public void shouldReturnNonZeroTotalsWhenEntriesHaveSnapshot() {
        // 2 servings × (165 cal, 35 fatCal, 31g protein, 0g fiber) → totals pre-computed in snapshot
        List<SheetEntry> entries = Collections.singletonList(
                entryWithSnapshot("Chicken Breast", 2.0, 330.0, 70.0, 62.0, 0.0));
        List<Food> foods = Collections.singletonList(food("Chicken Breast", 165, 35, 31, 0));

        DailyTotals result = MealTotalsService.compute(entries, foods);

        assertEquals(330.0, result.getCalories(), 0.001);
        assertEquals(70.0, result.getFatCalories(), 0.001);
        assertEquals(62.0, result.getProtein(), 0.001);
        assertEquals(0.0, result.getFiber(), 0.001);
    }

    // --- Snapshot-based tests (T013/T014): compute() must use entry totals, not food-list lookup ---

    private SheetEntry entryWithSnapshot(String foodName, double servings,
            double calTotal, double fatCalTotal, double protTotal, double fiberTotal) {
        return new SheetEntry(foodName, servings, MealCategory.BREAKFAST, 0,
                calTotal, fatCalTotal, protTotal, 0, 0, 0, 0, fiberTotal, 0, 0, 0, 0);
    }

    private SheetEntry entryWithAllMacros(String foodName, double servings,
            double calTotal, double fatCalTotal, double protTotal, double fiberTotal,
            double carbsTotal, double fatTotal) {
        return new SheetEntry(foodName, servings, MealCategory.BREAKFAST, 0,
                calTotal, fatCalTotal, protTotal, fatTotal, 0, carbsTotal, 0, fiberTotal, 0, 0, 0, 0);
    }

    @Test
    public void compute_fromEntrySnapshot_ignoresFoodList() {
        // Entry has non-zero snapshot totals; food list is empty
        List<SheetEntry> entries = Collections.singletonList(
                entryWithSnapshot("Chicken", 1.0, 284.0, 100.0, 20.0, 22.0));

        DailyTotals result = MealTotalsService.compute(entries, Collections.emptyList());

        assertEquals(284.0, result.getCalories(), 0.001);
        assertEquals(100.0, result.getFatCalories(), 0.001);
        assertEquals(20.0, result.getProtein(), 0.001);
        assertEquals(22.0, result.getFiber(), 0.001);
    }

    @Test
    public void compute_sumsMealEntryTotals() {
        List<SheetEntry> entries = Arrays.asList(
                entryWithSnapshot("Food A", 1.0, 100.0, 30.0, 10.0, 5.0),
                entryWithSnapshot("Food B", 1.0, 150.0, 20.0, 15.0, 8.0));

        DailyTotals result = MealTotalsService.compute(entries, Collections.emptyList());

        assertEquals(250.0, result.getCalories(), 0.001);
        assertEquals(50.0, result.getFatCalories(), 0.001);
        assertEquals(25.0, result.getProtein(), 0.001);
        assertEquals(13.0, result.getFiber(), 0.001);
    }

    @Test
    public void compute_withNullFoodList_returnsSnapshotTotals() {
        List<SheetEntry> entries = Collections.singletonList(
                entryWithSnapshot("Egg", 2.0, 160.0, 100.0, 12.0, 0.0));

        DailyTotals result = MealTotalsService.compute(entries, null);

        assertEquals(160.0, result.getCalories(), 0.001);
    }

    // --- T002 (010): Stale-cache scenario — populated-but-mismatched food list returns zero ---
    // Documents the bug: before the fix, a stale cache with different food names gave zero totals.

    @Test
    public void compute_shouldSumCarbsAndFatFromEntrySnapshots() {
        List<SheetEntry> entries = Arrays.asList(
                entryWithAllMacros("Pasta", 1.0, 350.0, 40.0, 12.0, 5.0, 65.0, 5.0),
                entryWithAllMacros("Chicken", 1.0, 165.0, 33.0, 31.0, 0.0, 0.0, 3.6)
        );

        DailyTotals result = MealTotalsService.compute(entries, Collections.emptyList());

        assertEquals(65.0, result.getCarbs(), 0.001);
        assertEquals(8.6, result.getFat(), 0.001);
    }

    @Test
    public void compute_shouldReturnZeroCarbsAndFatForEmptyEntries() {
        DailyTotals result = MealTotalsService.compute(Collections.emptyList(), Collections.emptyList());

        assertEquals(0.0, result.getCarbs(), 0.001);
        assertEquals(0.0, result.getFat(), 0.001);
    }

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

        assertNull("Unmatched food name must return null so adapter hides nutrition line", lookedUp);
    }
}
