package com.nutritrack.app.cache;

import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.SheetEntry;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SyncOperationTest {

    // ── forAdd ────────────────────────────────────────────────────────────────

    @Test
    public void forAdd_setsCorrectType() {
        FoodEntry entry = new FoodEntry("Oats", 1.0, MealCategory.BREAKFAST);
        SyncOperation op = SyncOperation.forAdd("3/21", entry);
        assertEquals(SyncOperationType.ADD, op.getType());
    }

    @Test
    public void forAdd_storesDateAndFoodEntry() {
        FoodEntry entry = new FoodEntry("Oats", 1.0, MealCategory.BREAKFAST);
        SyncOperation op = SyncOperation.forAdd("3/21", entry);
        assertEquals("3/21", op.getDate());
        assertEquals(entry, op.getFoodEntry());
    }

    @Test
    public void forAdd_oldEntryAndMealAreNull() {
        FoodEntry entry = new FoodEntry("Oats", 1.0, MealCategory.BREAKFAST);
        SyncOperation op = SyncOperation.forAdd("3/21", entry);
        assertNull(op.getOldEntry());
        assertNull(op.getNewMeal());
        assertEquals(0.0, op.getNewServings(), 0.0);
    }

    // ── forEdit ───────────────────────────────────────────────────────────────

    @Test
    public void forEdit_setsCorrectType() {
        SheetEntry old = new SheetEntry("Chicken", 1.0, MealCategory.LUNCH, 5);
        SyncOperation op = SyncOperation.forEdit("3/21", old, 2.0, MealCategory.DINNER);
        assertEquals(SyncOperationType.EDIT, op.getType());
    }

    @Test
    public void forEdit_storesAllFields() {
        SheetEntry old = new SheetEntry("Chicken", 1.0, MealCategory.LUNCH, 5);
        SyncOperation op = SyncOperation.forEdit("3/21", old, 2.0, MealCategory.DINNER);
        assertEquals("3/21", op.getDate());
        assertEquals(old, op.getOldEntry());
        assertEquals(2.0, op.getNewServings(), 0.001);
        assertEquals(MealCategory.DINNER, op.getNewMeal());
    }

    @Test
    public void forEdit_foodEntryIsNull() {
        SheetEntry old = new SheetEntry("Chicken", 1.0, MealCategory.LUNCH, 5);
        SyncOperation op = SyncOperation.forEdit("3/21", old, 2.0, MealCategory.DINNER);
        assertNull(op.getFoodEntry());
    }

    // ── forDelete ─────────────────────────────────────────────────────────────

    @Test
    public void forDelete_setsCorrectType() {
        SheetEntry entry = new SheetEntry("Eggs", 2.0, MealCategory.BREAKFAST, 3);
        SyncOperation op = SyncOperation.forDelete("3/21", entry);
        assertEquals(SyncOperationType.DELETE, op.getType());
    }

    @Test
    public void forDelete_storesDateAndOldEntry() {
        SheetEntry entry = new SheetEntry("Eggs", 2.0, MealCategory.BREAKFAST, 3);
        SyncOperation op = SyncOperation.forDelete("3/21", entry);
        assertEquals("3/21", op.getDate());
        assertEquals(entry, op.getOldEntry());
    }

    @Test
    public void forDelete_foodEntryAndMealAreNull() {
        SheetEntry entry = new SheetEntry("Eggs", 2.0, MealCategory.BREAKFAST, 3);
        SyncOperation op = SyncOperation.forDelete("3/21", entry);
        assertNull(op.getFoodEntry());
        assertNull(op.getNewMeal());
        assertEquals(0.0, op.getNewServings(), 0.0);
    }
}
