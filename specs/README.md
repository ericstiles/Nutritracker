# Specs Overview

This directory contains the feature specification documents for NutriTrack. It also serves as orientation for Claude sessions working on this project — explaining the two complementary systems that guide development: **Specs** and the **Memory Bank**.

---

## The Specs

Each feature lives in a numbered subdirectory:

```
specs/
├── 001-nutrition-tracker/
├── 002-weekly-nutrition-totals/
├── ...
├── 009-meal-detail-view/
└── _backlog/           ← deferred specs, not abandoned
```

Every feature spec contains the following files:

| File | Purpose |
|------|---------|
| `spec.md` | The canonical feature definition: user stories, acceptance scenarios, functional requirements, success criteria, and assumptions. This is the source of truth for *what* is being built. |
| `plan.md` | Implementation plan: phases, file-level tasks, architectural decisions. Answers *how* the feature will be built. |
| `tasks.md` | Actionable task list used to track implementation progress step by step. |
| `data-model.md` | Data structures and entities introduced or modified by the feature. |
| `research.md` | Pre-implementation research: existing code patterns found, libraries considered, prior art. |
| `quickstart.md` | Post-implementation summary: what was built, new/modified files, how to run tests, manual verification checklist. |
| `contracts/` | Interface or intent contracts (e.g. Activity intent extras, API contracts) that other features depend on. |
| `checklists/` | Requirements traceability or QA checklists. |

### Backlog

`specs/_backlog/` holds specs that are deferred — real ideas to revisit later, not abandoned work. Each entry contains a `spec.md` with context and resume instructions.

**To resume a backlog spec:**
1. Move its directory from `_backlog/` to a numbered folder (e.g. `010-fix-meal-nutrition/`)
2. Pick up the speckit pipeline where it left off

### Workflow

Specs are produced and consumed in order via the speckit skill pipeline:

```
/speckit.specify   →  Creates spec.md
/speckit.plan      →  Creates plan.md, data-model.md, research.md
/speckit.tasks     →  Creates tasks.md
/speckit.implement →  Executes tasks.md, produces code + quickstart.md
```

A new Git branch is created before implementation begins (`NNN-feature-name`), and changes are rebased onto `main` after completion.

---

## The Memory Bank

The **memory bank** is Claude's persistent, file-based memory for this project. It lives at:

```
~/.claude/projects/-Users-wilder-repo-spec-kit-ww-app-claude/memory/
```

It is **not** in the Git repository — it is private to the local machine and Claude's session management. An index file (`MEMORY.md`) lists all memory entries; individual `.md` files store each memory.

### What It Stores

| Type | What it captures |
|------|-----------------|
| `user` | The developer's role, expertise, preferences, and working style |
| `feedback` | Corrections and confirmed approaches — things Claude should remember across sessions (e.g. "don't summarize at end of responses", "use `getDisplayLabel()` not `getDisplayName()`") |
| `project` | Ongoing context: active feature branch, known bugs, decisions made, deadlines |
| `reference` | Pointers to external resources (Linear projects, Grafana boards, docs URLs) |

### Why It Matters

Claude sessions are stateless — each new session starts with no memory of prior conversations. The memory bank bridges this gap. When a session starts, Claude loads relevant memory entries to restore context about the developer's preferences, the current state of the project, and prior feedback. This means the developer does not have to re-explain the same things each session.

### What It Does NOT Store

- Code patterns or file structure (read directly from the codebase)
- Git history (read via `git log` / `git blame`)
- Debugging solutions (the fix is in the code; commit messages have context)
- Anything already in `CLAUDE.md`

### Relationship to CLAUDE.md (Steering)

`CLAUDE.md` (at the project root) is the **steering** file — it defines project-wide rules that are always active: commit conventions, active technologies, code style, and recent changes. It is checked into Git and is authoritative for all contributors.

The memory bank complements CLAUDE.md by storing the *personal* and *ephemeral* context that is too dynamic or user-specific to live in a committed file: the current sprint's focus, feedback from this particular developer, or a reminder about a known gotcha discovered mid-implementation.

Together:
- **CLAUDE.md** = shared, durable, project rules (in Git)
- **Memory bank** = personal, living context (local only, per-developer)
