package com.nutritrack.app.streak;

public class StreakCounts {

    private final int food;
    private final int exercise;
    private final int weight;

    public StreakCounts(int food, int exercise, int weight) {
        this.food = food;
        this.exercise = exercise;
        this.weight = weight;
    }

    public int getFood() { return food; }
    public int getExercise() { return exercise; }
    public int getWeight() { return weight; }
}
