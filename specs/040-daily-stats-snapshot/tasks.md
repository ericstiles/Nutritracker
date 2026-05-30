# Tasks: Daily Stats Snapshot — Database Schema

**Input**: Design documents from `/specs/040-daily-stats-snapshot/`  
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, quickstart.md ✅

**TDD**: Required by project constitution — tests MUST be written and verified to FAIL before implementation.

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Verify existing migration infrastructure is in place — no new setup required.

- [x] T001 Confirm `Migration.java`, `MigrationRunner.java`, `MigrationRegistry.java`, and `V1InitialSchema.java` exist in `app/src/main/java/com/nutritrack/app/db/`

> All infrastructure is already in place from feature 039. Proceed directly to implementation.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: No foundational work required — `MigrationRunner` and `MigrationRegistry` are the existing foundation. This phase is satisfied by Phase 1 confirmation.

**Checkpoint**: Foundation confirmed — proceed to User Story 1.

---

## Phase 3: User Story 1 — Daily Snapshot Table Exists After Migration (Priority: P1) 🎯 MVP

**Goal**: Add `daily_snapshots` table to the SQLite database via a V2 versioned migration, registered so it runs automatically on install and upgrade.

**Independent Test**: Run `./gradlew testDebugUnitTest` — all tests in `V2DailySnapshotMigrationTest` pass; all pre-existing tests remain green.

### Tests for User Story 1 (TDD — write FIRST, verify FAIL before implementation)

- [ ] T002 [US1] Write `V2DailySnapshotMigrationTest.java` in `app/src/test/java/com/nutritrack/app/db/` with the following test methods (all must FAIL before T003):
  - `tableExistsAfterMigration` — assert `daily_snapshots` table present after running all migrations
  - `allSevenColumnsExist` — assert columns: `date`, `weight_lbs`, `calorie_goal`, `protein_goal_g`, `fat_goal_g`, `carbs_goal_g`, `fiber_goal_g` (exactly 7)
  - `insertWithOnlyDateSucceeds` — insert row with only `date`, assert all other columns are NULL
  - `insertWithAllFieldsSucceeds` — insert full row, assert all values retrieved correctly
  - `duplicateDateRejected` — insert same date twice, assert `SQLiteConstraintException`
  - `zeroGoalStoredAsZeroNotNull` — insert `calorie_goal = 0`, assert not null and equals 0
  - `existingTablesUnaffectedByMigration` — assert `food_entries`, `workout_entries`, `food_list`, `schema_migrations` all exist after V2 runs; assert `schema_migrations` has 2 rows

### Implementation for User Story 1

- [ ] T003 [US1] Create `V2DailySnapshot.java` in `app/src/main/java/com/nutritrack/app/db/migrations/` implementing `Migration` interface:
  - `getVersion()` returns `2`
  - `getDescription()` returns `"Add daily_snapshots table"`
  - `migrate()` executes: `CREATE TABLE daily_snapshots (date TEXT PRIMARY KEY, weight_lbs REAL, calorie_goal INTEGER, protein_goal_g REAL, fat_goal_g REAL, carbs_goal_g REAL, fiber_goal_g REAL)`
  - Verify tests from T002 now pass (GREEN)

- [ ] T004 [US1] Update `MigrationRegistry.java` in `app/src/main/java/com/nutritrack/app/db/` — add `new V2DailySnapshot()` as the second entry in `getMigrations()` after `new V1InitialSchema()`

- [ ] T005 [US1] Update `MigrationRegistryTest.java` in `app/src/test/java/com/nutritrack/app/db/` — update `getMigrations_isNonEmpty` and add assertion that `migrations.size() == 2` and second migration has version 2 and description `"Add daily_snapshots table"`

**Checkpoint**: Run `./gradlew testDebugUnitTest` — all tests GREEN. `daily_snapshots` table confirmed via `V2DailySnapshotMigrationTest`.

---

## Phase 4: Polish & Cross-Cutting Concerns

- [ ] T006 Run full unit test suite: `JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home ./gradlew testDebugUnitTest` — confirm all pre-existing tests still pass (no regressions in DAO, repository, or migration runner tests)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: Verify existing files — no blocking work
- **Phase 2 (Foundational)**: Satisfied by Phase 1 confirmation
- **Phase 3 (US1)**: T002 → T003 → T004 → T005 (sequential — each builds on previous)
- **Phase 4 (Polish)**: Depends on all Phase 3 tasks complete

### Within User Story 1

```
T002 (write tests, verify RED)
  → T003 (create V2DailySnapshot — tests go GREEN)
    → T004 (register in MigrationRegistry)
      → T005 (update MigrationRegistryTest)
        → T006 (full test suite)
```

---

## Implementation Strategy

### MVP (only one story — complete it fully)

1. Confirm infrastructure (T001)
2. Write tests, verify they FAIL (T002)
3. Create migration class (T003)
4. Register migration (T004)
5. Update registry test (T005)
6. Full test suite (T006)

Total tasks: 6 (1 already complete, 5 to implement)

---

## Notes

- TDD is non-negotiable per project constitution — T002 tests MUST fail before T003 is written
- Use `SQLiteDatabase.create(null)` (in-memory Robolectric) — same pattern as all other DB tests
- `JAVA_HOME` must be JDK 17 for Robolectric compatibility: `/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home`
- After `android-lint` runs automatically post-implement (extension hook), confirm no new errors introduced
