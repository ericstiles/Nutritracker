package com.nutritrack.app.pubsub;

import android.content.Context;
import android.util.Log;

import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodEntryDao;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.repository.SheetsEntryRepository;
import com.nutritrack.app.repository.SqliteEntryRepository;
import com.nutritrack.app.ui.MainActivity;
import com.nutritrack.app.ui.SettingsActivity;

import java.util.ArrayList;
import java.util.List;

public class SheetsMealSyncAdapter implements RemoteMealSyncPort {

    private static final String TAG = "SheetsMealSyncAdapter";

    private final Context context;
    private final SheetsEntryRepository sheetsRepoOverride;
    private final SqliteEntryRepository sqliteRepoOverride;

    public SheetsMealSyncAdapter(Context context) {
        this.context = context;
        this.sheetsRepoOverride = null;
        this.sqliteRepoOverride = null;
    }

    SheetsMealSyncAdapter(SheetsEntryRepository sheetsRepo, SqliteEntryRepository sqliteRepo) {
        this.context = null;
        this.sheetsRepoOverride = sheetsRepo;
        this.sqliteRepoOverride = sqliteRepo;
    }

    @Override
    public void syncForDate(String sqliteDate) {
        if (MainActivity.sharedCredential == null) {
            Log.d(TAG, "syncForDate: skipped — no credential");
            return;
        }
        String[] parts = sqliteDate.split("-");
        String sheetsTab = Integer.parseInt(parts[1]) + "/" + Integer.parseInt(parts[2]);

        try {
            SheetsEntryRepository sheetsRepo = sheetsRepoOverride != null
                    ? sheetsRepoOverride
                    : new SheetsEntryRepository(com.nutritrack.app.ui.SettingsActivity.getSpreadsheetId(context), MainActivity.sharedCredential);
            SqliteEntryRepository sqliteRepo = sqliteRepoOverride != null
                    ? sqliteRepoOverride
                    : buildSqliteRepo();

            List<SheetEntry> entries = sheetsRepo.getEntries(sheetsTab);
            List<FoodEntry> foodEntries = toFoodEntries(entries);
            sqliteRepo.replaceAllEntriesForDate(sqliteDate, foodEntries);
            Log.d(TAG, "syncForDate: replaced " + foodEntries.size() + " entries for " + sqliteDate);
        } catch (Exception e) {
            Log.w(TAG, "syncForDate: fetch failed (non-fatal) for " + sqliteDate, e);
        }
    }

    private SqliteEntryRepository buildSqliteRepo() {
        FoodEntryDao entryDao = new FoodEntryDao(DatabaseProvider.getDatabase(context));
        FoodListDao foodListDao = new FoodListDao(DatabaseProvider.getDatabase(context));
        return new SqliteEntryRepository(entryDao, foodListDao);
    }

    private static List<FoodEntry> toFoodEntries(List<SheetEntry> entries) {
        List<FoodEntry> result = new ArrayList<>(entries.size());
        for (SheetEntry e : entries) {
            result.add(new FoodEntry(e.getFoodName(), e.getServingCount(), e.getMealCategory()));
        }
        return result;
    }
}
