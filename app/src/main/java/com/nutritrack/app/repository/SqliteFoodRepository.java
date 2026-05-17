package com.nutritrack.app.repository;

import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.Food;

import java.util.List;

public class SqliteFoodRepository implements FoodRepository {

    private final FoodListDao dao;

    public SqliteFoodRepository(FoodListDao dao) {
        this.dao = dao;
    }

    @Override
    public List<Food> getFoodList() {
        return dao.getAll();
    }

    @Override
    public void refreshFoodList() {
        // no-op: SQLite is the source of truth; import is explicit user action
    }
}
