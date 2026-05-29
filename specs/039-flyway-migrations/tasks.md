# Tasks: Database Schema Migration Management

**Input**: Design documents from `/specs/039-flyway-migrations/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓, contracts/ ✓, quickstart.md ✓

**Tests**: Included — TDD approach mandated by constitution (red-green-refactor).

**Organization**: Tasks grouped by user story for independent implementation and testing.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no shared dependencies)
- **[Story]**: Which user story this task belongs to

## Path Conventions

Android project layout:
- Source: `app/src/main/java/com/nutritrack/app/`
- Unit tests: `app/src/test/java/com/nutritrack/app/`

---

## Phase 1: Setup

**Purpose**: No new project setup needed. Verify JAVA_HOME is set to JDK 17 (required for Mockito compatibility) and confirm the test runner works.

- [ ] T001 Verify `./gradlew testDebugUnitTest` runs cleanly (zero failures) before any changes — establishes green baseline

---

## Phase 2: Foundational (Core Types — Blocking All User Stories)

**Purpose**: The `Migration` interface, `MigrationException`, and `MigrationHistoryEntry` are depended on by all three user stories and the MigrationRunner. Must be complete before any story work begins.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete.

- [ ] T002 [P] Create `Migration` interface (getVersion, getDescription, migrate) in `app/src/main/java/com/nutritrack/app/db/Migration.java` per contracts/migration-interfaces.md
- [ ] T003 [P] Create `MigrationException extends RuntimeException` (message + cause constructors) in `app/src/main/java/com/nutritrack/app/db/MigrationException.java` per contracts/migration-interfaces.md
- [ ] T004 [P] Create `MigrationHistoryEntry` POJO (int version, String description, String appliedAt) in `app/src/main/java/com/nutritrack/app/db/MigrationHistoryEntry.java`

**Checkpoint**: Core types in place — user story implementation can begin.

---

## Phase 3: User Story 1 — App Upgrades Without Data Loss (Priority: P1) 🎯 MVP

**Goal**: The migration runner applies pending migrations within transactions; data is never lost or corrupted on upgrade or fresh install.

**Independent Test**: Install app with data, upgrade to APK with runner, confirm all existing rows intact.

### Tests for User Story 1 (Write FIRST — must FAIL before implementing)

> **NOTE: Write these tests FIRST. Run `./gradlew testDebugUnitTest` and confirm they FAIL before writing any implementation.**

- [ ] T005 [US1] Write `MigrationRunnerTest` with failing tests for US1 scenarios in `app/src/test/java/com/nutritrack/app/db/MigrationRunnerTest.java`:
  - `freshInstall_appliesAllMigrationsInOrder` — runner with two migrations on empty DB applies both, both tables exist
  - `existingV1Install_bootstrapsHistory_skipsV1DDL` — runner on DB with food_entries but no schema_migrations inserts synthetic V1 record without running DDL again
  - `migrationFailure_rollsBackTransaction_historyUnchanged` — runner with a migration that throws leaves DB in pre-migration state; schema_migrations has no new row

### Implementation for User Story 1

- [ ] T006 [P] [US1] Create `V1InitialSchema` migration (extracts existing DDL from NutriTrackDatabase.createSchema) in `app/src/main/java/com/nutritrack/app/db/migrations/V1InitialSchema.java` — version=1, description="Initial schema", migrate() calls the three CREATE TABLE statements
- [ ] T007 [US1] Implement `MigrationRunner` with `runMigrations(SQLiteDatabase db)` in `app/src/main/java/com/nutritrack/app/db/MigrationRunner.java`:
  - `CREATE TABLE IF NOT EXISTS schema_migrations (version INTEGER PRIMARY KEY, description TEXT NOT NULL, applied_at TEXT NOT NULL)`
  - Bootstrap detection: schema_migrations empty AND food_entries exists → INSERT synthetic V1 row (skip V1 migrate() body)
  - For each pending migration (ascending version, skipping already-applied): `beginTransaction()` → `migration.migrate(db)` → INSERT history row → `setTransactionSuccessful()` → `endTransaction()` (catch all exceptions → endTransaction without setSuccessful → throw MigrationException)
  - Constructor accepts `List<Migration>` (injected from MigrationRegistry)
- [ ] T008 [US1] Update `NutriTrackDatabase.onCreate()` and `onUpgrade()` to delegate to `MigrationRunner.runMigrations(db)` in `app/src/main/java/com/nutritrack/app/db/NutriTrackDatabase.java`; inject `MigrationRegistry.getMigrations()` into runner constructor; remove `createSchema()` static method (now in V1InitialSchema)
- [ ] T009 [US1] Update `DatabaseProvider.getDatabase(Context)` to propagate `MigrationException` (no catch) in `app/src/main/java/com/nutritrack/app/db/DatabaseProvider.java`
- [ ] T010 [US1] Update `MainActivity.onCreate()` to catch `MigrationException` in `app/src/main/java/com/nutritrack/app/ui/MainActivity.java`: log full exception at ERROR level, show `AlertDialog` ("App failed to start. Please reinstall.", one "Close" button, `setCancelable(false)`, `finishAffinity()` on click), return without proceeding

**Checkpoint**: US1 independently testable — run `./gradlew testDebugUnitTest --tests "*.MigrationRunnerTest"` and verify all three US1 tests pass.

---

## Phase 4: User Story 2 — Migration History is Tracked (Priority: P2)

**Goal**: Applied migrations are recorded with version, description, and timestamp; the history is queryable by tests and diagnostics.

**Independent Test**: After app launch, query `schema_migrations` and verify correct rows with timestamps exist.

### Tests for User Story 2 (Write FIRST — must FAIL before implementing)

> **NOTE: Add these to `MigrationRunnerTest.java`. Run tests and confirm new tests FAIL before implementing.**

- [ ] T011 [US2] Add failing tests to `MigrationRunnerTest` in `app/src/test/java/com/nutritrack/app/db/MigrationRunnerTest.java`:
  - `getHistory_afterTwoMigrations_returnsBothInOrder` — apply V1 and V2, getHistory() returns list of size 2 ordered by version
  - `getHistory_beforeAnyMigrations_returnsEmptyList` — fresh runner before runMigrations() returns empty list
  - `historyEntry_hasNonNullTimestamp` — applied_at field is non-null and non-empty after migration

### Implementation for User Story 2

- [ ] T012 [US2] Add `getHistory(SQLiteDatabase db)` method to `MigrationRunner` in `app/src/main/java/com/nutritrack/app/db/MigrationRunner.java`: query `SELECT version, description, applied_at FROM schema_migrations ORDER BY version ASC`, return `List<MigrationHistoryEntry>`; return empty list if table does not exist

**Checkpoint**: US2 independently testable — run `./gradlew testDebugUnitTest --tests "*.MigrationRunnerTest"` and verify all US2 tests pass alongside US1 tests.

---

## Phase 5: User Story 3 — Adding a New Migration Requires No Changes to Existing Code (Priority: P3)

**Goal**: New migrations are registered in one place (`MigrationRegistry`); the runner validates for duplicates, out-of-order versions, and DB-ahead-of-code conditions at startup.

**Independent Test**: Add a new migration class + one registry line; confirm runner applies it and no other file changes needed.

### Tests for User Story 3 (Write FIRST — must FAIL before implementing)

> **NOTE: Write MigrationRegistryTest and add validation tests to MigrationRunnerTest. Confirm they FAIL before implementing.**

- [ ] T013 [P] [US3] Create `MigrationRegistryTest` with failing tests in `app/src/test/java/com/nutritrack/app/db/MigrationRegistryTest.java`:
  - `getMigrations_returnsNonEmptyList` — registry has at least one migration
  - `getMigrations_versionsAreStrictlyAscending` — each version > previous version
  - `getMigrations_noVersionDuplicates` — all versions are unique
- [ ] T014 [P] [US3] Add failing validation tests to `MigrationRunnerTest` in `app/src/test/java/com/nutritrack/app/db/MigrationRunnerTest.java`:
  - `duplicateVersions_throwsMigrationException_beforeAnyApplied` — two migrations with same version → MigrationException thrown, DB unchanged
  - `outOfOrderMigration_throwsMigrationException` — registered migration with version < max applied → MigrationException thrown
  - `dbAheadOfCode_throwsMigrationException` — schema_migrations has version 99, highest registered is 1 → MigrationException thrown

### Implementation for User Story 3

- [ ] T015 [US3] Create `MigrationRegistry` in `app/src/main/java/com/nutritrack/app/db/MigrationRegistry.java`: static `getMigrations()` returns `Arrays.asList(new V1InitialSchema())` — ordered by version; this is the only file modified when adding new migrations
- [ ] T016 [US3] Add pre-flight validation to `MigrationRunner.runMigrations()` in `app/src/main/java/com/nutritrack/app/db/MigrationRunner.java` (runs before any migration is applied):
  - Duplicate version check: if any two registered migrations share a version → throw `MigrationException("Duplicate migration version: X")`
  - DB-ahead-of-code check: if `MAX(version) FROM schema_migrations` > max registered version → throw `MigrationException("Database version X exceeds highest known migration Y")`
  - Out-of-order check: for each pending migration (not in applied set), if `migration.version < maxAppliedVersion` → throw `MigrationException("Out-of-order migration version: X (max applied: Y)")`
- [ ] T017 [US3] Update `NutriTrackDatabase` constructor to use `MigrationRegistry.getMigrations()` (injected into runner) in `app/src/main/java/com/nutritrack/app/db/NutriTrackDatabase.java` — confirm no other file needs editing when a new migration is added to registry

**Checkpoint**: US3 independently testable — run `./gradlew testDebugUnitTest` and verify all tests pass; add a dummy V2 migration to registry and confirm it runs without touching any other file.

---

## Phase 6: Polish & Cross-Cutting Concerns

- [ ] T018 Run full unit test suite and confirm zero failures: `JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home ./gradlew testDebugUnitTest`
- [ ] T019 Run Android lint and confirm no new errors: `./gradlew lint`
- [ ] T020 [P] Verify quickstart.md Scenario 1 (fresh install) manually on emulator — open app, query schema_migrations via adb, confirm V1 row exists with timestamp
- [ ] T021 [P] Verify quickstart.md Scenario 2 (existing V1 upgrade) manually on emulator — install old APK, add data, install new APK, confirm data intact and V1 bootstrapped

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — establishes baseline
- **Foundational (Phase 2)**: Depends on Phase 1 — BLOCKS all user stories
- **US1 (Phase 3)**: Depends on Foundational
- **US2 (Phase 4)**: Depends on US1 (getHistory uses the same runner built in US1)
- **US3 (Phase 5)**: Depends on Foundational; MigrationRegistry and validation are independent of US1/US2 runner methods, but MigrationRunner must exist (T007)
- **Polish (Phase 6)**: Depends on all user stories complete

### User Story Dependencies

- **US1 (P1)**: After Foundational — no story dependencies
- **US2 (P2)**: After US1 — adds getHistory to the runner already built for US1
- **US3 (P3)**: After Foundational and T007 (MigrationRunner exists) — validation and registry can be added independently

### Within Each User Story

1. Write failing tests FIRST — run and verify they fail
2. Implement minimum code to make them pass
3. Run tests — verify green
4. Proceed to next story

### Parallel Opportunities (Phase 2)

```
# T002, T003, T004 all touch different files — run in parallel:
Task: Create Migration.java
Task: Create MigrationException.java
Task: Create MigrationHistoryEntry.java
```

---

## Parallel Example: User Story 3 Tests

```
# T013 and T014 touch different test files — run in parallel:
Task: Create MigrationRegistryTest.java (T013)
Task: Add validation tests to MigrationRunnerTest.java (T014)
```

---

## Implementation Strategy

### MVP (User Story 1 Only)

1. Phase 1: Baseline check
2. Phase 2: Core types (T002–T004)
3. Phase 3: US1 — runner applies migrations safely, error dialog shown on failure
4. **STOP and VALIDATE**: `./gradlew testDebugUnitTest`, deploy and verify on emulator
5. US1 delivers the core data-safety guarantee

### Incremental Delivery

1. Phase 1–2 → Foundation (types ready)
2. Phase 3 → US1: data-safe migrations with error dialog (MVP)
3. Phase 4 → US2: history queryable (adds getHistory)
4. Phase 5 → US3: open/closed extension + validation (full feature complete)
5. Phase 6 → Polish and manual verification

---

## Notes

- `JAVA_HOME` must point to JDK 17 for Mockito compatibility (`/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home`)
- Tests in `MigrationRunnerTest` use an in-memory or temp-file SQLite database — no emulator needed for unit tests
- `DB_VERSION` in `NutriTrackDatabase` stays at 1; the runner manages schema versioning via `schema_migrations` internally
- All error-path tests (duplicate, out-of-order, DB-ahead, rollback) must confirm schema_migrations is unchanged after the exception
