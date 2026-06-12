package com.nutritrack.app.handler;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.nutritrack.app.db.DailySnapshotDao;
import com.nutritrack.app.pubsub.ChangeEvent;
import com.nutritrack.app.pubsub.ChangeEventHandler;

public class WeightChangeHandler implements ChangeEventHandler {

    public static final String ACTION_WEIGHT_ENTRY_CHANGED = "com.nutritrack.app.WEIGHT_ENTRY_CHANGED";
    private static final double KG_TO_LBS = 2.20462;
    private static final String TAG = "WeightChangeHandler";

    private final Context context;
    private final DailySnapshotDao dao;

    public WeightChangeHandler(Context context, DailySnapshotDao dao) {
        this.context = context;
        this.dao = dao;
    }

    @Override
    public void onChange(ChangeEvent event) {
        String date = (String) event.getChangedFields().get("date");
        double weightKg = ((Number) event.getChangedFields().get("weightKg")).doubleValue();
        double weightLbs = weightKg * KG_TO_LBS;

        Log.d(TAG, "onChange: saving weight date=" + date + " weightKg=" + weightKg);
        dao.saveWeight(date, weightLbs);

        Intent intent = new Intent(ACTION_WEIGHT_ENTRY_CHANGED);
        intent.setPackage(context.getPackageName());
        intent.putExtra("date", date);
        context.sendBroadcast(intent);
    }
}
