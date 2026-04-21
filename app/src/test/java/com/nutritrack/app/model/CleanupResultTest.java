package com.nutritrack.app.model;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CleanupResultTest {

    @Test
    public void shouldReportDeletedCount() {
        CleanupResult result = new CleanupResult(
                Arrays.asList("1/1", "1/2", "1/3"),
                Collections.emptyList(),
                3);

        assertEquals(3, result.getDeletedCount());
        assertEquals(0, result.getFailedCount());
        assertEquals(3, result.getTotalAttempted());
        assertFalse(result.hasFailures());
    }

    @Test
    public void shouldReportFailures() {
        CleanupResult result = new CleanupResult(
                Arrays.asList("1/1"),
                Arrays.asList("1/2", "1/3"),
                3);

        assertEquals(1, result.getDeletedCount());
        assertEquals(2, result.getFailedCount());
        assertTrue(result.hasFailures());
    }

    @Test
    public void shouldHandleAllFailed() {
        CleanupResult result = new CleanupResult(
                Collections.emptyList(),
                Arrays.asList("1/1", "1/2"),
                2);

        assertEquals(0, result.getDeletedCount());
        assertEquals(2, result.getFailedCount());
        assertTrue(result.hasFailures());
    }

    @Test
    public void shouldReturnTabLists() {
        CleanupResult result = new CleanupResult(
                Arrays.asList("1/1"),
                Arrays.asList("1/2"),
                2);

        assertEquals(Arrays.asList("1/1"), result.getDeletedTabs());
        assertEquals(Arrays.asList("1/2"), result.getFailedTabs());
    }
}
