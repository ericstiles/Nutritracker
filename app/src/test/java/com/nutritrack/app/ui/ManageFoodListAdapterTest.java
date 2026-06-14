package com.nutritrack.app.ui;

import com.nutritrack.app.model.Food;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class ManageFoodListAdapterTest {

    private ManageFoodListActivity.FoodListManageAdapter adapter;

    private static Food food(String name) {
        return new Food(name, 100.0, "g", 100, 50, 10, 5, 10, 1.0);
    }

    private static Food recipe(String name) {
        return new Food(name, 100.0, "g", 200, 80, 15, 3, 12, 2.0, true);
    }

    @Before
    public void setUp() {
        List<Food> foods = Arrays.asList(
                food("Banana"),
                food("Chicken Breast"),
                recipe("Banana Bread"),
                food("Apple")
        );
        adapter = new ManageFoodListActivity.FoodListManageAdapter(foods);
    }

    @Test
    public void filter_returnsAllItemsWhenQueryIsEmpty() {
        adapter.filter("");
        assertEquals(4, adapter.getItemCount());
    }

    @Test
    public void filter_returnsMatchingItemsCaseInsensitive() {
        boolean empty = adapter.filter("BANANA");
        assertFalse(empty);
        assertEquals(2, adapter.getItemCount());
    }

    @Test
    public void filter_returnsEmptyWhenNoMatch() {
        boolean empty = adapter.filter("xyz");
        assertTrue(empty);
        assertEquals(0, adapter.getItemCount());
    }

    @Test
    public void filter_treatsWhitespaceOnlyAsEmpty() {
        adapter.filter("   ");
        assertEquals(4, adapter.getItemCount());
    }

    @Test
    public void filter_returnMatchingItemsCaseInsensitive() {
        boolean empty = adapter.filter("CHICKEN");
        assertFalse(empty);
        assertEquals(1, adapter.getItemCount());
        assertEquals("Chicken Breast", adapter.getItem(0).getName());
    }

    @Test
    public void filter_preservesRecipeFlag() {
        adapter.filter("banana");
        assertEquals(2, adapter.getItemCount());
        boolean foundRecipe = false;
        for (int i = 0; i < adapter.getItemCount(); i++) {
            if (adapter.getItem(i).isRecipe()) {
                foundRecipe = true;
                break;
            }
        }
        assertTrue("Recipe item should appear in filtered results", foundRecipe);
    }
}
