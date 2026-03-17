package com.nutritrack.app.ui;

import android.app.Activity;
import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.core.app.ActivityScenario;

import com.nutritrack.app.R;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

/**
 * Tests that verify no activity layout overflows the visible screen.
 *
 * For activities that can launch without auth, we launch them directly and
 * measure the live view hierarchy. For activities that require sign-in (and
 * call finish() without it), we inflate the layout XML against a host activity
 * and measure the inflated content.
 */
@RunWith(AndroidJUnit4.class)
public class LayoutOverflowTest {

    /**
     * Dashboard has no ScrollView — verify all content fits on screen.
     */
    @Test
    public void dashboardContentShouldFitOnScreen() {
        try (ActivityScenario<DashboardActivity> scenario =
                     ActivityScenario.launch(DashboardActivity.class)) {
            scenario.onActivity(activity -> assertContentFitsOrScrolls(activity, "Dashboard"));
        }
    }

    /**
     * Search screen requires auth — inflate layout and verify it fits or scrolls.
     */
    @Test
    public void searchScreenContentShouldFitOnScreen() {
        try (ActivityScenario<SettingsActivity> scenario =
                     ActivityScenario.launch(SettingsActivity.class)) {
            scenario.onActivity(activity ->
                    assertInflatedLayoutFitsOrScrolls(activity, R.layout.activity_main, "Search"));
        }
    }

    /**
     * Food detail screen requires auth — inflate layout and verify ScrollView is present.
     */
    @Test
    public void foodDetailScreenShouldBeScrollable() {
        try (ActivityScenario<SettingsActivity> scenario =
                     ActivityScenario.launch(SettingsActivity.class)) {
            scenario.onActivity(activity -> {
                View inflated = LayoutInflater.from(activity)
                        .inflate(R.layout.activity_food_detail, null);
                assertTrue("FoodDetailActivity layout should contain a ScrollView for overflow content",
                        containsScrollableView(inflated));
            });
        }
    }

    /**
     * Add Food to List screen requires auth — inflate layout and verify ScrollView is present.
     */
    @Test
    public void addFoodToListScreenShouldBeScrollable() {
        try (ActivityScenario<SettingsActivity> scenario =
                     ActivityScenario.launch(SettingsActivity.class)) {
            scenario.onActivity(activity -> {
                View inflated = LayoutInflater.from(activity)
                        .inflate(R.layout.activity_add_food_to_list, null);
                assertTrue("AddFoodToListActivity layout should contain a ScrollView for overflow content",
                        containsScrollableView(inflated));
            });
        }
    }

    /**
     * Settings screen — verify content fits or scrolls.
     */
    @Test
    public void settingsScreenContentShouldFitOnScreen() {
        try (ActivityScenario<SettingsActivity> scenario =
                     ActivityScenario.launch(SettingsActivity.class)) {
            scenario.onActivity(activity -> assertContentFitsOrScrolls(activity, "Settings"));
        }
    }

    /**
     * Asserts that the activity's live content either fits within the visible window
     * or is wrapped in a scrollable container.
     */
    private void assertContentFitsOrScrolls(Activity activity, String screenName) {
        View contentView = activity.findViewById(android.R.id.content);
        assertNotNull(screenName + ": content view should exist", contentView);

        if (containsScrollableView(contentView)) {
            return;
        }

        Rect windowRect = new Rect();
        activity.getWindow().getDecorView().getWindowVisibleDisplayFrame(windowRect);
        int visibleHeight = windowRect.height();

        View rootLayout = ((ViewGroup) contentView).getChildAt(0);
        assertNotNull(screenName + ": root layout should exist", rootLayout);

        rootLayout.measure(
                View.MeasureSpec.makeMeasureSpec(windowRect.width(), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        );
        int contentHeight = rootLayout.getMeasuredHeight();

        assertTrue(
                String.format(
                        "%s screen content (%dpx) exceeds visible area (%dpx) by %dpx " +
                                "and has no ScrollView — bottom content will be clipped",
                        screenName, contentHeight, visibleHeight,
                        contentHeight - visibleHeight),
                contentHeight <= visibleHeight
        );
    }

    /**
     * Inflates a layout XML and asserts it either fits on screen or has a ScrollView.
     * Used for activities that require auth and can't be launched directly.
     */
    private void assertInflatedLayoutFitsOrScrolls(Activity host, int layoutResId, String screenName) {
        View inflated = LayoutInflater.from(host).inflate(layoutResId, null);

        if (containsScrollableView(inflated)) {
            return;
        }

        Rect windowRect = new Rect();
        host.getWindow().getDecorView().getWindowVisibleDisplayFrame(windowRect);
        int visibleHeight = windowRect.height();

        inflated.measure(
                View.MeasureSpec.makeMeasureSpec(windowRect.width(), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        );
        int contentHeight = inflated.getMeasuredHeight();

        assertTrue(
                String.format(
                        "%s screen content (%dpx) exceeds visible area (%dpx) by %dpx " +
                                "and has no ScrollView — bottom content will be clipped",
                        screenName, contentHeight, visibleHeight,
                        contentHeight - visibleHeight),
                contentHeight <= visibleHeight
        );
    }

    /**
     * Recursively checks if a view hierarchy contains a vertical ScrollView
     * or NestedScrollView.
     */
    private boolean containsScrollableView(View view) {
        if (view instanceof android.widget.ScrollView
                || view instanceof androidx.core.widget.NestedScrollView) {
            return true;
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (containsScrollableView(group.getChildAt(i))) {
                    return true;
                }
            }
        }
        return false;
    }
}
