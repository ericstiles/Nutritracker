package com.nutritrack.app.pubsub;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.repository.SheetsEntryRepository;
import com.nutritrack.app.repository.SqliteEntryRepository;
import com.nutritrack.app.ui.MainActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SheetsMealSyncAdapterTest {

    @Mock
    private SheetsEntryRepository mockSheetsRepo;

    @Mock
    private SqliteEntryRepository mockSqliteRepo;

    @Mock
    private FoodListDao mockFoodListDao;

    @Mock
    private GoogleAccountCredential mockCredential;

    private SheetsMealSyncAdapter adapter;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        adapter = new SheetsMealSyncAdapter(mockSheetsRepo, mockSqliteRepo, mockFoodListDao);
    }

    @After
    public void tearDown() {
        MainActivity.sharedCredential = null;
    }

    @Test
    public void syncForDate_returnsImmediately_whenCredentialNull() throws Exception {
        MainActivity.sharedCredential = null;

        adapter.syncForDate("2026-06-12");

        verify(mockSheetsRepo, never()).getEntries(anyString());
    }

    @Test
    public void syncForDate_convertsDateFormat_juneTwelfth() throws Exception {
        MainActivity.sharedCredential = mockCredential;
        when(mockSheetsRepo.getEntries("6/12")).thenReturn(Collections.emptyList());

        adapter.syncForDate("2026-06-12");

        verify(mockSheetsRepo).getEntries("6/12");
    }

    @Test
    public void syncForDate_convertsDateFormat_dropsLeadingZeroMonthAndDay() throws Exception {
        MainActivity.sharedCredential = mockCredential;
        when(mockSheetsRepo.getEntries("1/5")).thenReturn(Collections.emptyList());

        adapter.syncForDate("2026-01-05");

        verify(mockSheetsRepo).getEntries("1/5");
    }

    @Test
    @SuppressWarnings("unchecked")
    public void syncForDate_replacesLocalEntries_withFetchedEntries() throws Exception {
        MainActivity.sharedCredential = mockCredential;
        List<SheetEntry> fetched = Arrays.asList(
                new SheetEntry("Chicken", 1.5, MealCategory.DINNER, 0),
                new SheetEntry("Rice", 2.0, MealCategory.DINNER, 1)
        );
        when(mockSheetsRepo.getEntries("6/12")).thenReturn(fetched);

        adapter.syncForDate("2026-06-12");

        ArgumentCaptor<List> captor = ArgumentCaptor.forClass(List.class);
        verify(mockSqliteRepo).replaceAllEntriesForDate(eq("2026-06-12"), captor.capture());
        List<FoodEntry> written = captor.getValue();
        assertEquals(2, written.size());
        assertEquals("Chicken", written.get(0).getFoodName());
        assertEquals(1.5, written.get(0).getActualServings(), 0.001);
        assertEquals(MealCategory.DINNER, written.get(0).getMealCategory());
    }

    @Test
    public void syncForDate_logsWarningAndDoesNotCrash_whenFetchThrows() throws Exception {
        MainActivity.sharedCredential = mockCredential;
        when(mockSheetsRepo.getEntries(anyString())).thenThrow(new Exception("network error"));

        adapter.syncForDate("2026-06-12");

        verify(mockSqliteRepo, never()).replaceAllEntriesForDate(anyString(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void syncForDate_convertsSnapshotTotalsToPerServingValues() throws Exception {
        MainActivity.sharedCredential = mockCredential;
        // Totals for 2.0 servings of Banana — per-serving values per insertEntry_buildsLiteralNutritionRowValuesForBThroughO
        SheetEntry entry = new SheetEntry("Banana", 2.0, MealCategory.BREAKFAST, 0,
                210.0, 7.2, 2.6, 0.8, 0.2, 54.0, 48.0, 6.2, 28.0, 0.0, 2.0, 844.0);
        when(mockSheetsRepo.getEntries("6/12")).thenReturn(Collections.singletonList(entry));

        adapter.syncForDate("2026-06-12");

        ArgumentCaptor<List> captor = ArgumentCaptor.forClass(List.class);
        verify(mockSqliteRepo).replaceAllEntriesForDate(eq("2026-06-12"), captor.capture());
        FoodEntry foodEntry = (FoodEntry) captor.getValue().get(0);
        assertEquals(105.0, foodEntry.getCaloriesPerServing(), 0.001);
        assertEquals(3.6, foodEntry.getFatCaloriesPerServing(), 0.001);
        assertEquals(1.3, foodEntry.getProteinPerServing(), 0.001);
        assertEquals(0.4, foodEntry.getTotalFatPerServing(), 0.001);
        assertEquals(0.1, foodEntry.getSatFatPerServing(), 0.001);
        assertEquals(27.0, foodEntry.getCarbohydratesPerServing(), 0.001);
        assertEquals(24.0, foodEntry.getNetCarbsPerServing(), 0.001);
        assertEquals(3.1, foodEntry.getFiberPerServing(), 0.001);
        assertEquals(14.0, foodEntry.getSugarPerServing(), 0.001);
        assertEquals(0.0, foodEntry.getCholesterolPerServing(), 0.001);
        assertEquals(1.0, foodEntry.getSodiumPerServing(), 0.001);
        assertEquals(422.0, foodEntry.getPotassiumPerServing(), 0.001);
        verify(mockFoodListDao, never()).findByName(anyString());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void syncForDate_fallsBackToFoodListLookup_whenSnapshotTotalsAreZero() throws Exception {
        MainActivity.sharedCredential = mockCredential;
        // Pre-068 row — D:O columns were never written, so all totals default to 0
        SheetEntry entry = new SheetEntry("Apple", 1.0, MealCategory.SNACK_1, 0);
        when(mockSheetsRepo.getEntries("6/12")).thenReturn(Collections.singletonList(entry));
        Food apple = new Food("Apple", 1.0, "medium",
                95, 0, 0.5, 0, 0, 25.3, 21.6, 4.4, 19, 0, 2, 195, 1.0, false);
        when(mockFoodListDao.findByName("Apple")).thenReturn(apple);

        adapter.syncForDate("2026-06-12");

        ArgumentCaptor<List> captor = ArgumentCaptor.forClass(List.class);
        verify(mockSqliteRepo).replaceAllEntriesForDate(eq("2026-06-12"), captor.capture());
        FoodEntry foodEntry = (FoodEntry) captor.getValue().get(0);
        assertEquals(95.0, foodEntry.getCaloriesPerServing(), 0.001);
        assertEquals(4.4, foodEntry.getFiberPerServing(), 0.001);
        assertEquals(21.6, foodEntry.getNetCarbsPerServing(), 0.001);
    }

    @Test
    public void toFoodEntry_mapsFieldsCorrectly_fiberNotSatFat() {
        // SheetEntry with distinct satFatTotal (11.0) and fiberTotal (22.0), servings=1
        // so hasSnapshot=true (non-zero totals)
        SheetEntry entry = new SheetEntry("TestFood", 1.0, MealCategory.BREAKFAST, 0,
                200.0, 50.0, 10.0, 20.0, 11.0, 30.0, 25.0, 22.0, 5.0, 0.0, 0.0, 0.0);

        FoodEntry result = SheetsMealSyncAdapter.toFoodEntry(entry, null);

        assertEquals("satFatPerServing must be 11", 11.0, result.getSatFatPerServing(), 0.001);
        assertEquals("fiberPerServing must be 22 not 11", 22.0, result.getFiberPerServing(), 0.001);
    }
}
