package com.nutritrack.app.repository;

import com.nutritrack.app.db.FoodEntryDao;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.NewFoodListEntry;
import com.nutritrack.app.model.SheetEntry;

import java.util.List;

public class SqliteEntryRepository implements EntryRepository {

    private final FoodEntryDao entryDao;
    private final FoodListDao foodListDao;

    public SqliteEntryRepository(FoodEntryDao entryDao, FoodListDao foodListDao) {
        this.entryDao = entryDao;
        this.foodListDao = foodListDao;
    }

    @Override
    public void insertEntry(FoodEntry entry, String tabName) {
        entryDao.insert(tabName, entry.getFoodName(), entry.getActualServings(), entry.getMealCategory(),
                entry.getCaloriesPerServing(), entry.getFatCaloriesPerServing(), entry.getProteinPerServing(),
                entry.getTotalFatPerServing(), entry.getSatFatPerServing(), entry.getCarbohydratesPerServing(),
                entry.getNetCarbsPerServing(), entry.getFiberPerServing(), entry.getSugarPerServing(),
                entry.getCholesterolPerServing(), entry.getSodiumPerServing(), entry.getPotassiumPerServing());
    }

    @Override
    public void ensureDailyTabExists(String date) {
        // no-op: SQLite does not use tabs
    }

    @Override
    public DailyTotals getDailyTotals(String date) {
        return entryDao.getDailyTotals(date);
    }

    @Override
    public void addFoodToList(NewFoodListEntry entry) {
        foodListDao.insert(entry);
    }

    @Override
    public List<SheetEntry> getEntries(String date) {
        return entryDao.getByDate(date);
    }

    @Override
    public void updateEntry(String date, SheetEntry oldEntry, double newServings, MealCategory newMeal) {
        entryDao.update(oldEntry.getRowIndex(), newServings, newMeal);
    }

    @Override
    public void deleteEntry(String date, SheetEntry entry) {
        entryDao.delete(entry.getRowIndex());
    }

    public void replaceAllEntriesForDate(String date, List<FoodEntry> entries) {
        entryDao.replaceAll(date, entries);
    }

    @Override
    public List<DailyTotals> getWeeklyTotals(String endDate) {
        return entryDao.getWeeklyTotals(endDate);
    }
}
