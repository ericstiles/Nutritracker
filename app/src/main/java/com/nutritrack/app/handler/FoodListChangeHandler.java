package com.nutritrack.app.handler;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.nutritrack.app.pubsub.ChangeEvent;
import com.nutritrack.app.pubsub.ChangeEventHandler;
import com.nutritrack.app.pubsub.RemoteFoodListSyncPort;

public class FoodListChangeHandler implements ChangeEventHandler {

    public static final String ACTION_FOOD_LIST_ITEM_CHANGED = "com.nutritrack.app.FOOD_LIST_ITEM_CHANGED";
    private static final String TAG = "FoodListChangeHandler";

    private final Context context;
    private final RemoteFoodListSyncPort remoteFoodListSync;

    public FoodListChangeHandler(Context context, RemoteFoodListSyncPort remoteFoodListSync) {
        this.context = context;
        this.remoteFoodListSync = remoteFoodListSync;
    }

    @Override
    public void onChange(ChangeEvent event) {
        Log.d(TAG, "onChange: FOOD_LIST_ITEM received — fetching full list from Sheets");
        try {
            remoteFoodListSync.syncFoodList();
        } catch (Exception e) {
            Log.e(TAG, "onChange: sync failed", e);
        }

        Intent intent = new Intent(ACTION_FOOD_LIST_ITEM_CHANGED);
        intent.setPackage(context.getPackageName());
        context.sendBroadcast(intent);
    }
}
