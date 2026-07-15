# Using Pi as a Harness/Orchestrator for Beads Issue `ww-app-claude-v1p`

Below is a compact, practical workflow showing how you can use the **Pi CLI tool (this very coding‑assistant harness) together with beads (`bd`) to claim, implement, and close an issue—using only non-interactive Pi commands where helpful.

## 1️⃣ Claim the Issue
```bash
# Atomically take ownership of V1P in the local Dolt DB (beads)
bd update ww-app-claude-v1p --claim

# Verify claim & see full description (optional but recommended)
bd show ww-app-claude-v1p > /tmp/v1p_desc.txt
```

## 2️⃣ Orchestrate Implementation with Pi
You have two main ways to drive Pi:

### A. Interactive Session – good for exploratory/iterative work  
Keep this session open; use built‑in tools (`read`, `bash`, `edit`, `write`) to:
- Examine project files referenced in the bead description,
- Implement required changes (e.g., seed food list from a test Google Sheet on first launch),
- Run tests/builds via `./gradlew ...` commands.

**Tip:** Periodically sync state with beads if work spans multiple sittings:
```bash
bd update ww-app-claude-v1p --comment "Progress: …"
```

### B. Non‑interactive / One-shot Mode (useful for scripting or CI)  
Run Pi in “print” mode to execute a single prompt and exit, capturing logs:

```bash
pi -p "$(cat <<'EOF'
# ==== Orchestration script for V1P ====
# 1. Read bead description
DESC=$(bd show ww-app-claude-v1p)
echo "=== Bead Description ==="
echo "$DESC"

# 2. Example: implement seeding (placeholder – replace with real steps)
if [[ ! -f app/src/main/java/com/example/wwapp/FoodSeedUtil.kt ]]; then
    mkdir -p app/src/main/java/com/example/wwapp
    cat > app/src/main/java/com/example/wwapp/FoodSeedUtil.kt <<'KOTLIN'
package com.example.wwapp

object FoodSeedUtil {
    fun seedFromSheetIfEmpty(context: Context) { /* TODO */ }
}
KOTLIN
    echo "Created stub FoodSeedUtil.kt"
fi

# 3. Run a quick test to verify syntax (adjust as needed)
./gradlew :app:compileDebugKotlin --quiet || {
    echo "Compilation failed – check generated code."
    exit 1
}

# 4. Report back (you could also amend the issue comment via bd update …)
echo "V1P implementation stub completed. Remember to replace with real logic and run full test suite."
EOF
)" --mode text 2>&1 | tee v1p_run.log
```

- `--print` (`-p`) makes Pi process the prompt once and exit (non-interactive).  
- You can embed any amount of bash/file/tool commands inside the heredoc; Pi will execute them using its built‑in tools as needed. Adjust actual implementation steps per your architecture (reading a Google Sheet, parsing CSV, inserting into Room DB, etc.).

## 3️⃣ Update Issue Status & Push Changes
After you have working code and tests pass:
```bash
# Mark issue as done (or add final comment if more work remains)
bd close ww-app-claude-v1p    # or: bd update ww-app-claude-v1p --comment "Done"

# Push all changes per project policy (mandatory before considering work complete)
git pull --rebase
git push
git status   # Must show “up to date with origin”
```

> **Per PROJECT RULES:** Work is NOT complete until `git push` succeeds. Never stop before pushing; resolve any push failures and retry until it succeeds.

## Why This Works as a Harness/Orchestrator
- Pi provides the programmable, tool‑rich environment (`read`, `bash`, `edit`, `write`) to **inspect** and **modify** code based on bead descriptions.
- Beads (`bd`) remains the source of truth for issue state (claim/comment/close) and syncs via Dolt/Git under `.beads/` and refs/…
- By wrapping Pi calls in shell scripts or using its non‑interactive mode, you turn prompt‑driven AI assistance into a reproducible orchestration step—ideal for batch processing or CI integration.

---
