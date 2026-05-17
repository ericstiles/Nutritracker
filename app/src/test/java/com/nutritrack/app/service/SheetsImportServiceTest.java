package com.nutritrack.app.service;

import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.NewFoodListEntry;
import com.nutritrack.app.repository.FoodRepository;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SheetsImportServiceTest {

    private FoodRepository sheetsRepo;
    private FoodListDao foodListDao;
    private SheetsImportService service;

    @Before
    public void setUp() {
        sheetsRepo = mock(FoodRepository.class);
        foodListDao = mock(FoodListDao.class);
        service = new SheetsImportService(sheetsRepo, foodListDao);
    }

    @Test
    public void successfulImportWritesAllItemsToFoodListDao() throws Exception {
        List<Food> foods = Arrays.asList(
                new Food("Apple", 118.0, "grams", 95.0, 4.5, 0.5, 4.4, 25.0),
                new Food("Banana", 118.0, "grams", 105.0, 3.5, 1.3, 3.1, 27.0),
                new Food("Carrot", 60.0, "grams", 25.0, 1.0, 0.6, 1.7, 6.0)
        );
        when(sheetsRepo.getFoodList()).thenReturn(foods);
        when(foodListDao.importBatch(anyList())).thenReturn(3);

        int inserted = service.importFoodList();

        assertEquals(3, inserted);
        ArgumentCaptor<List<NewFoodListEntry>> captor = ArgumentCaptor.forClass(List.class);
        verify(foodListDao).importBatch(captor.capture());
        List<NewFoodListEntry> written = captor.getValue();
        assertEquals(3, written.size());
        assertEquals("Apple", written.get(0).getName());
        assertEquals("Banana", written.get(1).getName());
        assertEquals("Carrot", written.get(2).getName());
    }

    @Test
    public void deduplicationSkipsExistingNames() throws Exception {
        List<Food> foods = Arrays.asList(
                new Food("Apple", 118.0, "grams", 95.0, 4.5, 0.5, 4.4, 25.0),
                new Food("Apple", 118.0, "grams", 95.0, 4.5, 0.5, 4.4, 25.0)
        );
        when(sheetsRepo.getFoodList()).thenReturn(foods);
        when(foodListDao.importBatch(anyList())).thenReturn(1); // DAO skips the duplicate

        int inserted = service.importFoodList();

        assertEquals(1, inserted);
        ArgumentCaptor<List<NewFoodListEntry>> captor = ArgumentCaptor.forClass(List.class);
        verify(foodListDao).importBatch(captor.capture());
        assertEquals(2, captor.getValue().size()); // both passed; DAO handles dedup via CONFLICT_IGNORE
    }

    @Test(expected = Exception.class)
    public void networkErrorPropagatesAsException() throws Exception {
        doThrow(new Exception("Network error")).when(sheetsRepo).refreshFoodList();

        service.importFoodList();
    }

    @Test
    public void emptyListResultsInZeroInserts() throws Exception {
        when(sheetsRepo.getFoodList()).thenReturn(Collections.emptyList());
        when(foodListDao.importBatch(anyList())).thenReturn(0);

        int inserted = service.importFoodList();

        assertEquals(0, inserted);
        verify(foodListDao, never()).importBatch(anyList());
    }

    @Test
    public void nutritionFieldsAreMappedFromFoodToEntry() throws Exception {
        Food food = new Food("Apple", 118.0, "grams", 95.0, 4.5, 0.5, 4.4, 25.0, 1.0);
        when(sheetsRepo.getFoodList()).thenReturn(Collections.singletonList(food));
        when(foodListDao.importBatch(anyList())).thenReturn(1);

        service.importFoodList();

        ArgumentCaptor<List<NewFoodListEntry>> captor = ArgumentCaptor.forClass(List.class);
        verify(foodListDao).importBatch(captor.capture());
        NewFoodListEntry entry = captor.getValue().get(0);
        assertEquals("Apple", entry.getName());
        assertEquals(118.0, entry.getServingSize(), 0.001);
        assertEquals("grams", entry.getMeasurement());
        assertEquals(95.0, entry.getCalories(), 0.001);
        assertEquals(0.5, entry.getProtein(), 0.001);
        assertEquals(4.4, entry.getFiber(), 0.001);
        assertEquals(25.0, entry.getNetCarbs(), 0.001);
    }
}
