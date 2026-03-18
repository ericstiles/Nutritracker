package com.nutritrack.app.model;

public class CleanupCandidate {

    private final String tabName;
    private final int sheetId;
    private final int position;

    public CleanupCandidate(String tabName, int sheetId, int position) {
        this.tabName = tabName;
        this.sheetId = sheetId;
        this.position = position;
    }

    public String getTabName() {
        return tabName;
    }

    public int getSheetId() {
        return sheetId;
    }

    public int getPosition() {
        return position;
    }
}
