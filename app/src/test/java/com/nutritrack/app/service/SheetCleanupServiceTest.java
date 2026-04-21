package com.nutritrack.app.service;

import com.nutritrack.app.model.CleanupCandidate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SheetCleanupServiceTest {

    private SheetCleanupService service;

    @BeforeEach
    public void setUp() {
        service = new SheetCleanupService();
    }

    // Returns the last N tabs by position (highest position = oldest)
    @Test
    public void shouldReturnLastNTabsByPosition() {
        List<TabInfo> allTabs = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            allTabs.add(new TabInfo("tab" + i, i + 10, i));
        }

        List<CleanupCandidate> candidates = service.findCandidates(allTabs, 3);

        assertEquals(3, candidates.size());
        assertEquals(7, candidates.get(0).getPosition());
        assertEquals(8, candidates.get(1).getPosition());
        assertEquals(9, candidates.get(2).getPosition());
    }

    // Tabs with year suffix (e.g. "2/24/25") are selected by position, not name
    @Test
    public void shouldSelectTabsByPositionRegardlessOfName() {
        List<TabInfo> allTabs = new ArrayList<>();
        allTabs.add(new TabInfo("Base", 0, 0));
        allTabs.add(new TabInfo("3/18", 10, 1));
        allTabs.add(new TabInfo("2/24/25", 11, 2));  // highest position = oldest

        List<CleanupCandidate> candidates = service.findCandidates(allTabs, 1);

        assertEquals(1, candidates.size());
        assertEquals("2/24/25", candidates.get(0).getTabName());
    }

    // When count exceeds total, returns all tabs (service is lenient)
    @Test
    public void shouldReturnAllTabsWhenCountExceedsAvailable() {
        List<TabInfo> allTabs = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            allTabs.add(new TabInfo("tab" + i, i + 10, i));
        }

        List<CleanupCandidate> candidates = service.findCandidates(allTabs, 20);

        assertEquals(5, candidates.size());
    }

    // Count of 0 throws IllegalArgumentException
    @Test
    public void shouldRejectZeroDeleteCount() {
        List<TabInfo> allTabs = new ArrayList<>();
        allTabs.add(new TabInfo("1/1", 10, 0));

        assertThrows(IllegalArgumentException.class, () -> service.findCandidates(allTabs, 0));
    }

    // Negative count throws IllegalArgumentException
    @Test
    public void shouldRejectNegativeDeleteCount() {
        List<TabInfo> allTabs = new ArrayList<>();
        allTabs.add(new TabInfo("1/1", 10, 0));

        assertThrows(IllegalArgumentException.class, () -> service.findCandidates(allTabs, -5));
    }

    // Count equals total — returns all tabs
    @Test
    public void shouldReturnAllTabsWhenCountEqualsTotal() {
        List<TabInfo> allTabs = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            allTabs.add(new TabInfo("tab" + i, i + 10, i));
        }

        List<CleanupCandidate> candidates = service.findCandidates(allTabs, 10);

        assertEquals(10, candidates.size());
    }

    // Count of 1 returns only the single tab with the highest position
    @Test
    public void shouldReturnOneTabWhenCountIsOne() {
        List<TabInfo> allTabs = new ArrayList<>();
        allTabs.add(new TabInfo("3/18", 10, 0));
        allTabs.add(new TabInfo("3/17", 11, 1));
        allTabs.add(new TabInfo("3/16", 12, 2));

        List<CleanupCandidate> candidates = service.findCandidates(allTabs, 1);

        assertEquals(1, candidates.size());
        assertEquals("3/16", candidates.get(0).getTabName());
        assertEquals(2, candidates.get(0).getPosition());
    }

    // Empty tab list returns empty candidates
    @Test
    public void shouldReturnEmptyForEmptyTabList() {
        List<TabInfo> allTabs = new ArrayList<>();

        List<CleanupCandidate> candidates = service.findCandidates(allTabs, 5);

        assertTrue(candidates.isEmpty());
    }

    // Tabs are sorted by position even if input is unordered
    @Test
    public void shouldSortByPositionBeforeSelecting() {
        List<TabInfo> allTabs = new ArrayList<>();
        allTabs.add(new TabInfo("old", 10, 99));   // highest position = oldest
        allTabs.add(new TabInfo("new", 11, 0));    // lowest position = newest
        allTabs.add(new TabInfo("mid", 12, 50));

        List<CleanupCandidate> candidates = service.findCandidates(allTabs, 1);

        assertEquals(1, candidates.size());
        assertEquals("old", candidates.get(0).getTabName());
        assertEquals(99, candidates.get(0).getPosition());
    }

    // Candidate preserves sheetId and position from TabInfo
    @Test
    public void shouldPreserveSheetIdAndPosition() {
        List<TabInfo> allTabs = new ArrayList<>();
        allTabs.add(new TabInfo("3/18", 42, 0));
        allTabs.add(new TabInfo("3/17", 99, 1));

        List<CleanupCandidate> candidates = service.findCandidates(allTabs, 1);

        assertEquals(1, candidates.size());
        assertEquals(99, candidates.get(0).getSheetId());
        assertEquals(1, candidates.get(0).getPosition());
    }

    /**
     * Simple holder for tab info used in tests, matching SheetCleanupService.TabInfo.
     */
    static class TabInfo extends SheetCleanupService.TabInfo {
        TabInfo(String title, int sheetId, int position) {
            super(title, sheetId, position);
        }
    }
}
