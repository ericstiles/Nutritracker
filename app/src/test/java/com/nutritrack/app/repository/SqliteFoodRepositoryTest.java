package com.nutritrack.app.repository;

import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.db.MigrationRegistry;
import com.nutritrack.app.db.MigrationRunner;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.NewFoodListEntry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class SqliteFoodRepositoryTest {

    private SQLiteDatabase db;
    private SqliteFoodRepository repo;
    private FoodListDao dao;

    @Before
    public void setUp() {
        db = SQLiteDatabase.create(null);
        new MigrationRunner(MigrationRegistry.getMigrations()).runMigrations(db);
        dao = new FoodListDao(db);
        repo = new SqliteFoodRepository(dao);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void getFoodListReturnsAllFoodsFromDatabase() {
        dao.insert(buildEntry("Apple"));
        dao.insert(buildEntry("Banana"));
        List<Food> foods = repo.getFoodList();
        assertEquals(2, foods.size());
    }

    @Test
    public void getFoodListReturnsEmptyWhenDatabaseEmpty() {
        List<Food> foods = repo.getFoodList();
        assertTrue(foods.isEmpty());
    }

    @Test
    public void getFoodListPreservesNutritionValues() {
        dao.insert(buildEntry("Apple"));
        Food food = repo.getFoodList().get(0);
        assertEquals(95.0, food.getCalories(), 0.001);
    }

    @Test
    public void refreshFoodListIsNoOp() throws Exception {
        dao.insert(buildEntry("Apple"));
        repo.refreshFoodList();
        assertEquals(1, repo.getFoodList().size());
    }

    private NewFoodListEntry buildEntry(String name) {
        return new NewFoodListEntry(
                name, "Fruit", 118.0, "grams",
                95.0, 0.5, 0.3, 0.1, 25.0, 25.0, 4.4, 10.0,
                0.0, 1.0, 200.0);
    }
}
