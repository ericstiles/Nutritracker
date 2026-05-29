# Quickstart: Migration System Test Scenarios

**Branch**: `039-flyway-migrations` | **Date**: 2026-05-28

Scenarios for manually verifying and writing automated tests against the migration system.

---

## Scenario 1: Fresh Install — All Migrations Apply in Order

**Setup**: Clean emulator/device with no existing `nutritrack.db`.

**Steps**:
1. Install the app.
2. Open the app. Allow it to reach the dashboard.

**Expected**:
- `schema_migrations` table exists.
- `schema_migrations` has one row: `version=1`, `description="Initial schema"`, `applied_at` is a recent ISO-8601 timestamp.
- Tables `food_entries`, `workout_entries`, `food_list` all exist with correct columns.

**Verify** (adb shell):
```
sqlite3 /data/data/com.nutritrack.app/databases/nutritrack.db \
  "SELECT version, description FROM schema_migrations ORDER BY version;"
```

---

## Scenario 2: Existing V1 User Upgrades — Data Preserved, History Bootstrapped

**Setup**: Install the previous app version (pre-migration-runner). Add a food entry and a workout entry. Then install the new APK with the migration runner.

**Steps**:
1. Open app after upgrade.

**Expected**:
- `schema_migrations` table exists.
- Row `version=1` is present in `schema_migrations` (synthetic, no DDL re-run).
- All previously entered food entries and workout entries are still present.
- No "table already exists" error.

---

## Scenario 3: Upgrade With New Migration (V2 → V3 or similar)

**Setup**: The migration registry has V1 and V2 registered. App is at V2. Add a V3 migration that adds a `notes TEXT` column to `food_entries`.

**Steps**:
1. Install updated APK.
2. Open app.

**Expected**:
- `schema_migrations` has rows for V1, V2, and V3.
- V1 and V2 `applied_at` timestamps are unchanged.
- `food_entries` has the new `notes` column.
- Existing rows in `food_entries` have `notes = NULL`.

---

## Scenario 4: Duplicate Version Number — Error Dialog Shown

**Setup**: Register two migrations both returning `getVersion() = 2`.

**Steps**:
1. Install APK.
2. Open app.

**Expected**:
- Error dialog appears: "App failed to start. Please reinstall."
- App closes when "Close" is tapped.
- System log contains a message identifying the duplicate version.
- `schema_migrations` is unchanged (no partial writes).

---

## Scenario 5: Out-of-Order Migration — Error Dialog Shown

**Setup**: App is installed with V1 and V2 applied. Developer adds a V1_5 migration (version 1 < max applied version 2) to the registry.

**Steps**:
1. Install updated APK.
2. Open app.

**Expected**:
- Error dialog appears: "App failed to start. Please reinstall."
- App closes when "Close" is tapped.
- System log identifies the out-of-order version.
- V1_5 is NOT applied; `schema_migrations` contains only V1 and V2.

---

## Scenario 6: DB Version Ahead of Code — Error Dialog Shown

**Setup**: Manually insert a row `version=99` into `schema_migrations` while only V1 and V2 are registered in the code.

**Steps**:
1. Open app.

**Expected**:
- Error dialog appears.
- App closes.
- System log identifies the version mismatch (DB at 99, highest known migration is 2).

---

## Scenario 7: Mid-Migration Failure — Rollback, No Partial Writes

**Setup**: Register a V2 migration whose `migrate()` method executes a valid first statement then throws an exception.

**Steps**:
1. Install APK.
2. Open app.

**Expected**:
- Error dialog appears.
- App closes.
- V2 is NOT present in `schema_migrations`.
- The schema is identical to its pre-V2 state (first statement rolled back).

---

## Unit Test Matrix (automated, no emulator)

| Test | What to verify |
|------|---------------|
| `freshInstall_appliesAllMigrations` | All migrations in registry run; all recorded in history |
| `existingV1_bootstrapsHistory` | Synthetic V1 record inserted; V1 DDL not re-executed |
| `alreadyApplied_skipsIdempotent` | Running runner twice with no new migrations changes nothing |
| `duplicateVersion_throwsMigrationException` | Exception thrown before any migration runs |
| `outOfOrder_throwsMigrationException` | Exception thrown; no partial writes |
| `dbAheadOfCode_throwsMigrationException` | Exception thrown; no changes |
| `migrationFailure_rollsBack` | Failed migration leaves DB in pre-migration state; history unchanged |
| `getHistory_returnsAllApplied` | Returns correct ordered list of applied entries |
