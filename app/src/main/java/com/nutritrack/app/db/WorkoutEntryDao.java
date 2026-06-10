package com.nutritrack.app.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.nutritrack.app.model.WorkoutEntry;
import com.nutritrack.app.model.WorkoutType;

import java.util.ArrayList;
import java.util.List;

public class WorkoutEntryDao {

    private final SQLiteDatabase db;

    public WorkoutEntryDao(SQLiteDatabase db) {
        this.db = db;
    }

    public void insert(WorkoutEntry entry) {
        ContentValues values = new ContentValues();
        values.put("date", entry.getDate());
        values.put("workout_type", entry.getWorkoutType().name());
        values.put("value", entry.getValue());
        values.put("time", entry.getTime());
        db.insertOrThrow("workout_entries", null, values);
    }

    public List<WorkoutEntry> getByDate(String date) {
        List<WorkoutEntry> entries = new ArrayList<>();
        Cursor cursor = db.rawQuery(
                "SELECT id, date, workout_type, value, time FROM workout_entries WHERE date = ? ORDER BY id",
                new String[]{date});
        try {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                String entryDate = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                String workoutTypeName = cursor.getString(cursor.getColumnIndexOrThrow("workout_type"));
                String value = cursor.getString(cursor.getColumnIndexOrThrow("value"));
                String time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
                WorkoutType workoutType = WorkoutType.valueOf(workoutTypeName);
                entries.add(new WorkoutEntry(id, entryDate, workoutType, value, time));
            }
        } finally {
            cursor.close();
        }
        return entries;
    }

    public void deleteById(long id) {
        db.delete("workout_entries", "id = ?", new String[]{String.valueOf(id)});
    }

    public void updateValue(long id, String newValue) {
        ContentValues values = new ContentValues();
        values.put("value", newValue);
        db.update("workout_entries", values, "id = ?", new String[]{String.valueOf(id)});
    }

    public List<WorkoutEntry> getAll() {
        List<WorkoutEntry> entries = new ArrayList<>();
        Cursor cursor = db.rawQuery(
                "SELECT id, date, workout_type, value, time FROM workout_entries ORDER BY date, id",
                null);
        try {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                String workoutTypeName = cursor.getString(cursor.getColumnIndexOrThrow("workout_type"));
                String value = cursor.getString(cursor.getColumnIndexOrThrow("value"));
                String time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
                WorkoutType workoutType = WorkoutType.valueOf(workoutTypeName);
                entries.add(new WorkoutEntry(id, date, workoutType, value, time));
            }
        } finally {
            cursor.close();
        }
        return entries;
    }
}
