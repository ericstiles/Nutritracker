# Implementation Plan: Backlog Promote

**Branch**: `021-backlog-promote` | **Date**: 2026-03-30 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/021-backlog-promote/spec.md`

## Summary

Add a `/speckit.promote` command that promotes a backlog item to a full feature spec in one step, and fix `create-new-feature.sh` to include `_backlog/` when auto-detecting the next branch number. The promote command reads the backlog spec content and runs the full speckit.specify expansion inline, landing the user on a new branch with a complete spec ready for planning.

## Technical Context

**Language/Version**: Bash (shell script fix), Markdown (command file)
**Primary Dependencies**: Claude Code slash command system, existing `create-new-feature.sh`
**Storage**: N/A — file system only (`.claude/commands/`, `.specify/scripts/`)
**Testing**: Manual verification — run promote on a known backlog item, verify branch created and spec expanded
**Target Platform**: macOS/Linux (any machine running Claude Code with speckit)
**Project Type**: Developer tooling (CLI commands + shell scripts)
**Performance Goals**: Command completes in under 10 seconds
**Constraints**: Must not break existing `create-new-feature.sh` behaviour; promote command must work in any repo with a `.specify/` directory
**Scale/Scope**: Two files changed; no data migration

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

This feature is **developer tooling**, not the NutriTrack Android app. Constitution principles apply where relevant:

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD (Given/When/Then scenarios) | ✅ Pass | Spec has acceptance scenarios |
| SOLID | N/A | Shell scripts and Markdown files — SOLID applies to OO code |
| TDD | N/A | No unit-testable code; verified manually via command invocation |
| Conventional commits | ✅ Required | Use `feat:` for new command, `fix:` for script patch |

No constitution violations. No complexity justification required.

## Project Structure

### Documentation (this feature)

```text
specs/021-backlog-promote/
├── plan.md              ← this file
├── research.md          ← Phase 0 complete
├── quickstart.md        ← Phase 1 complete
└── tasks.md             ← Phase 2 output (/speckit.tasks)
```

### Source Code (repository root)

```text
.claude/commands/
└── speckit.promote.md   ← NEW: promote command

.specify/scripts/bash/
└── create-new-feature.sh  ← PATCH: get_highest_from_specs() scans _backlog/
```

## Implementation Tasks (for /speckit.tasks)

### Task 1 — Fix create-new-feature.sh numbering (P2, independent)

In `get_highest_from_specs()`, add a second scan loop over `$specs_dir/_backlog/`:

```bash
for scan_dir in "$specs_dir" "$specs_dir/_backlog"; do
    [ -d "$scan_dir" ] || continue
    for dir in "$scan_dir"/*; do
        ...existing number extraction logic...
    done
done
```

**Verify**: With backlog items up to 023, `create-new-feature.sh` assigns 024.

---

### Task 2 — Create speckit.promote.md command (P1)

New file at `.claude/commands/speckit.promote.md`. Structure:

**Frontmatter**:
```yaml
description: Promote a backlog item to a full feature spec.
handoffs:
  - label: Plan the promoted spec
    agent: speckit.plan
    prompt: Create a plan for the promoted spec.
```

**Body** (instructions for Claude):
1. Parse `$ARGUMENTS` — accept a number (`023`) or full name (`023-add-food-ux-fixes`)
2. Search `specs/_backlog/` for a matching directory; list available items and error if not found
3. Read the backlog spec content
4. Warn if a branch already exists for this item (already promoted)
5. Run `create-new-feature.sh` with the backlog item's title as the description and a derived short name — do NOT re-run if branch already created
6. Execute the speckit.specify expansion process inline, using the backlog content as the pre-seeded input (skip the branch-creation step since it was done in step 5)
7. Write the expanded spec to the new `spec.md`
8. Run the checklist validation (same as speckit.specify step 6)
9. Report branch name, spec path, and next step (`/speckit.plan`)
