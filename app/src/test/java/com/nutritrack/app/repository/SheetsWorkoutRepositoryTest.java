package com.nutritrack.app.repository;

import android.content.Context;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.AddSheetRequest;
import com.google.api.services.sheets.v4.model.BatchUpdateSpreadsheetRequest;
import com.google.api.services.sheets.v4.model.BatchUpdateSpreadsheetResponse;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.nutritrack.app.model.WorkoutEntry;
import com.nutritrack.app.model.WorkoutType;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.StrictStubs.class)
public class SheetsWorkoutRepositoryTest {

    @Mock Context context;
    @Mock Sheets sheetsService;
    @Mock Sheets.Spreadsheets spreadsheets;
    @Mock Sheets.Spreadsheets.Values values;
    @Mock Sheets.Spreadsheets.Values.Get valuesGet;
    @Mock Sheets.Spreadsheets.Values.Append valuesAppend;
    @Mock Sheets.Spreadsheets.BatchUpdate batchUpdate;

    private static final String SPREADSHEET_ID = "test-spreadsheet-id";

    private SheetsWorkoutRepository repo;

    @Before
    public void setUp() throws Exception {
        repo = new SheetsWorkoutRepository(sheetsService, SPREADSHEET_ID);
        when(sheetsService.spreadsheets()).thenReturn(spreadsheets);
        when(spreadsheets.values()).thenReturn(values);
        when(spreadsheets.batchUpdate(anyString(), any())).thenReturn(batchUpdate);
        when(batchUpdate.execute()).thenReturn(new BatchUpdateSpreadsheetResponse());
    }

    // ─── pushAllWorkouts tests ─────────────────────────────────────────────────

    @Test
    public void pushAllWorkouts_appendsOnlyNewEntries() throws Exception {
        // Sheets already has 2 rows; local has 5
        ValueRange sheetsData = makeValueRange(Arrays.asList(
                Arrays.asList("6/7", "Burpees", "50", "09:30"),
                Arrays.asList("6/7", "Walking", "2.0", "")
        ));
        mockValuesGet("Workouts!A:D", sheetsData);
        mockValuesAppend();

        List<WorkoutEntry> local = Arrays.asList(
                new WorkoutEntry(1L, "6/7", WorkoutType.BURPEES, "50", "09:30"),
                new WorkoutEntry(2L, "6/7", WorkoutType.WALKING, "2.0", null),
                new WorkoutEntry(3L, "6/8", WorkoutType.ELLIPTICAL, "20", "08:00"),
                new WorkoutEntry(4L, "6/8", WorkoutType.BURPEES, "30", "08:30"),
                new WorkoutEntry(5L, "6/9", WorkoutType.WALKING, "1.5", null)
        );

        repo.pushAllWorkouts(local);

        ArgumentCaptor<ValueRange> captor = ArgumentCaptor.forClass(ValueRange.class);
        verify(values).append(eq(SPREADSHEET_ID), eq("Workouts!A:D"), captor.capture());
        assertEquals(3, captor.getValue().getValues().size());
    }

    @Test
    public void pushAllWorkouts_noop_whenAllAlreadySynced() throws Exception {
        ValueRange sheetsData = makeValueRange(Arrays.asList(
                Arrays.asList("6/7", "Burpees", "50", "09:30"),
                Arrays.asList("6/7", "Walking", "2.0", "")
        ));
        mockValuesGet("Workouts!A:D", sheetsData);

        List<WorkoutEntry> local = Arrays.asList(
                new WorkoutEntry(1L, "6/7", WorkoutType.BURPEES, "50", "09:30"),
                new WorkoutEntry(2L, "6/7", WorkoutType.WALKING, "2.0", null)
        );

        repo.pushAllWorkouts(local);

        verify(values, never()).append(anyString(), anyString(), any());
    }

    @Test
    public void pushAllWorkouts_createsWorkoutsTab_whenAbsent() throws Exception {
        mockValuesGet("Workouts!A:D", new ValueRange());
        mockValuesAppend();

        repo.pushAllWorkouts(Collections.singletonList(
                new WorkoutEntry(1L, "6/9", WorkoutType.BURPEES, "50", null)
        ));

        ArgumentCaptor<BatchUpdateSpreadsheetRequest> captor =
                ArgumentCaptor.forClass(BatchUpdateSpreadsheetRequest.class);
        verify(spreadsheets).batchUpdate(eq(SPREADSHEET_ID), captor.capture());
        boolean hasAddSheet = captor.getValue().getRequests().stream()
                .anyMatch(r -> r.getAddSheet() != null);
        assertTrue("Expected AddSheetRequest when Workouts tab absent", hasAddSheet);
    }

    // ─── pullWorkoutsFromSheets tests ──────────────────────────────────────────

    @Test
    public void pullWorkoutsFromSheets_returnsAllRows() throws Exception {
        ValueRange sheetsData = makeValueRange(Arrays.asList(
                Arrays.asList("6/7", "Burpees", "50", "09:30"),
                Arrays.asList("6/8", "Walking", "2.0", ""),
                Arrays.asList("6/9", "Elliptical", "20", "07:45")
        ));
        mockValuesGet("Workouts!A:D", sheetsData);

        List<WorkoutEntry> result = repo.pullWorkoutsFromSheets();

        assertEquals(3, result.size());
        assertEquals(WorkoutType.BURPEES, result.get(0).getWorkoutType());
        assertEquals("09:30", result.get(0).getTime());
        assertEquals(WorkoutType.WALKING, result.get(1).getWorkoutType());
        assertEquals(WorkoutType.ELLIPTICAL, result.get(2).getWorkoutType());
    }

    @Test
    public void pullWorkoutsFromSheets_returnsEmpty_whenTabMissing() throws Exception {
        mockValuesGet("Workouts!A:D", new ValueRange());

        List<WorkoutEntry> result = repo.pullWorkoutsFromSheets();

        assertTrue(result.isEmpty());
    }

    @Test
    public void pullWorkoutsFromSheets_handlesThreeColumnRows_timeIsNull() throws Exception {
        ValueRange sheetsData = makeValueRange(Collections.singletonList(
                Arrays.asList("6/7", "Burpees", "50")
        ));
        mockValuesGet("Workouts!A:D", sheetsData);

        List<WorkoutEntry> result = repo.pullWorkoutsFromSheets();

        assertEquals(1, result.size());
        assertTrue("time should be null for 3-column row", result.get(0).getTime() == null);
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private ValueRange makeValueRange(List<List<Object>> rows) {
        ValueRange vr = new ValueRange();
        vr.setValues(rows);
        return vr;
    }

    private void mockValuesGet(String range, ValueRange result) throws Exception {
        when(values.get(SPREADSHEET_ID, range)).thenReturn(valuesGet);
        when(valuesGet.execute()).thenReturn(result);
    }

    private void mockValuesAppend() throws Exception {
        when(values.append(anyString(), anyString(), any())).thenReturn(valuesAppend);
        when(valuesAppend.setValueInputOption(anyString())).thenReturn(valuesAppend);
        when(valuesAppend.setInsertDataOption(anyString())).thenReturn(valuesAppend);
        when(valuesAppend.execute()).thenReturn(null);
    }
}
