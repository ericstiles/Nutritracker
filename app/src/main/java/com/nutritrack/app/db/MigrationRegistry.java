package com.nutritrack.app.db;

import com.nutritrack.app.db.migrations.V1InitialSchema;
import com.nutritrack.app.db.migrations.V2DailySnapshot;

import java.util.Arrays;
import java.util.List;

public class MigrationRegistry {

    public static List<Migration> getMigrations() {
        return Arrays.asList(
                new V1InitialSchema(),
                new V2DailySnapshot()
        );
    }
}
