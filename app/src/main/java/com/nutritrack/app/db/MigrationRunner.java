package com.nutritrack.app.db;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;

public class MigrationRunner {

    private static final String TABLE = "schema_migrations";
    private static final String CREATE_HISTORY =
            "CREATE TABLE IF NOT EXISTS " + TABLE + " (" +
            "  version     INTEGER PRIMARY KEY," +
            "  description TEXT    NOT NULL," +
            "  applied_at  TEXT    NOT NULL" +
            ")";

    private final List<Migration> migrations;

    public MigrationRunner(List<Migration> migrations) {
        this.migrations = migrations;
    }

    public void runMigrations(SQLiteDatabase db) {
        db.execSQL(CREATE_HISTORY);

        validateNoDuplicates();

        Set<Integer> applied = loadAppliedVersions(db);
        int maxApplied = applied.isEmpty() ? 0 : max(applied);
        int maxRegistered = migrations.isEmpty() ? 0 : maxVersion();

        if (maxApplied > maxRegistered) {
            throw new MigrationException(
                "Database version " + maxApplied +
                " exceeds highest known migration " + maxRegistered +
                ". The app may be outdated.");
        }

        // Detect existing V1 install: history empty but food_entries table already exists
        if (applied.isEmpty() && tableExists(db, "food_entries")) {
            for (Migration m : migrations) {
                if (m.getVersion() == 1) {
                    insertHistoryRow(db, m);
                    applied.add(1);
                    break;
                }
            }
        }

        // Out-of-order check and application
        for (Migration m : sortedMigrations()) {
            if (applied.contains(m.getVersion())) continue;

            int currentMax = applied.isEmpty() ? 0 : max(applied);
            if (m.getVersion() < currentMax) {
                throw new MigrationException(
                    "Out-of-order migration version " + m.getVersion() +
                    " (max applied: " + currentMax + "). " +
                    "Out-of-order migrations are not permitted.");
            }

            applyMigration(db, m);
            applied.add(m.getVersion());
        }
    }

    public List<MigrationHistoryEntry> getHistory(SQLiteDatabase db) {
        List<MigrationHistoryEntry> result = new ArrayList<>();
        if (!tableExists(db, TABLE)) return result;

        Cursor c = db.rawQuery(
                "SELECT version, description, applied_at FROM " + TABLE +
                " ORDER BY version ASC", null);
        while (c.moveToNext()) {
            result.add(new MigrationHistoryEntry(
                    c.getInt(0),
                    c.getString(1),
                    c.getString(2)));
        }
        c.close();
        return result;
    }

    private void validateNoDuplicates() {
        Set<Integer> seen = new HashSet<>();
        for (Migration m : migrations) {
            if (!seen.add(m.getVersion())) {
                throw new MigrationException(
                    "Duplicate migration version: " + m.getVersion());
            }
        }
    }

    private void applyMigration(SQLiteDatabase db, Migration m) {
        db.beginTransaction();
        try {
            m.migrate(db);
            insertHistoryRow(db, m);
            db.setTransactionSuccessful();
        } catch (Exception e) {
            throw new MigrationException(
                "Migration V" + m.getVersion() + " (" + m.getDescription() + ") failed: " + e.getMessage(), e);
        } finally {
            db.endTransaction();
        }
    }

    private void insertHistoryRow(SQLiteDatabase db, Migration m) {
        db.execSQL(
            "INSERT INTO " + TABLE + " (version, description, applied_at) VALUES (?, ?, ?)",
            new Object[]{m.getVersion(), m.getDescription(), nowIso8601()});
    }

    private Set<Integer> loadAppliedVersions(SQLiteDatabase db) {
        Set<Integer> versions = new HashSet<>();
        if (!tableExists(db, TABLE)) return versions;
        Cursor c = db.rawQuery("SELECT version FROM " + TABLE, null);
        while (c.moveToNext()) versions.add(c.getInt(0));
        c.close();
        return versions;
    }

    private List<Migration> sortedMigrations() {
        List<Migration> sorted = new ArrayList<>(migrations);
        sorted.sort((a, b) -> Integer.compare(a.getVersion(), b.getVersion()));
        return sorted;
    }

    private int maxVersion() {
        int max = Integer.MIN_VALUE;
        for (Migration m : migrations) if (m.getVersion() > max) max = m.getVersion();
        return max;
    }

    private static int max(Set<Integer> set) {
        int m = Integer.MIN_VALUE;
        for (int v : set) if (v > m) m = v;
        return m;
    }

    private static boolean tableExists(SQLiteDatabase db, String name) {
        Cursor c = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
                new String[]{name});
        boolean exists = c.getCount() > 0;
        c.close();
        return exists;
    }

    private static String nowIso8601() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }
}
