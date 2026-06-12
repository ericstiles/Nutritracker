package com.nutritrack.app.handler;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.nutritrack.app.pubsub.ChangeEvent;
import com.nutritrack.app.pubsub.ChangeEventHandler;

public class WorkoutChangeHandler implements ChangeEventHandler {

    public static final String ACTION_WORKOUT_ENTRY_CHANGED = "com.nutritrack.app.WORKOUT_ENTRY_CHANGED";
    private static final String TAG = "WorkoutChangeHandler";

    private final Context context;

    public WorkoutChangeHandler(Context context) {
        this.context = context;
    }

    @Override
    public void onChange(ChangeEvent event) {
        Log.d(TAG, "onChange: WORKOUT_ENTRY change received");
        Intent intent = new Intent(ACTION_WORKOUT_ENTRY_CHANGED);
        intent.setPackage(context.getPackageName());
        context.sendBroadcast(intent);
    }
}
