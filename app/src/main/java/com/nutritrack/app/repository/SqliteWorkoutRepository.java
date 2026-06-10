package com.nutritrack.app.repository;

import com.nutritrack.app.db.WorkoutEntryDao;
import com.nutritrack.app.model.WorkoutEntry;

import java.util.List;

public class SqliteWorkoutRepository implements WorkoutRepository {

    private final WorkoutEntryDao dao;

    public SqliteWorkoutRepository(WorkoutEntryDao dao) {
        this.dao = dao;
    }

    @Override
    public void appendWorkout(WorkoutEntry entry) {
        dao.insert(entry);
    }

    public List<WorkoutEntry> getAllEntries() {
        return dao.getAll();
    }
}
