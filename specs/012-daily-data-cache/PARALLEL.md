# Running Tasks in Parallel

## How to Run [P] Tasks Simultaneously

Tasks marked `[P]` in `tasks.md` operate on different files with no shared dependencies — they are safe to run in parallel.

---

## Option 1: Multiple Terminal Tabs (Recommended)

Open a new terminal tab for each parallel task. Run `claude` in each tab and give it a specific task.

```bash
# Tab 1 — T002
claude
# prompt: "Implement T002: Write failing test DailyCacheEntryTest in app/src/test/java/com/nutritrack/app/cache/DailyCacheEntryTest.java ..."

# Tab 2 — T004
claude
# prompt: "Implement T004: Create CacheState.java enum in app/src/main/java/com/nutritrack/app/cache/CacheState.java with values LOADING, READY, DIRTY, ERROR"

# Tab 3 — T005
claude
# prompt: "Implement T005: Create DailyDataLoadCallback.java interface in app/src/main/java/com/nutritrack/app/cache/DailyDataLoadCallback.java ..."
```

Wait for all tabs to finish before starting the tasks that depend on them (T009, T010, T011).

---

## Option 2: Non-Interactive Background Execution

Use `claude --print` with `&` to launch background jobs:

```bash
claude --print "Implement T004: Create CacheState.java enum in app/src/main/java/com/nutritrack/app/cache/CacheState.java with values LOADING, READY, DIRTY, ERROR" &
claude --print "Implement T005: Create DailyDataLoadCallback.java interface in app/src/main/java/com/nutritrack/app/cache/DailyDataLoadCallback.java with methods onLoaded(DailyCacheEntry entry) and onError(String date, Exception e)" &
claude --print "Implement T006: Create SyncOperationType.java enum in app/src/main/java/com/nutritrack/app/cache/SyncOperationType.java with values ADD, EDIT, DELETE" &
claude --print "Implement T007: Create SyncFailureCallback.java interface in app/src/main/java/com/nutritrack/app/cache/SyncFailureCallback.java with method onSyncFailed(String date, SyncOperationType operationType)" &
claude --print "Implement T008: Create DailyData.java in app/src/main/java/com/nutritrack/app/model/DailyData.java — immutable with fields String date, DailyTotals totals, List<SheetEntry> entries; constructor copies entries to unmodifiable list" &
wait
echo "All parallel tasks complete. Now run T009, T010, T011 sequentially."
```

---

## Option 3: Git Worktrees (If Tasks Touch Shared Files)

For tasks that might edit the same file, use git worktrees to give each Claude instance an isolated copy:

```bash
# Create isolated worktrees from the current branch
git worktree add ../ww-cache-t002 012-daily-data-cache
git worktree add ../ww-cache-t003 012-daily-data-cache

# Run Claude in each worktree
cd ../ww-cache-t002 && claude   # work on T002
cd ../ww-cache-t003 && claude   # work on T003

# Merge results back
cd /Users/wilder/repo/spec-kit/ww-app-claude
# cherry-pick or manually merge the changes from each worktree
```

> **Note**: The Phase 2 `[P]` tasks all target different files, so worktrees are not needed — Option 1 or 2 is sufficient.

---

## Phase 2 Parallel Execution Plan

All of these can launch simultaneously:

| Task | File | Safe to Parallelize? |
|------|------|----------------------|
| T002 | `cache/DailyCacheEntryTest.java` | ✅ Yes |
| T003 | `model/DailyDataTest.java` | ✅ Yes |
| T004 | `cache/CacheState.java` | ✅ Yes |
| T005 | `cache/DailyDataLoadCallback.java` | ✅ Yes |
| T006 | `cache/SyncOperationType.java` | ✅ Yes |
| T007 | `cache/SyncFailureCallback.java` | ✅ Yes |
| T008 | `model/DailyData.java` | ✅ Yes |

Then run sequentially (depend on above):

| Task | Depends On | File |
|------|-----------|------|
| T009 | T002, T004, T005, T008 | `cache/DailyCacheEntry.java` |
| T010 | T006 | `cache/SyncOperation.java` |
| T011 | T005, T006, T007 | `cache/DailyDataCacheStore.java` |

---

## Rules for Safe Parallel Execution

1. **Different files** — no two parallel tasks should write to the same file
2. **No shared dependencies** — parallel tasks must not depend on each other's output
3. **Check `[P]` marker** — only tasks marked `[P]` in `tasks.md` are verified safe to parallelize
4. **Merge before proceeding** — ensure all parallel tasks are complete and the build is green before starting dependent tasks
