package com.nutritrack.app.pubsub;

import android.content.Context;
import android.util.Log;

import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.repository.SheetsFoodRepository;
import com.nutritrack.app.ui.MainActivity;
import com.nutritrack.app.util.FoodListCache;

import java.util.List;

public class SheetsFoodListSyncAdapter implements RemoteFoodListSyncPort {

    private static final String TAG = "SheetsFoodListSyncAdapter";

    private final Context context;
    private final SheetsFoodRepository sheetsRepoOverride;
    private final FoodListDao daoOverride;

    public SheetsFoodListSyncAdapter(Context context) {
        this.context = context;
        this.sheetsRepoOverride = null;
        this.daoOverride = null;
    }

    SheetsFoodListSyncAdapter(SheetsFoodRepository sheetsRepo, FoodListDao dao) {
        this.context = null;
        this.sheetsRepoOverride = sheetsRepo;
        this.daoOverride = dao;
    }

    @Override
    public void syncFoodList() {
        if (MainActivity.sharedCredential == null && sheetsRepoOverride == null) {
            Log.w(TAG, "syncFoodList: skipped — no credential");
            return;
        }
        try {
            SheetsFoodRepository sheetsRepo = sheetsRepoOverride != null
                    ? sheetsRepoOverride
                    : new SheetsFoodRepository(context, MainActivity.sharedCredential, com.nutritrack.app.ui.SettingsActivity.getSpreadsheetId(context));
            FoodListDao dao = daoOverride != null
                    ? daoOverride
                    : new FoodListDao(DatabaseProvider.getDatabase(context));

            List<Food> foods = sheetsRepo.getFoodList();
            dao.replaceAllNonRecipeFoods(foods);
            if (context != null) {
                FoodListCache.save(context, foods);
            }
            Log.d(TAG, "syncFoodList: replaced local list with " + foods.size() + " items");
        } catch (Exception e) {
            Log.e(TAG, "syncFoodList: failed", e);
        }
    }
}
