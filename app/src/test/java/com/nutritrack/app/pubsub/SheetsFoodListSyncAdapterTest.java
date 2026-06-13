package com.nutritrack.app.pubsub;

import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.repository.SheetsFoodRepository;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(RobolectricTestRunner.class)
public class SheetsFoodListSyncAdapterTest {

    @Mock SheetsFoodRepository sheetsRepo;
    @Mock FoodListDao dao;

    private SheetsFoodListSyncAdapter adapter;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        adapter = new SheetsFoodListSyncAdapter(sheetsRepo, dao);
    }

    @Test
    public void syncFoodList_replacesLocalDaoWithSheetsData() throws Exception {
        List<Food> foods = Arrays.asList(
                new Food("Apple", 1.0, "unit", 95.0, 0.0, 0.0, 4.0, 25.0),
                new Food("Banana", 1.0, "unit", 105.0, 0.0, 1.0, 3.0, 27.0),
                new Food("Cherry", 1.0, "cup", 50.0, 0.0, 1.0, 1.0, 12.0));
        when(sheetsRepo.getFoodList()).thenReturn(foods);

        adapter.syncFoodList();

        verify(dao).replaceAllNonRecipeFoods(eq(foods));
    }

    @Test
    public void syncFoodList_updatesNoFoodsFromEmptySheets() throws Exception {
        when(sheetsRepo.getFoodList()).thenReturn(Collections.emptyList());

        adapter.syncFoodList();

        verify(dao).replaceAllNonRecipeFoods(eq(Collections.emptyList()));
    }

    @Test
    public void syncFoodList_swallowsExceptionAndLogs() {
        when(sheetsRepo.getFoodList()).thenThrow(new RuntimeException("network error"));

        adapter.syncFoodList();
    }
}
