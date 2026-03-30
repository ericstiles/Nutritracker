package com.nutritrack.app.ui;

import android.widget.EditText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.nutritrack.app.R;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;

/**
 * Tests for AddFoodToListActivity:
 * - 016: Numeric fields select all text on focus
 * - 017: Net Carbs auto-calculates from Carbohydrates minus Fiber
 *
 * Requires API 34 or lower emulator (Espresso input injection broken on API 36).
 */
@RunWith(AndroidJUnit4.class)
public class AddFoodToListActivityTest {

    @Rule
    public ActivityScenarioRule<AddFoodToListActivity> activityRule =
            new ActivityScenarioRule<>(AddFoodToListActivity.class);

    @Test
    public void caloriesField_selectsAllTextOnFocus() {
        activityRule.getScenario().onActivity(activity ->
                ((EditText) activity.findViewById(R.id.editCalories)).setText("100"));

        // Defocus by clicking another field
        onView(withId(R.id.editFoodName)).perform(click());

        // Focus the calories field
        onView(withId(R.id.editCalories)).perform(click());

        // Verify entire text is selected
        activityRule.getScenario().onActivity(activity -> {
            EditText field = (EditText) activity.findViewById(R.id.editCalories);
            assertEquals("Selection should start at 0", 0, field.getSelectionStart());
            assertEquals("Selection should cover full text", field.getText().length(), field.getSelectionEnd());
        });
    }

    @Test
    public void servingSizeField_selectsAllTextOnFocus() {
        activityRule.getScenario().onActivity(activity ->
                ((EditText) activity.findViewById(R.id.editServingSize)).setText("1"));

        onView(withId(R.id.editFoodName)).perform(click());
        onView(withId(R.id.editServingSize)).perform(click());

        activityRule.getScenario().onActivity(activity -> {
            EditText field = (EditText) activity.findViewById(R.id.editServingSize);
            assertEquals("Selection should start at 0", 0, field.getSelectionStart());
            assertEquals("Selection should cover full text", field.getText().length(), field.getSelectionEnd());
        });
    }

    // --- 016: Text fields select all on focus ---

    @Test
    public void foodNameField_selectsAllTextOnFocus() {
        activityRule.getScenario().onActivity(activity ->
                ((EditText) activity.findViewById(R.id.editFoodName)).setText("Banana"));

        // Defocus by clicking another field
        onView(withId(R.id.editCalories)).perform(click());

        // Focus the food name field
        onView(withId(R.id.editFoodName)).perform(click());

        activityRule.getScenario().onActivity(activity -> {
            EditText field = (EditText) activity.findViewById(R.id.editFoodName);
            assertEquals("Selection should start at 0", 0, field.getSelectionStart());
            assertEquals("Selection should cover full text", field.getText().length(), field.getSelectionEnd());
        });
    }

    @Test
    public void categoryField_selectsAllTextOnFocus() {
        activityRule.getScenario().onActivity(activity ->
                ((EditText) activity.findViewById(R.id.editCategory)).setText("Fruit"));

        onView(withId(R.id.editCalories)).perform(click());
        onView(withId(R.id.editCategory)).perform(click());

        activityRule.getScenario().onActivity(activity -> {
            EditText field = (EditText) activity.findViewById(R.id.editCategory);
            assertEquals("Selection should start at 0", 0, field.getSelectionStart());
            assertEquals("Selection should cover full text", field.getText().length(), field.getSelectionEnd());
        });
    }

    @Test
    public void measurementField_selectsAllTextOnFocus() {
        activityRule.getScenario().onActivity(activity ->
                ((EditText) activity.findViewById(R.id.editMeasurement)).setText("Medium"));

        onView(withId(R.id.editCalories)).perform(click());
        onView(withId(R.id.editMeasurement)).perform(click());

        activityRule.getScenario().onActivity(activity -> {
            EditText field = (EditText) activity.findViewById(R.id.editMeasurement);
            assertEquals("Selection should start at 0", 0, field.getSelectionStart());
            assertEquals("Selection should cover full text", field.getText().length(), field.getSelectionEnd());
        });
    }

    // --- 017: Net Carbs Auto-Calculate ---

    @Test
    public void netCarbs_calculatesFromCarbsMinusFiber() {
        onView(withId(R.id.editCarbohydrates)).perform(replaceText("27"));
        onView(withId(R.id.editFiber)).perform(replaceText("3"));

        onView(withId(R.id.editNetCarbs)).check(matches(withText("24")));
    }

    @Test
    public void netCarbs_recalculatesWhenFiberChanges() {
        onView(withId(R.id.editCarbohydrates)).perform(replaceText("27"));
        onView(withId(R.id.editFiber)).perform(replaceText("3"));
        onView(withId(R.id.editFiber)).perform(replaceText("7"));

        onView(withId(R.id.editNetCarbs)).check(matches(withText("20")));
    }

    @Test
    public void netCarbs_floorsAtZeroWhenFiberExceedsCarbs() {
        onView(withId(R.id.editCarbohydrates)).perform(replaceText("5"));
        onView(withId(R.id.editFiber)).perform(replaceText("10"));

        onView(withId(R.id.editNetCarbs)).check(matches(withText("0")));
    }

    @Test
    public void netCarbs_recalculatesWhenCarbsChanges() {
        // Set fiber first, then change carbs — scenario 3
        onView(withId(R.id.editFiber)).perform(replaceText("3"));
        onView(withId(R.id.editCarbohydrates)).perform(replaceText("27"));

        onView(withId(R.id.editNetCarbs)).check(matches(withText("24")));
    }

    @Test
    public void netCarbs_unchangedWhenFiberIsEmpty() {
        // Fiber field defaults to "0" in the layout; clear it to empty first.
        // Only carbs entered — fiber empty — Net Carbs must not change (scenario 6 / FR-004)
        onView(withId(R.id.editFiber)).perform(replaceText(""));
        onView(withId(R.id.editNetCarbs)).perform(replaceText("5"));
        onView(withId(R.id.editCarbohydrates)).perform(replaceText("27"));

        onView(withId(R.id.editNetCarbs)).check(matches(withText("5")));
    }

    @Test
    public void netCarbs_calculatesCorrectlyWithDecimals() {
        onView(withId(R.id.editCarbohydrates)).perform(replaceText("27.5"));
        onView(withId(R.id.editFiber)).perform(replaceText("3.2"));

        onView(withId(R.id.editNetCarbs)).check(matches(withText("24.3")));
    }

    @Test
    public void netCarbs_manualOverridePreservedUntilNextCarbsChange() {
        // Auto-calculate: 27 - 3 = 24
        onView(withId(R.id.editCarbohydrates)).perform(replaceText("27"));
        onView(withId(R.id.editFiber)).perform(replaceText("3"));

        // User manually overrides Net Carbs
        onView(withId(R.id.editNetCarbs)).perform(replaceText("20"));

        // Override should be preserved (no Carbs/Fiber change has occurred since)
        onView(withId(R.id.editNetCarbs)).check(matches(withText("20")));
    }
}
