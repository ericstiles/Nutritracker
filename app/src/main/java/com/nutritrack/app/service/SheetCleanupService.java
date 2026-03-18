package com.nutritrack.app.service;

import com.nutritrack.app.model.CleanupCandidate;

import java.util.ArrayList;
import java.util.List;

public class SheetCleanupService {

    private static final String DAILY_TAB_PATTERN = "^\\d{1,2}/\\d{1,2}$";

    public List<CleanupCandidate> findCandidates(List<? extends TabInfo> allTabs, int retentionDays) {
        if (retentionDays < 1) {
            throw new IllegalArgumentException("Retention period must be at least 1 day");
        }

        List<TabInfo> dailyTabs = new ArrayList<>();
        for (TabInfo tab : allTabs) {
            if (tab.getTitle().matches(DAILY_TAB_PATTERN)) {
                dailyTabs.add(tab);
            }
        }

        if (dailyTabs.size() <= retentionDays) {
            return new ArrayList<>();
        }

        List<CleanupCandidate> candidates = new ArrayList<>();
        int startIndex = retentionDays;
        for (int i = startIndex; i < dailyTabs.size(); i++) {
            TabInfo tab = dailyTabs.get(i);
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
