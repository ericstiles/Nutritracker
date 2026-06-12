package com.nutritrack.app.handler;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.NewFoodListEntry;
import com.nutritrack.app.pubsub.ChangeEvent;
import com.nutritrack.app.pubsub.ChangeEventHandler;

import java.util.Map;

public class FoodListChangeHandler implements ChangeEventHandler {

    public static final String ACTION_FOOD_LIST_ITEM_CHANGED = "com.nutritrack.app.FOOD_LIST_ITEM_CHANGED";
    private static final String TAG = "FoodListChangeHandler";

    private final Context context;
    private final FoodListDao dao;

    public FoodListChangeHandler(Context context, FoodListDao dao) {
        this.context = context;
        this.dao = dao;
    }

    @Override
    public void onChange(ChangeEvent event) {
        Map<String, Object> f = event.getChangedFields();
        String name = (String) f.get("name");
        double calories = toDouble(f.get("calories"));
        double protein = toDouble(f.get("protein"));
        double fat = toDouble(f.get("fat"));
        double carbs = toDouble(f.get("carbs"));
        double netCarbs = toDouble(f.get("netCarbs"));
        double defaultServings = toDouble(f.get("defaultServings"));

        Log.d(TAG, "onChange: FOOD_LIST_ITEM change received for name='" + name + "'");

        NewFoodListEntry entry = new NewFoodListEntry(
                name, "", defaultServings, "serving",
                calories, protein, fat, 0.0,
                netCarbs, carbs, 0.0, 0.0, 0.0, 0.0, 0.0);

        dao.insert(entry);

        Intent intent = new Intent(ACTION_FOOD_LIST_ITEM_CHANGED);
        intent.setPackage(context.getPackageName());
        intent.putExtra("name", name);
        context.sendBroadcast(intent);
    }

    private static double toDouble(Object value) {
        if (value instanceof Number) return ((Number) value).doubleValue();
        return 0.0;
    }
}
