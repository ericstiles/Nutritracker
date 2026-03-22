package com.nutritrack.app.model;

import java.util.Collections;
import java.util.List;

/** Immutable value object returned by SheetsEntryRepository.loadDailyData(). Holds the combined daily load result. */
public class DailyData {

    private final String date;
    private final DailyTotals totals;
    private final List<SheetEntry> entries;

    public DailyData(String date, DailyTotals totals, List<SheetEntry> entries) {
        this.date = date;
        this.totals = totals;
        this.entries = Collections.unmodifiableList(entries);
    }

    public String getDate() { return date; }
    public DailyTotals getTotals() { return totals; }
    public List<SheetEntry> getEntries() { return entries; }
}
