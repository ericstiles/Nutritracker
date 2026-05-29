package com.nutritrack.app.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.nutritrack.app.db.migrations.V1InitialSchema;

import java.util.Collections;

public class NutriTrackDatabase extends SQLiteOpenHelper {

    public static final String DB_NAME = "nutritrack.db";
    public static final int DB_VERSION = 1;

    private final MigrationRunner migrationRunner;

    public NutriTrackDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        migrationRunner = new MigrationRunner(MigrationRegistry.getMigrations());
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        migrationRunner.runMigrations(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        migrationRunner.runMigrations(db);
    }
}
