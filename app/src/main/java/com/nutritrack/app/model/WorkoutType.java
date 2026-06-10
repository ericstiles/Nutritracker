package com.nutritrack.app.model;

public enum WorkoutType {

    WALKING("Walking", WorkoutInputKind.MILES),
    ELLIPTICAL("Elliptical", WorkoutInputKind.MINUTES),
    WORKOUT("Workout", WorkoutInputKind.TEXT),
    PILATES("Pilates", WorkoutInputKind.MINUTES),
    BURPEES("Burpees", WorkoutInputKind.COUNT),
    QUICK_REP_PUSHUP("Quick Rep Pushup", WorkoutInputKind.COUNT),
    QUICK_REP_LIGHT_SQUAT("Quick Rep Light Squat", WorkoutInputKind.COUNT);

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

    public static WorkoutType fromDisplayLabel(String label) {
        for (WorkoutType type : values()) {
            if (type.displayLabel.equals(label)) {
                return type;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return displayLabel;
    }
}
