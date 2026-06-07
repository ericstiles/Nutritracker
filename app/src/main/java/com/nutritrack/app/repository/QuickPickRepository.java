package com.nutritrack.app.repository;

import com.nutritrack.app.model.MealCategory;

import java.util.List;
import java.util.Map;

public interface QuickPickRepository {

    List<String> getQuickPicksForMeal(MealCategory category);

    Map<MealCategory, List<String>> getAllQuickPicks();

    void setQuickPick(String foodName, MealCategory category);

    void removeQuickPick(String foodName, MealCategory category);

    void removeAllForFood(String foodName);
}
