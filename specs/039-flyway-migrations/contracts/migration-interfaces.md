# Interface Contracts: Migration System

**Branch**: `039-flyway-migrations` | **Date**: 2026-05-28

These contracts define the public-facing Java interfaces that the migration system exposes. All implementation classes must satisfy these contracts.

---

## `Migration` Interface

```java
package com.nutritrack.app.db;

import android.database.sqlite.SQLiteDatabase;

public interface Migration {

    /** Monotonically increasing version number. No duplicates. No gaps required. */
    int getVersion();

    /** Short human-readable label stored in migration history. */
    String getDescription();

    /**
     * Applies this migration to the given database.
     * Called inside an open transaction — do not BEGIN/COMMIT/ROLLBACK.
     * Throw any exception to signal failure; the transaction will be rolled back.
     */
    void migrate(SQLiteDatabase db);
}
```

**Contract rules:**
- `getVersion()` MUST return the same value on every call (pure).
- `getDescription()` MUST return a non-null, non-empty string.
- `migrate()` MUST NOT call `db.beginTransaction()`, `db.setTransactionSuccessful()`, or `db.endTransaction()`.
- `migrate()` MAY throw any `RuntimeException` or checked exception to signal failure.

---

## `MigrationRunner` Contract

```java
package com.nutritrack.app.db;

import android.database.sqlite.SQLiteDatabase;
import java.util.List;

public class MigrationRunner {

    /**
     * Ensures schema_migrations table exists, runs all pending registered
     * migrations in ascending version order, and records each one on success.
     *
     * @throws MigrationException if: duplicate versions detected, out-of-order
     *   migration detected, DB version exceeds known migrations, or any
     *   migration's migrate() throws.
     */
    public void runMigrations(SQLiteDatabase db);

    /**
     * Returns all rows from schema_migrations as an ordered list,
     * ascending by version. Returns empty list if table has no rows.
     * Safe to call at any time after runMigrations() succeeds.
     */
    public List<MigrationHistoryEntry> getHistory(SQLiteDatabase db);
}
```

**Contract rules:**
- `runMigrations()` MUST complete atomically per migration — either the migration is fully applied and recorded, or neither change is committed.
- `runMigrations()` MUST be idempotent when no new migrations exist (calling it twice with no new migrations changes nothing).
- `runMigrations()` MUST NOT apply any migration if the pre-flight validation fails.
- `getHistory()` MUST NOT throw; if `schema_migrations` does not exist, return an empty list.

---

## `MigrationRegistry` Contract

```java
package com.nutritrack.app.db;

import java.util.List;

public class MigrationRegistry {

    /**
     * Returns the ordered list of all known migrations, ascending by version.
     * This list is the single source of truth for what migrations exist.
     * Adding a new migration = adding one entry here; no other file changes required.
     */
    public static List<Migration> getMigrations();
}
```

**Contract rules:**
- The returned list MUST be ordered by `getVersion()` ascending.
- No two entries may share the same `getVersion()` value.
- The list is static — determined at compile time.

---

## `MigrationException` Contract

```java
package com.nutritrack.app.db;

public class MigrationException extends RuntimeException {
    public MigrationException(String message);
    public MigrationException(String message, Throwable cause);
}
```

**Usage rules:**
- Thrown by `MigrationRunner` only — never by individual `Migration` implementations.
- The `message` is human-readable and suitable for display in an error dialog.
- The `cause` (if present) is logged to the system log; it is NOT shown to the user.

---

## Error Dialog Contract (UI layer)

The Activity that first opens the database (currently `MainActivity`) MUST:

1. Wrap `DatabaseProvider.getDatabase(context)` in a try-catch for `MigrationException`.
2. On catch: log the full exception to the system log at ERROR level.
3. Show an `AlertDialog` with:
   - Title: none (or app name)
   - Message: "App failed to start. Please reinstall."
   - One button: "Close" — calls `finishAffinity()` on click.
   - `setCancelable(false)` — dialog cannot be dismissed without pressing Close.
4. NOT proceed with normal Activity initialization after catching the exception.
