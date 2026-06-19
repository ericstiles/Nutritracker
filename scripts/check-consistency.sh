#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$PROJECT_DIR"

PASSED=0
FAILED=0
WARNINGS=0

SRC_DIR="app/src/main/java/com/nutritrack/app"

echo "=== Consistency Check ==="

# 1. Source packages vs CLAUDE.md project structure
echo ""
echo "Checking source package documentation..."
if [ -f "CLAUDE.md" ]; then
    UNDOCUMENTED=""
    for pkg_dir in "$SRC_DIR"/*/; do
        [ -d "$pkg_dir" ] || continue
        PKG_NAME=$(basename "$pkg_dir")
        if ! grep -q "$PKG_NAME/" "CLAUDE.md" 2>/dev/null; then
            UNDOCUMENTED="$UNDOCUMENTED\n        - $PKG_NAME/"
        fi
    done

    if [ -n "$UNDOCUMENTED" ]; then
        echo "  FAIL  Undocumented source packages:"
        echo -e "$UNDOCUMENTED"
        FAILED=$((FAILED + 1))
    else
        echo "  PASS  All source packages documented in CLAUDE.md"
        PASSED=$((PASSED + 1))
    fi
else
    echo "  FAIL  CLAUDE.md not found"
    FAILED=$((FAILED + 1))
fi

# 2. Test command accuracy
echo ""
echo "Checking CLAUDE.md test command..."
if grep -q "testDebugUnitTest" "CLAUDE.md" 2>/dev/null; then
    echo "  PASS  Test command (testDebugUnitTest) documented"
    PASSED=$((PASSED + 1))
else
    echo "  FAIL  Test command not found in CLAUDE.md"
    FAILED=$((FAILED + 1))
fi

# 3. DB_VERSION vs migration count
echo ""
echo "Checking DB_VERSION consistency..."
DB_FILE="$SRC_DIR/db/NutriTrackDatabase.java"
REGISTRY_FILE="$SRC_DIR/db/MigrationRegistry.java"
MIGRATIONS_DIR="$SRC_DIR/db/migrations"

if [ -f "$DB_FILE" ] && [ -f "$REGISTRY_FILE" ]; then
    DB_VERSION=$(sed -n 's/.*DB_VERSION = \([0-9]*\).*/\1/p' "$DB_FILE")
    MIGRATION_COUNT=$(find "$MIGRATIONS_DIR" -name "V*.java" 2>/dev/null | wc -l | tr -d '[:space:]')

    if [ "$DB_VERSION" = "$MIGRATION_COUNT" ]; then
        echo "  PASS  DB_VERSION ($DB_VERSION) matches migration count ($MIGRATION_COUNT)"
        PASSED=$((PASSED + 1))
    else
        echo "  FAIL  DB_VERSION=$DB_VERSION but $MIGRATION_COUNT migration files found"
        FAILED=$((FAILED + 1))
    fi
else
    echo "  WARN  Database files not found — skipping migration check"
    WARNINGS=$((WARNINGS + 1))
fi

# 4. SQLite tables documented
echo ""
echo "Checking SQLite table documentation..."
if [ -f "CLAUDE.md" ]; then
    TABLES_IN_CODE=$(grep -rh "CREATE TABLE" "$MIGRATIONS_DIR"/ 2>/dev/null | sed -n 's/.*CREATE TABLE[^"]*"\([^"]*\)".*/\1/p' | sort -u || true)
    # Also check for CREATE TABLE without quotes
    TABLES_NO_QUOTES=$(grep -rh "CREATE TABLE" "$MIGRATIONS_DIR"/ 2>/dev/null | sed -n 's/.*CREATE TABLE IF NOT EXISTS \([a-z_]*\).*/\1/p' | sort -u || true)
    ALL_TABLES=$(echo -e "$TABLES_IN_CODE\n$TABLES_NO_QUOTES" | sort -u | grep -v "^$" || true)

    UNDOC_TABLES=""
    while IFS= read -r table; do
        [ -z "$table" ] && continue
        if ! grep -q "$table" "CLAUDE.md" 2>/dev/null; then
            UNDOC_TABLES="$UNDOC_TABLES\n        - $table"
        fi
    done <<< "$ALL_TABLES"

    if [ -n "$UNDOC_TABLES" ]; then
        echo "  FAIL  Undocumented SQLite tables:"
        echo -e "$UNDOC_TABLES"
        FAILED=$((FAILED + 1))
    else
        echo "  PASS  All SQLite tables documented in CLAUDE.md"
        PASSED=$((PASSED + 1))
    fi
fi

# 5. TODO/FIXME scan
echo ""
echo "Scanning for TODO/FIXME comments..."
TODO_COUNT=$(grep -rn "TODO\|FIXME\|HACK\|XXX" app/src/ 2>/dev/null | grep -v ".class" | grep -cv "^$" 2>/dev/null || echo "0")
TODO_COUNT=$(echo "$TODO_COUNT" | tr -d '[:space:]')

if [ "$TODO_COUNT" -gt 0 ]; then
    echo "  WARN  Found $TODO_COUNT TODO/FIXME comments:"
    grep -rn "TODO\|FIXME\|HACK\|XXX" app/src/ 2>/dev/null | grep -v ".class" | head -10 | while IFS= read -r line; do
        echo "        $line"
    done
    WARNINGS=$((WARNINGS + 1))
else
    echo "  PASS  No TODO/FIXME comments found"
    PASSED=$((PASSED + 1))
fi

echo ""
if [ "$FAILED" -eq 0 ]; then
    if [ "$WARNINGS" -gt 0 ]; then
        echo "RESULT: All checks passed ($WARNINGS warnings)."
    else
        echo "RESULT: All checks passed."
    fi
    exit 0
else
    echo "RESULT: Consistency issues found. $FAILED failed, $PASSED passed."
    exit 1
fi
