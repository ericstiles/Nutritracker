package com.nutritrack.app.db.migrations;

import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.db.Migration;

public class V2DailySnapshot implements Migration {

    @Override
    public int getVersion() {
        return 2;
    }

    @Override
    public String getDescription() {
        return "Add daily_snapshots table";
    }

    @Override
    public void migrate(SQLiteDatabase db) {
        db.execSQL(
            "CREATE TABLE daily_snapshots (" +
            "  date           TEXT    PRIMARY KEY," +
            "  weight_lbs     REAL," +
            "  calorie_goal   INTEGER," +
            "  protein_goal_g REAL," +
            "  fat_goal_g     REAL," +
            "  carbs_goal_g   REAL," +
            "  fiber_goal_g   REAL" +
            ")"
        );
    }
}
