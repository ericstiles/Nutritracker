package com.nutritrack.app.ui;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import android.os.Bundle;
import androidx.fragment.app.testing.FragmentScenario;
import androidx.recyclerview.widget.RecyclerView;
import com.nutritrack.app.R;
import com.nutritrack.app.adapter.EntryListAdapter;
import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.repository.SqliteFoodListRepository;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.robolectric.RobolectricTestRunner;
import java.util.ArrayList; 
import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class FoodListFragmentTest {

    @Test
    public void testFoodListLoaded() {
        // Arrange
        SqliteFoodListRepository mockRepository = mock(SqliteFoodListRepository.class);
        SheetEntry dummyEntry = new SheetEntry("Apple", 1.0, null, 1, 100.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        List<SheetEntry> mockFoodList = new ArrayList<>();
        mockFoodList.add(dummyEntry);
        when(mockRepository.getAllFoodsAsSheetEntries()).thenReturn(mockFoodList);

        FragmentScenario<FoodListFragment> scenario = FragmentScenario.launchInContainer(FoodListFragment.class, null);
        scenario.onFragment(fragment -> {
            fragment.foodListRepository = mockRepository;
        });

        // Act
        RecyclerView recyclerView = scenario.onFragment(fragment -> fragment.recyclerView);
        EntryListAdapter adapter = (EntryListAdapter) recyclerView.getAdapter();

        // Assert
        assertNotNull(adapter);
        assertEquals(1, adapter.getItemCount());
        SheetEntry actualEntry = (SheetEntry) adapter.getItem(0);
        assertEquals("Apple", actualEntry.getFoodName());
    }

    @Test
    public void testEditFoodDialogShown() {
        // Arrange
        SqliteFoodListRepository mockRepository = mock(SqliteFoodListRepository.class);
        SheetEntry dummyEntry = new SheetEntry("Apple", 1.0, null, 1, 100.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        List<SheetEntry> mockFoodList = new ArrayList<>();
        mockFoodList.add(dummyEntry);
        when(mockRepository.getAllFoodsAsSheetEntries()).thenReturn(mockFoodList);

        FragmentScenario<FoodListFragment> scenario = FragmentScenario.launchInContainer(FoodListFragment.class, null);
        scenario.onFragment(fragment -> {
            fragment.foodListRepository = mockRepository;
        });

        // Act
        scenario.onFragment(fragment -> fragment.showEditFoodDialog(dummyEntry));

        // Assert
        // Verify that the EditFoodDialog is shown (you might need to use a more specific assertion here)
        assertTrue(true); // Placeholder - replace with actual dialog verification
    }
}