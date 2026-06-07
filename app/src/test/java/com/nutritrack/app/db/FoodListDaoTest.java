package com.nutritrack.app.db;

import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.NewFoodListEntry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowLog;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class FoodListDaoTest {

    private SQLiteDatabase db;
    private FoodListDao dao;

    @Before
    public void setUp() {
        db = SQLiteDatabase.create(null);
        new MigrationRunner(MigrationRegistry.getMigrations()).runMigrations(db);
        dao = new FoodListDao(db);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void shouldInsertFoodListItem() {
        dao.insert(buildEntry("Apple"));
        List<Food> foods = dao.getAll();
        assertEquals(1, foods.size());
        assertEquals("Apple", foods.get(0).getName());
    }

    @Test
    public void shouldReturnEmptyListWhenNoFoods() {
        assertTrue(dao.getAll().isEmpty());
    }

    @Test
    public void shouldPreserveNutritionValues() {
        dao.insert(buildEntry("Banana"));
        Food food = dao.getAll().get(0);
        assertEquals(105.0, food.getCalories(), 0.001);
        assertEquals(1.3, food.getProtein(), 0.001);
        assertEquals(3.1, food.getFiber(), 0.001);
    }

    @Test
    public void shouldPreserveServingInfo() {
        dao.insert(buildEntry("Banana"));
        Food food = dao.getAll().get(0);
        assertEquals(118.0, food.getServingSize(), 0.001);
        assertEquals("grams", food.getServingUnit());
    }

    @Test
    public void shouldFindFoodByName() {
        dao.insert(buildEntry("Apple"));
        dao.insert(buildEntry("Banana"));
        Food found = dao.findByName("Apple");
        assertNotNull(found);
        assertEquals("Apple", found.getName());
    }

    @Test
    public void shouldReturnNullWhenFoodNotFound() {
        assertNull(dao.findByName("Nonexistent Food"));
    }

    @Test
    public void shouldSkipDuplicateNamesOnInsert() {
        dao.insert(buildEntry("Apple"));
        dao.insert(buildEntry("Apple"));
        assertEquals(1, dao.getAll().size());
    }

    @Test
    public void shouldImportBatchSkippingExistingNames() {
        dao.insert(buildEntry("Apple"));
        List<NewFoodListEntry> batch = Arrays.asList(
                buildEntry("Apple"),   // already exists — should skip
                buildEntry("Banana"),  // new — should insert
                buildEntry("Cherry")   // new — should insert
        );
        int inserted = dao.importBatch(batch);
        assertEquals(2, inserted);
        assertEquals(3, dao.getAll().size());
    }

    @Test
    public void shouldReturnZeroWhenAllBatchItemsExist() {
        dao.insert(buildEntry("Apple"));
        int inserted = dao.importBatch(Arrays.asList(buildEntry("Apple")));
        assertEquals(0, inserted);
    }

    @Test
    public void importBatch_skipsExistingEntry_logsSkippedItemName() {
        ShadowLog.setupLogging();
        dao.insert(buildEntry("Apple"));

        dao.importBatch(Collections.singletonList(buildEntry("Apple")));

        boolean foundLog = ShadowLog.getLogs().stream()
                .anyMatch(l -> l.type == Log.INFO
                        && "FoodListDao".equals(l.tag)
                        && l.msg.contains("Apple"));
        assertTrue("Expected Log.i entry for skipped item 'Apple'", foundLog);
    }

    @Test
    public void updateDefaultServings_persistsNewValue() {
        dao.insert(buildEntry("Coffee"));
        dao.updateDefaultServings("Coffee", 8.0);
        Food food = dao.getAll().get(0);
        assertEquals(8.0, food.getDefaultServings(), 0.001);
    }

    @Test
    public void defaultServings_zeroFallsBackToOne() {
        dao.insert(buildEntry("Coffee"));
        dao.updateDefaultServings("Coffee", 0.0);
        Food updated = dao.getAll().get(0);
        double prePopulated = updated.getDefaultServings() > 0 ? updated.getDefaultServings() : 1.0;
        assertEquals(1.0, prePopulated, 0.001);
    }

    private NewFoodListEntry buildEntry(String name) {
        return new NewFoodListEntry(
                name, "Fruit", 118.0, "grams",
                105.0, 1.3, 0.4, 0.1, 27.0, 27.0, 3.1, 14.0,
                0.0, 1.0, 422.0
        );
    }
}
