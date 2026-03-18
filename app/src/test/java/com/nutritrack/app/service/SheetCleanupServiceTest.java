package com.nutritrack.app.service;

import com.nutritrack.app.model.CleanupCandidate;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SheetCleanupServiceTest {

    private SheetCleanupService service;

    @Before
    public void setUp() {
        service = new SheetCleanupService();
    }

    // T004: given 120 daily tabs and retention of 90, returns the last 30 from the end
    @Test
    public void shouldReturnOldestTabsWhenMoreThanRetention() {
        List<TabInfo> allTabs = new ArrayList<>();
        allTabs.add(new TabInfo("Base", 0, 0));
        allTabs.add(new TabInfo("List", 1, 1));
        // Add 120 daily tabs (newest first, oldest last)
        for (int i = 0; i < 120; i++) {
            int month = ((119 - i) / 30) + 1;
            int day = ((119 - i) % 30) + 1;
            allTabs.add(new TabInfo(month + "/" + day, i + 10, i + 2));
        }

        List<CleanupCandidate> candidates = service.findCandidates(allTabs, 90);

        assertEquals(30, candidates.size());
        // The candidates should be the last 30 daily tabs (oldest ones)
        for (CleanupCandidate candidate : candidates) {
            assertTrue(candidate.getPosition() >= 92); // positions 92-121 are the oldest 30
        }
    }

    // T005: filters out non-daily tabs ("Base", "List")
    @Test
    public void shouldFilterOutNonDailyTabs() {
        List<TabInfo> allTabs = new ArrayList<>();
        allTabs.add(new TabInfo("Base", 0, 0));
        allTabs.add(new TabInfo("List", 1, 1));
        allTabs.add(new TabInfo("Notes", 2, 2));
        // Only 5 daily tabs
        for (int i = 0; i < 5; i++) {
            allTabs.add(new TabInfo((i + 1) + "/" + (i + 1), i + 10, i + 3));
        }

        List<CleanupCandidate> candidates = service.findCandidates(allTabs, 3);

        assertEquals(2, candidates.size());
        for (CleanupCandidate candidate : candidates) {
            assertTrue(candidate.getTabName().matches("\\d{1,2}/\\d{1,2}"));
        }
    }

    // T006: fewer daily tabs than retention period returns empty list
    @Test
    public void shouldReturnEmptyWhenFewerTabsThanRetention() {
        List<TabInfo> allTabs = new ArrayList<>();
        allTabs.add(new TabInfo("Base", 0, 0));
        for (int i = 0; i < 10; i++) {
            allTabs.add(new TabInfo((i + 1) + "/" + (i + 1), i + 10, i + 1));
        }

        List<CleanupCandidate> candidates = service.findCandidates(allTabs, 90);

        assertTrue(candidates.isEmpty());
    }

    // T007: validates minimum retention period of 1 day
    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectZeroRetentionPeriod() {
        List<TabInfo> allTabs = new ArrayList<>();
        allTabs.add(new TabInfo("1/1", 10, 0));

        service.findCandidates(allTabs, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectNegativeRetentionPeriod() {
        List<TabInfo> allTabs = new ArrayList<>();
        allTabs.add(new TabInfo("1/1", 10, 0));

        service.findCandidates(allTabs, -5);
    }

    // T030: "Base" and "List" tabs are never included regardless of position
    @Test
    public void shouldNeverIncludeBaseOrListTabs() {
        List<TabInfo> allTabs = new ArrayList<>();
        allTabs.add(new TabInfo("Base", 0, 0));
        allTabs.add(new TabInfo("List", 1, 1));
        // 100 daily tabs
        for (int i = 0; i < 100; i++) {
            int month = (i % 12) + 1;
            int day = (i % 28) + 1;
            allTabs.add(new TabInfo(month + "/" + day, i + 10, i + 2));
        }

        List<CleanupCandidate> candidates = service.findCandidates(allTabs, 5);

        for (CleanupCandidate candidate : candidates) {
            assertTrue(!candidate.getTabName().equals("Base"));
            assertTrue(!candidate.getTabName().equals("List"));
        }
    }

    // Exact retention count equals daily tab count — returns empty
    @Test
    public void shouldReturnEmptyWhenExactlyAtRetention() {
        List<TabInfo> allTabs = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            allTabs.add(new TabInfo((i + 1) + "/1", i + 10, i));
        }

        List<CleanupCandidate> candidates = service.findCandidates(allTabs, 10);

        assertTrue(candidates.isEmpty());
    }

    // Retention of 1 keeps only the newest daily tab
    @Test
    public void shouldKeepOnlyOneTabWhenRetentionIsOne() {
        List<TabInfo> allTabs = new ArrayList<>();
        allTabs.add(new TabInfo("3/18", 10, 0));
        allTabs.add(new TabInfo("3/17", 11, 1));
        allTabs.add(new TabInfo("3/16", 12, 2));

        List<CleanupCandidate> candidates = service.findCandidates(allTabs, 1);

        assertEquals(2, candidates.size());
        assertEquals("3/17", candidates.get(0).getTabName());
        assertEquals("3/16", candidates.get(1).getTabName());
    }

    // Empty tab list returns empty candidates
    @Test
    public void shouldReturnEmptyForEmptyTabList() {
        List<TabInfo> allTabs = new ArrayList<>();

        List<CleanupCandidate> candidates = service.findCandidates(allTabs, 90);

        assertTrue(candidates.isEmpty());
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
