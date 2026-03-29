package com.nutritrack.app.ui;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.matcher.ViewMatchers;

import com.nutritrack.app.R;

import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

@RunWith(AndroidJUnit4.class)
public class MainActivityTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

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
}
