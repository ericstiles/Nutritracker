package com.nutritrack.app.db;

import android.database.sqlite.SQLiteDatabase;

public interface Migration {
    int getVersion();
    String getDescription();
    /** Called inside an open transaction — do not begin/commit/rollback. Throw to signal failure. */
    void migrate(SQLiteDatabase db);
}
