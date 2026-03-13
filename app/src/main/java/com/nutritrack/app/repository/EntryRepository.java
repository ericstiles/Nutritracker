package com.nutritrack.app.repository;

import com.nutritrack.app.model.FoodEntry;

public interface EntryRepository {
    void insertEntry(FoodEntry entry) throws Exception;
    void ensureDailyTabExists(String date) throws Exception;
}
