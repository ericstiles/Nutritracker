package com.nutritrack.app.ui;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.nutritrack.app.R;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.util.FoodListCache;

import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.hamcrest.Matchers.not;

@RunWith(AndroidJUnit4.class)
public class MainActivityTest {

    private static final List<Food> TEST_FOODS = Arrays.asList(
            new Food("Egg - Medium", 1.0, "Whole", 80, 50, 6, 0, 1),
            new Food("Banana", 1.0, "Medium", 105, 3, 1.3, 3.1, 27),
            new Food("Chicken Breast", 4.0, "oz", 187, 36, 35, 0, 0)
    );

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        // Seed foods into SQLite — SqliteFoodRepository reads from here, not FoodListCache
        SQLiteDatabase db = DatabaseProvider.getDatabase(context);
        db.execSQL("INSERT OR IGNORE INTO food_list (name, category, serving_size, default_servings, measurement, calories, fat_calories, protein, total_fat, sat_fat, net_carbs, carbohydrates, fiber, sugar, cholesterol, sodium, potassium) VALUES ('Egg - Medium', 'General', 1.0, 1.0, 'Whole', 80, 50, 6, 5.56, 0, 1, 0, 0, 0, 0, 0, 0)");
        db.execSQL("INSERT OR IGNORE INTO food_list (name, category, serving_size, default_servings, measurement, calories, fat_calories, protein, total_fat, sat_fat, net_carbs, carbohydrates, fiber, sugar, cholesterol, sodium, potassium) VALUES ('Banana', 'General', 1.0, 1.0, 'Medium', 105, 3, 1.3, 0.33, 0, 27, 0, 3.1, 0, 0, 0, 0)");
        db.execSQL("INSERT OR IGNORE INTO food_list (name, category, serving_size, default_servings, measurement, calories, fat_calories, protein, total_fat, sat_fat, net_carbs, carbohydrates, fiber, sugar, cholesterol, sodium, potassium) VALUES ('Chicken Breast', 'General', 4.0, 4.0, 'oz', 187, 36, 35, 4.0, 0, 0, 0, 0, 0, 0, 0, 0)");
        // Also seed FoodListCache as a fallback for legacy code paths
        FoodListCache.save(context, TEST_FOODS);
        // Set a non-null stub credential to bypass the null guard in MainActivity.onCreate
        MainActivity.sharedCredential = GoogleAccountCredential.usingOAuth2(
                context, Collections.singleton(SheetsScopes.SPREADSHEETS));
    }

    @After
    public void tearDown() {
        Context context = ApplicationProvider.getApplicationContext();
        DatabaseProvider.getDatabase(context).execSQL(
                "DELETE FROM food_list WHERE name IN ('Egg - Medium', 'Banana', 'Chicken Breast')");
        MainActivity.sharedCredential = null;
        FoodListCache.clear(context);
    }

    @Ignore("Requires Google Sign-In: MainActivity redirects to sign-in screen leaving no activity for Espresso")
    @Test
    public void searchField_isDisplayed() {
        onView(withId(R.id.editSearch))
                .check(matches(isDisplayed()));
    }

    @Ignore("Requires Google Sign-In: MainActivity redirects to sign-in screen leaving no activity for Espresso")
    @Test
    public void typingInSearch_filtersResults() {
        onView(withId(R.id.editSearch))
                .perform(typeText("egg"));

        onView(withId(R.id.recyclerFoods))
                .check(matches(isDisplayed()));
    }

    // --- Food search with pre-seeded cache ---

    @Test
    public void typingInSearch_showsMatchingResults() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.editSearch)).perform(typeText("egg"));

            onView(withId(R.id.textNoResults)).check(matches(not(isDisplayed())));
            onView(withId(R.id.recyclerFoods)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void typingNonMatchingQuery_showsNoResultsMessage() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.editSearch)).perform(typeText("zzznomatch"));

            onView(withId(R.id.textNoResults)).check(matches(isDisplayed()));
        }
    }

    // --- Race condition: updateFoods must preserve active filter ---

    @Test
    public void updateFoodsAfterTyping_preservesFilteredResults() {
        // Simulates the race condition:
        // 1. User types before the background food list load finishes
        // 2. updateFoods() is then called — must NOT clear the current filter
        List<Food> lateLoadedFoods = Arrays.asList(
                new Food("Egg - Medium", 1.0, "Whole", 80, 50, 6, 0, 1),
                new Food("Avocado", 1.0, "Whole", 240, 200, 3, 10, 12)
        );

        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.editSearch)).perform(typeText("egg"));

            // Simulate background load completing after the user has already typed
            scenario.onActivity(activity ->
                    activity.adapter.updateFoods(lateLoadedFoods));

            // Results must still be visible — the filter should be preserved
            onView(withId(R.id.textNoResults)).check(matches(not(isDisplayed())));
            onView(withId(R.id.recyclerFoods)).check(matches(isDisplayed()));
        }
    }
}
