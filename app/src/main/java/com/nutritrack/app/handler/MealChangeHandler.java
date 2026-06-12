package com.nutritrack.app.handler;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.nutritrack.app.pubsub.ChangeEvent;
import com.nutritrack.app.pubsub.ChangeEventHandler;

public class MealChangeHandler implements ChangeEventHandler {

    public static final String ACTION_MEAL_ENTRY_CHANGED = "com.nutritrack.app.MEAL_ENTRY_CHANGED";
    private static final String TAG = "MealChangeHandler";

    private final Context context;

    public MealChangeHandler(Context context) {
        this.context = context;
    }

    @Override
    public void onChange(ChangeEvent event) {
        String date = (String) event.getChangedFields().get("date");
        Log.d(TAG, "onChange: MEAL_ENTRY change received for date=" + date);

        Intent intent = new Intent(ACTION_MEAL_ENTRY_CHANGED);
        intent.setPackage(context.getPackageName());
        intent.putExtra("date", date);
        context.sendBroadcast(intent);
    }
}
