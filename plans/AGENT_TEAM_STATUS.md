# Agent Team Status — Postgres DB + Python REST API

Recap of where the two-agent build stands, for use with the `build-with-agent-team` skill
(`~/.claude/skills/build-with-agent-team/SKILL.md`).

Last updated: 2026-07-31

## What We're Building

A Postgres 16 backend (Docker via colima) plus a Python/FastAPI REST middle layer for the
NutriTrack Android app's existing SQLite V6 schema. Two independent agents work in separate git
worktrees against a lead-authored integration contract. Schema versioning is Flyway-style
(`schema_history` table, checksum-validated, ascending `V<n>__*.sql` migrations).

## Planning Docs (done)

- [AGENT_TEAM_CONTRACTS.md](AGENT_TEAM_CONTRACTS.md) — authoritative contracts: runtime/connection
  (§1), DDL (§2), schema versioning (§2a), REST API (§3), cross-cutting ownership (§4), deviation
  protocol (§5)
- [DATABASE_AGENT_PLAN.md](DATABASE_AGENT_PLAN.md) — DB agent's deliverables, build order,
  pre-done validation (smoke-test.sh)
- [REST_API_AGENT_PLAN.md](REST_API_AGENT_PLAN.md) — API agent's deliverables, tech stack
  (FastAPI + psycopg3, no ORM), build order, pre-done validation (pytest + curl transcript)

## Worktrees (created, not yet built in)

| Worktree | Branch | HEAD |
|----------|--------|------|
| `nutritracker-worktrees/agent-postgres-db` | `agent/postgres-db` | same as `main` (410b8cb) |
| `nutritracker-worktrees/agent-rest-api` | `agent/rest-api` | same as `main` (410b8cb) |

Both are clean working trees. Neither has a `server/` directory yet — no implementation has
started.

## Beads Issues

- `ww-app-claude-4xg` (P1, OPEN, unclaimed) — DB agent work, owns `server/db/`
- `ww-app-claude-74f` (P1, OPEN, unclaimed) — API agent work, owns `server/api/`
- `ww-app-claude-n7q` (P2, blocked by both above) — integration validation: API against
  dockerized Postgres end-to-end

## Current State

Planning and worktree setup is complete; agent dispatch has not happened. This is the natural
resume point for `build-with-agent-team`: contracts are already authored (Step 4 of the skill is
done), so the next step is Step 5 — spawn both agents in parallel, each pointed at its plan doc
and its slice of `AGENT_TEAM_CONTRACTS.md`, working in its own worktree.

## Next Step

Claim `ww-app-claude-4xg` and `ww-app-claude-74f`, then spawn:
- DB agent into `nutritracker-worktrees/agent-postgres-db`, executing `DATABASE_AGENT_PLAN.md`
- API agent into `nutritracker-worktrees/agent-rest-api`, executing `REST_API_AGENT_PLAN.md`

Both validate independently per their plan's checklist before reporting done; `ww-app-claude-n7q`
(integration validation) runs after both finish.
