package com.nutritrack.app.model;

public enum WorkoutType {

    WALKING("Walking", WorkoutInputKind.MILES),
    ELLIPTICAL("Elliptical", WorkoutInputKind.MINUTES),
    WORKOUT("Workout", WorkoutInputKind.TEXT),
    PILATES("Pilates", WorkoutInputKind.MINUTES),
    BURPEES("Burpees", WorkoutInputKind.COUNT);

    private final String displayLabel;
    private final WorkoutInputKind inputKind;

    WorkoutType(String displayLabel, WorkoutInputKind inputKind) {
        this.displayLabel = displayLabel;
        this.inputKind = inputKind;
    }

    public String getDisplayLabel() {
        return displayLabel;
    }

    public WorkoutInputKind getInputKind() {
        return inputKind;
    }

    @Override
    public String toString() {
        return displayLabel;
    }
}
