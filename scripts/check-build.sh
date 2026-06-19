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

run_check() {
    local description="$1"
    local command="$2"
    local start_time=$(date +%s)

    if eval "$command" > /dev/null 2>&1; then
        local elapsed=$(( $(date +%s) - start_time ))
        echo "  PASS  $description (${elapsed}s)"
        PASSED=$((PASSED + 1))
    else
        local elapsed=$(( $(date +%s) - start_time ))
        echo "  FAIL  $description (${elapsed}s)"
        FAILED=$((FAILED + 1))
    fi
}

echo "=== Build Check ==="

run_check "Compile debug APK (assembleDebug)" "./gradlew assembleDebug"
run_check "Unit tests (testDebugUnitTest)" "./gradlew testDebugUnitTest"
run_check "Coverage gate (jacocoCoverageVerification)" "./gradlew jacocoCoverageVerification"
run_check "Android lint" "./gradlew lint"

echo ""
if [ "$FAILED" -eq 0 ]; then
    echo "RESULT: All $PASSED checks passed."
    exit 0
else
    echo "RESULT: $FAILED failed, $PASSED passed."
    exit 1
fi
