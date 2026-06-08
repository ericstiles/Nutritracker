package com.nutritrack.app.model;

public class WorkoutEntry {

    private final long id;
    private final String date;
    private final WorkoutType workoutType;
    private final String value;
    private final String time;

    public WorkoutEntry(String date, WorkoutType workoutType, String value) {
        this(0L, date, workoutType, value, null);
    }

    public WorkoutEntry(long id, String date, WorkoutType workoutType, String value, String time) {
        if (date == null || date.trim().isEmpty()) {
            throw new IllegalArgumentException("date must not be null or empty");
        }
        if (workoutType == null) {
            throw new IllegalArgumentException("workoutType must not be null");
        }
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("value must not be null or empty");
        }
        this.id = id;
        this.date = date;
        this.workoutType = workoutType;
        this.value = value.trim();
        this.time = time;
    }

    public long getId() {
        return id;
    }

    public String getDate() {
        return date;
    }

    public WorkoutType getWorkoutType() {
        return workoutType;
    }

    public String getValue() {
        return value;
    }

    public String getTime() {
        return time;
    }
}
