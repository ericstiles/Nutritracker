package com.nutritrack.app.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class NutriTrackDatabase extends SQLiteOpenHelper {

    public static final String DB_NAME = "nutritrack.db";
    public static final int DB_VERSION = 5;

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

    public static void createSchema(SQLiteDatabase db) {
        new MigrationRunner(MigrationRegistry.getMigrations()).runMigrations(db);
    }
}
