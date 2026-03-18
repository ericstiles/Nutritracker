package com.nutritrack.app.service;

import com.nutritrack.app.model.CleanupCandidate;

import java.util.ArrayList;
import java.util.List;

public class SheetCleanupService {

    public List<CleanupCandidate> findCandidates(List<? extends TabInfo> allTabs, int tabDeleteCount) {
        if (tabDeleteCount < 1) {
            throw new IllegalArgumentException("Delete count must be at least 1");
        }

        // Sort by position ascending: largest position = oldest tab
        List<TabInfo> sorted = new ArrayList<>(allTabs);
        sorted.sort((a, b) -> Integer.compare(a.getPosition(), b.getPosition()));

        // Take the last tabDeleteCount entries (highest positions = oldest)
        List<CleanupCandidate> candidates = new ArrayList<>();
        int startIndex = Math.max(0, sorted.size() - tabDeleteCount);
        for (int i = startIndex; i < sorted.size(); i++) {
            TabInfo tab = sorted.get(i);
            candidates.add(new CleanupCandidate(tab.getTitle(), tab.getSheetId(), tab.getPosition()));
        }

        return candidates;
    }

    public static class TabInfo {
        private final String title;
        private final int sheetId;
        private final int position;

        public TabInfo(String title, int sheetId, int position) {
            this.title = title;
            this.sheetId = sheetId;
            this.position = position;
        }

        public String getTitle() {
            return title;
        }

        public int getSheetId() {
            return sheetId;
        }

        public int getPosition() {
            return position;
        }
    }
}
