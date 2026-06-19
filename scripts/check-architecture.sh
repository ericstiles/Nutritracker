#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$PROJECT_DIR"

if [ -z "${JAVA_HOME:-}" ]; then
    if command -v jenv > /dev/null 2>&1; then
        export JAVA_HOME="$(jenv prefix 17.0.19 2>/dev/null || jenv javahome 2>/dev/null || echo "")"
    fi
fi

PASSED=0
FAILED=0

echo "=== Architecture Check ==="

# 1. ArchUnit tests
echo ""
echo "Running ArchUnit tests..."
if ./gradlew testDebugUnitTest --tests "com.nutritrack.app.ArchitectureTest" > /dev/null 2>&1; then
    echo "  PASS  ArchUnit SOLID enforcement"
    PASSED=$((PASSED + 1))
else
    echo "  FAIL  ArchUnit SOLID enforcement"
    FAILED=$((FAILED + 1))
fi

# 2. DB_VERSION matches migration count
echo ""
echo "Checking DB_VERSION consistency..."
DB_FILE="app/src/main/java/com/nutritrack/app/db/NutriTrackDatabase.java"
REGISTRY_FILE="app/src/main/java/com/nutritrack/app/db/MigrationRegistry.java"
MIGRATIONS_DIR="app/src/main/java/com/nutritrack/app/db/migrations"

if [ -f "$DB_FILE" ] && [ -f "$REGISTRY_FILE" ]; then
    DB_VERSION=$(sed -n 's/.*DB_VERSION = \([0-9]*\).*/\1/p' "$DB_FILE")
    MIGRATION_FILE_COUNT=$(find "$MIGRATIONS_DIR" -name "V*.java" 2>/dev/null | wc -l | tr -d '[:space:]')
    REGISTRY_COUNT=$(grep -c "new V[0-9]" "$REGISTRY_FILE" 2>/dev/null || echo "0")

    if [ "$DB_VERSION" = "$MIGRATION_FILE_COUNT" ] && [ "$DB_VERSION" = "$REGISTRY_COUNT" ]; then
        echo "  PASS  DB_VERSION ($DB_VERSION) matches migration file count ($MIGRATION_FILE_COUNT) and registry count ($REGISTRY_COUNT)"
        PASSED=$((PASSED + 1))
    else
        echo "  FAIL  DB_VERSION=$DB_VERSION, migration files=$MIGRATION_FILE_COUNT, registry entries=$REGISTRY_COUNT"
        FAILED=$((FAILED + 1))
    fi
else
    echo "  FAIL  Database or MigrationRegistry file not found"
    FAILED=$((FAILED + 1))
fi

# 3. Forbidden imports check
echo ""
echo "Checking forbidden imports..."
FORBIDDEN_FOUND=0

UI_TO_DB=$(grep -rn "import com.nutritrack.app.db" app/src/main/java/com/nutritrack/app/ui/ 2>/dev/null | grep -v "//.*import" || true)
if [ -n "$UI_TO_DB" ]; then
    echo "  FAIL  ui/ imports from db/ directly:"
    echo "$UI_TO_DB" | while IFS= read -r line; do echo "        $line"; done
    FORBIDDEN_FOUND=1
fi

SERVICE_TO_UI=$(grep -rn "import com.nutritrack.app.ui" app/src/main/java/com/nutritrack/app/service/ 2>/dev/null | grep -v "//.*import" || true)
if [ -n "$SERVICE_TO_UI" ]; then
    echo "  FAIL  service/ imports from ui/:"
    echo "$SERVICE_TO_UI" | while IFS= read -r line; do echo "        $line"; done
    FORBIDDEN_FOUND=1
fi

REPO_TO_UI=$(grep -rn "import com.nutritrack.app.ui" app/src/main/java/com/nutritrack/app/repository/ 2>/dev/null | grep -v "//.*import" || true)
if [ -n "$REPO_TO_UI" ]; then
    echo "  FAIL  repository/ imports from ui/:"
    echo "$REPO_TO_UI" | while IFS= read -r line; do echo "        $line"; done
    FORBIDDEN_FOUND=1
fi

if [ "$FORBIDDEN_FOUND" -eq 0 ]; then
    echo "  PASS  No forbidden cross-layer imports"
    PASSED=$((PASSED + 1))
else
    FAILED=$((FAILED + 1))
fi

echo ""
if [ "$FAILED" -eq 0 ]; then
    echo "RESULT: All $PASSED checks passed."
    exit 0
else
    echo "RESULT: $FAILED failed, $PASSED passed."
    exit 1
fi
