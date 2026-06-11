package com.nutritrack.app.repository;

import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.UpdateValuesResponse;
import com.google.api.services.sheets.v4.model.ValueRange;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.StrictStubs.class)
public class SheetsWeightRepositoryTest {

    @Mock Sheets sheetsService;
    @Mock Sheets.Spreadsheets spreadsheets;
    @Mock Sheets.Spreadsheets.Values values;
    @Mock Sheets.Spreadsheets.Values.Get valuesGet;
    @Mock Sheets.Spreadsheets.Values.Update valuesUpdate;

    private static final String SPREADSHEET_ID = "test-spreadsheet-id";
    private static final String TODAY = "2026-06-11";          // ISO input to pushWeight()
    private static final String TODAY_SHEETS = "6/11/26";       // M/d/yy format stored in the sheet
    private static final double WEIGHT = 183.5;

    private SheetsWeightRepository repo;

    @Before
    public void setUp() throws Exception {
        repo = new SheetsWeightRepository(sheetsService, SPREADSHEET_ID);
        when(sheetsService.spreadsheets()).thenReturn(spreadsheets);
        when(spreadsheets.values()).thenReturn(values);
        when(values.update(anyString(), anyString(), any())).thenReturn(valuesUpdate);
        when(valuesUpdate.setValueInputOption(anyString())).thenReturn(valuesUpdate);
        when(valuesUpdate.execute()).thenReturn(new UpdateValuesResponse());
    }

    @Test
    public void pushWeight_returnsTrue_whenDateRowExists() throws Exception {
        // Sheets already has a row for today (in M/d/yy format)
        mockValuesGet(makeValueRange(Collections.singletonList(
                Arrays.asList(TODAY_SHEETS, "", "", "180.0")
        )));

        boolean result = repo.pushWeight(TODAY, WEIGHT);

        assertTrue("Should return true when existing row is overwritten", result);
        // Verify H1 was updated (row 1 = index 0 + 1)
        verify(values).update(eq(SPREADSHEET_ID), eq("wt!H1"), any());
    }

    @Test
    public void pushWeight_returnsFalse_whenDateRowNotFound() throws Exception {
        // Sheets has 1 row for a different date (in M/d/yy format)
        mockValuesGet(makeValueRange(Collections.singletonList(
                Arrays.asList("6/10/26", "", "", "180.0")
        )));

        boolean result = repo.pushWeight(TODAY, WEIGHT);

        assertFalse("Should return false when new row is appended", result);
        // New row written at row 2 (after the 1 existing row)
        ArgumentCaptor<String> rangeCaptor = ArgumentCaptor.forClass(String.class);
        verify(values, times(2)).update(eq(SPREADSHEET_ID), rangeCaptor.capture(), any());
        List<String> ranges = rangeCaptor.getAllValues();
        assertTrue("Should write date to column E", ranges.contains("wt!E2"));
        assertTrue("Should write weight to column H", ranges.contains("wt!H2"));
    }

    @Test
    public void pushWeight_returnsFalse_whenSheetIsEmpty() throws Exception {
        // Empty ValueRange (no rows)
        mockValuesGet(new ValueRange());

        boolean result = repo.pushWeight(TODAY, WEIGHT);

        assertFalse("Should return false when sheet is empty (new row appended)", result);
        // New row written at row 1
        ArgumentCaptor<String> rangeCaptor = ArgumentCaptor.forClass(String.class);
        verify(values, times(2)).update(eq(SPREADSHEET_ID), rangeCaptor.capture(), any());
        List<String> ranges = rangeCaptor.getAllValues();
        assertTrue("Should write date to wt!E1", ranges.contains("wt!E1"));
        assertTrue("Should write weight to wt!H1", ranges.contains("wt!H1"));
    }

    @Test
    public void pushWeight_doesNotTouchColumnsAToD_orFG() throws Exception {
        // Sheet is empty — forces new-row path (writes E and H only)
        mockValuesGet(new ValueRange());

        repo.pushWeight(TODAY, WEIGHT);

        ArgumentCaptor<String> rangeCaptor = ArgumentCaptor.forClass(String.class);
        verify(values, times(2)).update(eq(SPREADSHEET_ID), rangeCaptor.capture(), any());
        for (String range : rangeCaptor.getAllValues()) {
            assertFalse("Should not write to columns A-D or F-G, got: " + range,
                    range.matches("wt![ABCDFG]\\d+"));
        }
    }

    // ─── helpers ─────────────────────────────────────────────────────────────

    private ValueRange makeValueRange(List<List<Object>> rows) {
        ValueRange vr = new ValueRange();
        vr.setValues(rows);
        return vr;
    }

    private void mockValuesGet(ValueRange result) throws Exception {
        when(values.get(SPREADSHEET_ID, "wt!E:H")).thenReturn(valuesGet);
        when(valuesGet.execute()).thenReturn(result);
    }
}
