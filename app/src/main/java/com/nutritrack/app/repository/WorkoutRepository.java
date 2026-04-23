package com.nutritrack.app.repository;

import com.nutritrack.app.model.WorkoutEntry;

public interface WorkoutRepository {

    void appendWorkout(WorkoutEntry entry) throws Exception;
}
