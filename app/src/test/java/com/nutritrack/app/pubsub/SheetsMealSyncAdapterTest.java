package com.nutritrack.app.pubsub;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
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
    private GoogleAccountCredential mockCredential;

    private SheetsMealSyncAdapter adapter;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        adapter = new SheetsMealSyncAdapter(mockSheetsRepo, mockSqliteRepo);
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
}
