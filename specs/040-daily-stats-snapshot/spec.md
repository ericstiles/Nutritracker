# Feature Specification: Daily Stats Snapshot — Database Schema

**Feature Branch**: `040-daily-stats-snapshot`  
**Created**: 2026-05-29  
**Status**: Draft  
**Input**: User description: "daily stats snapshot: capture optional daily values including weight, TDEE calorie goal, macro targets (protein, fat, carbs), and fiber goal per day — schema only"

## Scope

This feature adds the database schema for daily stats snapshots. It does not include any UI, repository layer, or data access code. The goal is to get the table in place so future features can build on top of it.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Daily Snapshot Table Exists After Migration (Priority: P1)

A developer (or future feature) can write and read daily snapshot records from the database after the app is installed or upgraded. The table supports one optional record per date, with all value columns nullable.

**Why this priority**: The table must exist before any UI or logic can be built. This is the only deliverable for this spec.

**Independent Test**: Can be fully tested by running the migration against an in-memory database and asserting the table and all expected columns exist with the correct constraints.

**Acceptance Scenarios**:

1. **Given** a fresh install, **When** migrations run, **Then** a `daily_snapshots` table exists with columns: `date`, `weight_lbs`, `calorie_goal`, `protein_goal_g`, `fat_goal_g`, `carbs_goal_g`, `fiber_goal_g`.
2. **Given** the `daily_snapshots` table exists, **When** a row is inserted with only `date` and `weight_lbs` set, **Then** the row is accepted and all other columns are NULL.
3. **Given** the `daily_snapshots` table exists, **When** two rows with the same `date` are inserted, **Then** the second insert is rejected (date is the primary key).
4. **Given** an existing V1 install being upgraded, **When** migrations run, **Then** the `daily_snapshots` table is added without affecting existing tables.

---

### Edge Cases

- All value columns (weight, goals) must accept NULL — no NOT NULL constraints on any value column.
- The `date` column is the primary key; duplicate dates must be rejected at the schema level.
- The migration must be reversible in principle — no data from other tables is modified.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST create a `daily_snapshots` table via a versioned migration (V2).
- **FR-002**: The table MUST have `date` (text, ISO format `YYYY-MM-DD`) as its primary key.
- **FR-003**: The table MUST have a nullable `weight_lbs` column (real number).
- **FR-004**: The table MUST have a nullable `calorie_goal` column (integer).
- **FR-005**: The table MUST have nullable macro goal columns: `protein_goal_g`, `fat_goal_g`, `carbs_goal_g` (real numbers).
- **FR-006**: The table MUST have a nullable `fiber_goal_g` column (real number).
- **FR-007**: The migration MUST be registered in the migration registry so it runs automatically on install and upgrade.
- **FR-008**: All existing tables (`food_entries`, `workout_entries`, `food_list`, `schema_migrations`) MUST be unaffected by this migration.

### Key Entities

- **DailySnapshot** (maps to `daily_snapshots` table): One row per calendar date. Columns: `date` TEXT PK, `weight_lbs` REAL nullable, `calorie_goal` INTEGER nullable, `protein_goal_g` REAL nullable, `fat_goal_g` REAL nullable, `carbs_goal_g` REAL nullable, `fiber_goal_g` REAL nullable.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: After migration, `daily_snapshots` table exists and all 7 columns are present — verified by schema inspection.
- **SC-002**: A row can be inserted with only `date` populated; all other columns default to NULL — verified by insert + select.
- **SC-003**: Inserting two rows with the same date fails with a constraint error — verified by test.
- **SC-004**: All pre-existing tables remain intact and queryable after the migration runs — verified by post-migration table existence checks.

## Assumptions

- This is a schema-only deliverable. No DAO, repository, or UI code is included.
- The migration is numbered V2; V1 is the existing initial schema.
- Future features will add the data access layer and UI on top of this table.
- No index on `date` is needed beyond the primary key constraint (single-row lookups by exact date).
