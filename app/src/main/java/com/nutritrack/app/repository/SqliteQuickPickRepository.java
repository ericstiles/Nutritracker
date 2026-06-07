package com.nutritrack.app.repository;

import com.nutritrack.app.db.MealQuickPickDao;
import com.nutritrack.app.model.MealCategory;

import java.util.List;
import java.util.Map;

public class SqliteQuickPickRepository implements QuickPickRepository {

    private final MealQuickPickDao dao;

    public SqliteQuickPickRepository(MealQuickPickDao dao) {
        this.dao = dao;
    }

    @Override
    public List<String> getQuickPicksForMeal(MealCategory category) {
        return dao.getQuickPicksForMeal(category);
    }

    @Override
    public Map<MealCategory, List<String>> getAllQuickPicks() {
        return dao.getAllQuickPicks();
    }

    @Override
    public void setQuickPick(String foodName, MealCategory category) {
        dao.setQuickPick(foodName, category);
    }

    @Override
    public void removeQuickPick(String foodName, MealCategory category) {
        dao.removeQuickPick(foodName, category);
    }

    @Override
    public void removeAllForFood(String foodName) {
        dao.removeAllForFood(foodName);
    }
}
