package com.nutritrack.app.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

public final class DatabaseProvider {

    private static volatile NutriTrackDatabase instance;

    private DatabaseProvider() {}

    public static synchronized SQLiteDatabase getDatabase(Context context) {
        if (instance == null) {
            instance = new NutriTrackDatabase(context.getApplicationContext());
        }
        return instance.getWritableDatabase();
    }
}
