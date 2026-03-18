package com.nutritrack.app.repository;

import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.NewFoodListEntry;
import com.nutritrack.app.model.SheetEntry;

import java.util.List;

public interface EntryRepository {
    void insertEntry(FoodEntry entry, String tabName) throws Exception;
    void ensureDailyTabExists(String date) throws Exception;
    DailyTotals getDailyTotals(String date) throws Exception;
    void addFoodToList(NewFoodListEntry entry) throws Exception;
    List<SheetEntry> getEntries(String date) throws Exception;
    void updateEntry(String date, SheetEntry oldEntry, double newServings, MealCategory newMeal) throws Exception;
    void deleteEntry(String date, SheetEntry entry) throws Exception;
    List<DailyTotals> getWeeklyTotals(String endDate) throws Exception;
}
