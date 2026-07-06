#!/usr/bin/env bash
# Show failed gate output from the latest harness checkpoint.
# Usage: ./show_build_log.sh [gate]   (default: all gates)
#        ./show_build_log.sh build
#        ./show_build_log.sh test

set -euo pipefail
: "${HARNESS_REPO_DIR:?HARNESS_REPO_DIR not set — is direnv loaded?}"

GATE="${1:-}"
DB="$(pwd)/.harness/checkpoints.db"

if [ ! -f "$DB" ]; then
  echo "No checkpoints DB found at $DB"
  exit 1
fi

"${HARNESS_REPO_DIR}/.venv/bin/python3" << PYEOF
import sqlite3, sys
sys.path.insert(0, "${HARNESS_REPO_DIR}/src")
from langgraph.checkpoint.serde.jsonplus import JsonPlusSerializer

conn = sqlite3.connect("${DB}")
row = conn.execute("SELECT thread_id FROM checkpoints ORDER BY rowid DESC LIMIT 1").fetchone()
if not row:
    print("No checkpoints found.")
    sys.exit(1)

thread_id = row[0]
print(f"Run: {thread_id}\n")

cp, cp_type = conn.execute(
    "SELECT checkpoint, type FROM checkpoints WHERE thread_id=? ORDER BY rowid DESC LIMIT 1",
    (thread_id,)
).fetchone()

serde = JsonPlusSerializer(allowed_msgpack_modules=True)
data = serde.loads_typed((cp_type, cp))
results = data.get("channel_values", {}).get("verification_results", [])

gate_filter = "${GATE}"
found = False
for vr in results:
    if gate_filter and vr.gate != gate_filter:
        continue
    status = "PASSED" if vr.passed else "FAILED"
    print(f"{'='*60}")
    print(f"Gate: {vr.gate}  [{status}]")
    print(f"{'='*60}")
    if vr.output:
        out = vr.output.strip()
        if len(out) > 4000:
            print("... (truncated, showing last 4000 chars) ...\n")
            out = out[-4000:]
        print(out)
    else:
        print("(no output)")
    print()
    found = True

if not found:
    print(f"No gate results found (gate filter: '{gate_filter or 'all'}').")
conn.close()
PYEOF
