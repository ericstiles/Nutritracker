package com.nutritrack.app.pubsub;

import android.content.Context;
import android.util.Log;

import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodEntryDao;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.Food;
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
    private final FoodListDao foodListDaoOverride;

    public SheetsMealSyncAdapter(Context context) {
        this.context = context;
        this.sheetsRepoOverride = null;
        this.sqliteRepoOverride = null;
        this.foodListDaoOverride = null;
    }

    SheetsMealSyncAdapter(SheetsEntryRepository sheetsRepo, SqliteEntryRepository sqliteRepo) {
        this(sheetsRepo, sqliteRepo, null);
    }

    SheetsMealSyncAdapter(SheetsEntryRepository sheetsRepo, SqliteEntryRepository sqliteRepo, FoodListDao foodListDao) {
        this.context = null;
        this.sheetsRepoOverride = sheetsRepo;
        this.sqliteRepoOverride = sqliteRepo;
        this.foodListDaoOverride = foodListDao;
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

    private List<FoodEntry> toFoodEntries(List<SheetEntry> entries) {
        FoodListDao foodListDao = foodListDaoOverride != null ? foodListDaoOverride : buildFoodListDao(context);
        return toFoodEntries(entries, foodListDao);
    }

    /**
     * Converts SheetEntry rows to FoodEntry objects, building a FoodListDao from
     * the given context for the pre-068 backfill lookup in {@link #toFoodEntry}.
     * Exposed so other layers (e.g. DashboardActivity's manual "pull from Sheets")
     * can reuse this conversion without accessing the db package directly.
     */
    public static List<FoodEntry> toFoodEntries(List<SheetEntry> entries, Context context) {
        return toFoodEntries(entries, buildFoodListDao(context));
    }

    private static List<FoodEntry> toFoodEntries(List<SheetEntry> entries, FoodListDao foodListDao) {
        List<FoodEntry> result = new ArrayList<>(entries.size());
        for (SheetEntry e : entries) {
            result.add(toFoodEntry(e, foodListDao));
        }
        return result;
    }

    private static FoodListDao buildFoodListDao(Context context) {
        if (context == null) {
            return null;
        }
        return new FoodListDao(DatabaseProvider.getDatabase(context));
    }

    /**
     * Converts a SheetEntry's per-entry nutrition totals (T029) back to per-serving
     * values for FoodEntry. Rows synced before this feature shipped carry zero D:O
     * totals — for those, fall back to the current food list values by name.
     */
    public static FoodEntry toFoodEntry(SheetEntry e, FoodListDao foodListDao) {
        double servings = e.getServingCount();
        if (servings > 0 && hasSnapshot(e)) {
            return new FoodEntry(e.getFoodName(), servings, e.getMealCategory(),
                    e.getCaloriesTotal() / servings, e.getFatCaloriesTotal() / servings,
                    e.getProteinTotal() / servings, e.getTotalFatTotal() / servings,
                    e.getSatFatTotal() / servings, e.getCarbohydratesTotal() / servings,
                    e.getNetCarbsTotal() / servings, e.getFiberTotal() / servings,
                    e.getSugarTotal() / servings, e.getCholesterolTotal() / servings,
                    e.getSodiumTotal() / servings, e.getPotassiumTotal() / servings);
        }

        Food food = foodListDao != null ? foodListDao.findByName(e.getFoodName()) : null;
        if (food == null) {
            return new FoodEntry(e.getFoodName(), servings, e.getMealCategory());
        }
        return new FoodEntry(e.getFoodName(), servings, e.getMealCategory(),
                food.getCalories(), food.getFatCalories(), food.getProtein(),
                food.getTotalFat(), food.getSatFat(), food.getCarbohydrates(),
                food.getCarbs(), food.getFiber(), food.getSugar(),
                food.getCholesterol(), food.getSodium(), food.getPotassium());
    }

    private static boolean hasSnapshot(SheetEntry e) {
        return e.getCaloriesTotal() != 0 || e.getFatCaloriesTotal() != 0 || e.getProteinTotal() != 0
                || e.getTotalFatTotal() != 0 || e.getSatFatTotal() != 0 || e.getCarbohydratesTotal() != 0
                || e.getNetCarbsTotal() != 0 || e.getFiberTotal() != 0 || e.getSugarTotal() != 0
                || e.getCholesterolTotal() != 0 || e.getSodiumTotal() != 0 || e.getPotassiumTotal() != 0;
    }
}
