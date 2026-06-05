package com.nutritrack.app.db;

import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MigrationRegistryTest {

    @Test
    public void getMigrations_isNonEmpty() {
        List<Migration> migrations = MigrationRegistry.getMigrations();
        assertFalse("Registry must contain at least one migration", migrations.isEmpty());
    }

    @Test
    public void getMigrations_hasNoDuplicateVersions() {
        List<Migration> migrations = MigrationRegistry.getMigrations();
        Set<Integer> seen = new HashSet<>();
        for (Migration m : migrations) {
            assertTrue("Duplicate version " + m.getVersion(), seen.add(m.getVersion()));
        }
    }

    @Test
    public void getMigrations_versionsAreAscending() {
        List<Migration> migrations = MigrationRegistry.getMigrations();
        for (int i = 1; i < migrations.size(); i++) {
            assertTrue(
                "Migration at index " + i + " version " + migrations.get(i).getVersion()
                    + " must be > previous version " + migrations.get(i - 1).getVersion(),
                migrations.get(i).getVersion() > migrations.get(i - 1).getVersion()
            );
        }
    }

    @Test
    public void getMigrations_firstVersionIsOne() {
        List<Migration> migrations = MigrationRegistry.getMigrations();
        assertTrue("First migration must have version 1", migrations.get(0).getVersion() == 1);
    }

    @Test
    public void getMigrations_hasThreeMigrations() {
        List<Migration> migrations = MigrationRegistry.getMigrations();
        assertEquals(3, migrations.size());
    }

    @Test
    public void getMigrations_secondMigrationIsV2DailySnapshot() {
        List<Migration> migrations = MigrationRegistry.getMigrations();
        assertEquals(2, migrations.get(1).getVersion());
        assertEquals("Add daily_snapshots table", migrations.get(1).getDescription());
    }

    @Test
    public void getMigrations_thirdMigrationIsV3RecipeIngredients() {
        List<Migration> migrations = MigrationRegistry.getMigrations();
        assertEquals(3, migrations.get(2).getVersion());
        assertEquals("Add is_recipe column to food_list and create recipe_ingredients table",
                migrations.get(2).getDescription());
    }
}
