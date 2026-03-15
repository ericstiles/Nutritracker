package com.nutritrack.app.repository;

import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.NewFoodListEntry;

public interface EntryRepository {
    void insertEntry(FoodEntry entry, String tabName) throws Exception;
    void ensureDailyTabExists(String date) throws Exception;
    DailyTotals getDailyTotals(String date) throws Exception;
    void addFoodToList(NewFoodListEntry entry) throws Exception;
}
