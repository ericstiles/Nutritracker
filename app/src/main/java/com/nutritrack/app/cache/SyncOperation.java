package com.nutritrack.app.cache;

import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.SheetEntry;

/** Immutable value object representing a pending write-through operation queued for background sync. */
public class SyncOperation {

    private final SyncOperationType type;
    private final String date;
    private final FoodEntry foodEntry;    // non-null for ADD
    private final SheetEntry oldEntry;   // non-null for EDIT/DELETE
    private final double newServings;    // used for EDIT
    private final MealCategory newMeal;  // used for EDIT

    private SyncOperation(SyncOperationType type, String date,
                          FoodEntry foodEntry, SheetEntry oldEntry,
                          double newServings, MealCategory newMeal) {
        this.type = type;
        this.date = date;
        this.foodEntry = foodEntry;
        this.oldEntry = oldEntry;
        this.newServings = newServings;
        this.newMeal = newMeal;
    }

    public static SyncOperation forAdd(String date, FoodEntry foodEntry) {
        return new SyncOperation(SyncOperationType.ADD, date, foodEntry, null, 0, null);
    }

    public static SyncOperation forEdit(String date, SheetEntry oldEntry, double newServings, MealCategory newMeal) {
        return new SyncOperation(SyncOperationType.EDIT, date, null, oldEntry, newServings, newMeal);
    }

    public static SyncOperation forDelete(String date, SheetEntry entry) {
        return new SyncOperation(SyncOperationType.DELETE, date, null, entry, 0, null);
    }

    public SyncOperationType getType() { return type; }
    public String getDate() { return date; }
    public FoodEntry getFoodEntry() { return foodEntry; }
    public SheetEntry getOldEntry() { return oldEntry; }
    public double getNewServings() { return newServings; }
    public MealCategory getNewMeal() { return newMeal; }
}
