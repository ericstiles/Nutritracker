package com.nutritrack.app.repository;

import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.Food;

import java.util.List;

public class SqliteFoodRepository implements FoodRepository {

    private final FoodListDao dao;
    private final boolean nonRecipeOnly;

    public SqliteFoodRepository(FoodListDao dao) {
        this(dao, false);
    }

    public SqliteFoodRepository(FoodListDao dao, boolean nonRecipeOnly) {
        this.dao = dao;
        this.nonRecipeOnly = nonRecipeOnly;
    }

    @Override
    public List<Food> getFoodList() {
        return nonRecipeOnly ? dao.getNonRecipeFoods() : dao.getAll();
    }

    @Override
    public void refreshFoodList() {
        // no-op: SQLite is the source of truth; import is explicit user action
    }
}
