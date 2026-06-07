package com.nutritrack.app.db;

import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.model.MealCategory;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class MealQuickPickDaoTest {

    private SQLiteDatabase db;
    private MealQuickPickDao dao;

    @Before
    public void setUp() {
        db = SQLiteDatabase.create(null);
        new MigrationRunner(MigrationRegistry.getMigrations()).runMigrations(db);
        dao = new MealQuickPickDao(db);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void setQuickPick_insertsRow() {
        dao.setQuickPick("Coffee", MealCategory.BREAKFAST);
        List<String> picks = dao.getQuickPicksForMeal(MealCategory.BREAKFAST);
        assertEquals(1, picks.size());
        assertEquals("Coffee", picks.get(0));
    }

    @Test
    public void setQuickPick_isIdempotent() {
        dao.setQuickPick("Coffee", MealCategory.BREAKFAST);
        dao.setQuickPick("Coffee", MealCategory.BREAKFAST);
        List<String> picks = dao.getQuickPicksForMeal(MealCategory.BREAKFAST);
        assertEquals(1, picks.size());
    }

    @Test
    public void getQuickPicksForMeal_returnsOnlyThatMealsItems() {
        dao.setQuickPick("Coffee", MealCategory.BREAKFAST);
        dao.setQuickPick("Oatmeal", MealCategory.BREAKFAST);
        dao.setQuickPick("Salad", MealCategory.LUNCH);

        List<String> breakfast = dao.getQuickPicksForMeal(MealCategory.BREAKFAST);
        assertEquals(2, breakfast.size());
        assertTrue(breakfast.contains("Coffee"));
        assertTrue(breakfast.contains("Oatmeal"));

        List<String> lunch = dao.getQuickPicksForMeal(MealCategory.LUNCH);
        assertEquals(1, lunch.size());
        assertEquals("Salad", lunch.get(0));
    }

    @Test
    public void removeQuickPick_removesSpecificRow() {
        dao.setQuickPick("Coffee", MealCategory.BREAKFAST);
        dao.removeQuickPick("Coffee", MealCategory.BREAKFAST);
        assertTrue(dao.getQuickPicksForMeal(MealCategory.BREAKFAST).isEmpty());
    }

    @Test
    public void removeAllForFood_clearsAllMealSlots() {
        dao.setQuickPick("Coffee", MealCategory.BREAKFAST);
        dao.setQuickPick("Coffee", MealCategory.SNACK_1);
        dao.removeAllForFood("Coffee");
        assertTrue(dao.getQuickPicksForMeal(MealCategory.BREAKFAST).isEmpty());
        assertTrue(dao.getQuickPicksForMeal(MealCategory.SNACK_1).isEmpty());
    }

    @Test
    public void getAllQuickPicks_groupsByMeal() {
        dao.setQuickPick("Coffee", MealCategory.BREAKFAST);
        dao.setQuickPick("Almonds", MealCategory.SNACK_1);
        dao.setQuickPick("Salad", MealCategory.LUNCH);

        Map<MealCategory, List<String>> all = dao.getAllQuickPicks();
        assertTrue(all.containsKey(MealCategory.BREAKFAST));
        assertTrue(all.containsKey(MealCategory.SNACK_1));
        assertTrue(all.containsKey(MealCategory.LUNCH));
        assertEquals(1, all.get(MealCategory.BREAKFAST).size());
        assertEquals("Coffee", all.get(MealCategory.BREAKFAST).get(0));
    }

    @Test
    public void emptyMeal_returnsEmptyList() {
        assertTrue(dao.getQuickPicksForMeal(MealCategory.DINNER).isEmpty());
    }
}
