package com.nutritrack.app.repository;

import com.nutritrack.app.model.Food;

import java.util.List;

public interface FoodRepository {
    List<Food> getFoodList();
    void refreshFoodList() throws Exception;
}
