# Research: Database Schema Migration Management

**Branch**: `039-flyway-migrations` | **Date**: 2026-05-28

## Decision 1: Do Not Use a Flyway Library — Hand-Roll the Runner

**Decision**: Implement a custom migration runner from scratch. No Flyway library will be used.

**Rationale**: Flyway is fundamentally JDBC-based and has no `android.database.sqlite` adapter. GitHub issue #76 ("SQLite & Android support") was opened in 2013 and closed without resolution. The only workaround — SQLDroid (a JDBC shim over Android SQLite) — is poorly maintained and produces incorrect behavior with Flyway (misreports SQLite version as `0.0`, issue #2409). No `flyway-android` Maven artifact exists. Room migrations (the other mainstream option) require migrating away from `SQLiteOpenHelper`, which the spec explicitly defers as a library choice.

**Alternatives considered**:
- SQLDroid + flyway-core — brittle shim, large footprint, active bugs
- Room migrations — requires ORM adoption, out of scope for this feature
- droid-migrate / Android-Migrator — unmaintained community projects, not suitable for production

---

## Decision 2: Static Migration List for Registration

**Decision**: Each migration is a Java class implementing a `Migration` interface. All migrations are registered in a single `MigrationRegistry` class as an ordered `List<Migration>`.

**Rationale**: Android has no classpath scanning at runtime. Annotation processors can generate static lists at compile time but add build complexity without benefit for a migration count typical in mobile apps (tens, not hundreds). A static list is readable, auditable, trivially testable, and mirrors what Flyway does internally after its discovery phase.

**Alternatives considered**:
- Assets-folder `.sql` files — no Java API access in migrations, harder to unit-test, no conditional logic
- Annotation-based discovery — build complexity without payoff on Android's class-loading model

---

## Decision 3: Out-of-Order Detection via Max Applied Version

**Decision**: On runner startup, query `MAX(version) FROM schema_migrations` to get `maxAppliedVersion`. For each registered migration not present in history, if `migration.version < maxAppliedVersion`, throw `MigrationException` immediately before applying anything.

**Rationale**: Matches Flyway's `outOfOrder=false` default. Simple O(n) scan. Catches the dangerous case where a developer ships a backfilled migration that alters a table after newer migrations have already assumed its absence. Especially critical on mobile where database state cannot be rolled back server-side.

**Alternatives considered**:
- Silently skip out-of-order migrations — masks developer error
- Apply them in version order — undefined behavior when later migrations assumed the earlier ones hadn't run
- Checksum validation — orthogonal, does not replace order checking

---

## Decision 4: Error Dialog via Activity Context Catch

**Decision**: `MigrationRunner` throws `MigrationException extends RuntimeException` on any failure. `DatabaseProvider.getDatabase()` propagates it without catching. `MainActivity.onCreate()` calls `DatabaseProvider.getDatabase(this)` inside a try-catch, and on `MigrationException` shows an `AlertDialog` with the message "App failed to start. Please reinstall." and a single "Close" button that calls `finishAffinity()`. The full exception is also written to the system log.

**Rationale**: `AlertDialog.Builder` requires an Activity context. Migration errors cannot be shown from `Application.onCreate()` or from within `SQLiteOpenHelper` directly. `MainActivity` is the launcher activity and already the first place user-visible initialization occurs; it is the natural place to own this error state. This avoids the `SYSTEM_ALERT_WINDOW` permission required for window-manager overlays.

**Alternatives considered**:
- `WindowManager.TYPE_APPLICATION_OVERLAY` — requires `SYSTEM_ALERT_WINDOW` permission, disproportionate
- Crash with uncaught exception handler — poor UX, no actionable message for user
- Dedicated `SplashActivity` — would work, but adds an extra activity for a function `MainActivity` can handle directly

---

## Decision 5: Bootstrap Existing V1 Installations

**Decision**: `MigrationRunner.runMigrations()` begins with `CREATE TABLE IF NOT EXISTS schema_migrations (...)`. It then checks whether `schema_migrations` is empty AND `food_entries` exists. If both conditions are true, the device has the V1 schema already applied (pre-migration-runner install). In this case, a synthetic V1 history record is inserted — the V1 `Migration.migrate()` body is NOT executed (the schema already exists). All subsequent registered migrations then run normally.

**Rationale**: This is Flyway's "baseline" concept applied to Android. `food_entries` is the definitive V1 fingerprint (created in the very first version of the app and present on all existing installs). Inserting a synthetic record without running DDL avoids "table already exists" errors. `CREATE TABLE IF NOT EXISTS` for `schema_migrations` itself is idempotent, safe to run on every startup.

**Alternatives considered**:
- `PRAGMA user_version` as sole version source — single integer, no per-migration audit trail
- Destructive migration / recreate from scratch — loses user data, unacceptable
- Requiring users to reinstall — unacceptable UX
