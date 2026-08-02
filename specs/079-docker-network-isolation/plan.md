# Implementation Plan: REST API and Database Container Network Isolation

**Branch**: `079-docker-network-isolation` | **Date**: 2026-08-01 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/079-docker-network-isolation/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/plan-template.md` for the execution workflow.

## Summary

Join the existing `server/db` and `server/api` services onto a single shared Docker Compose
network. The REST API is published to the host on a **host-local-only** port (`127.0.0.1:8000`);
the database publishes **no** host port at all — it's reachable only from the API container, over
the internal network, exactly as it already connects today (`db:5432`). No changes to the REST
API's request/response contract, the database schema, or authentication (none exists, none is
added). The two existing per-service Dockerfiles/images are reused; the API gets its first
Dockerfile (it currently only runs from a host venv), and a new top-level compose file
orchestrates both.

## Technical Context

**Language/Version**: No new application code. Orchestration is Docker Compose YAML + a bash
verification script, matching the convention in `server/db/scripts/smoke-test.sh`. The services
themselves are unchanged: Python 3.12 / FastAPI (`server/api`), PostgreSQL 16 (`server/db`).
**Primary Dependencies**: Docker Compose v2 (`docker compose`), orchestrating the existing
`server/db/Dockerfile` and a new `server/api/Dockerfile`. No new Python dependencies.
**Storage**: PostgreSQL 16, unchanged schema (`server/db/migrations/V1__initial_schema.sql`).
**Testing**: A bash verification script (curl + `pg_isready`/`psql`) proving: the API is reachable
from the host, the database is not, and the API can still reach the database internally —
mirroring the existing `server/db/scripts/smoke-test.sh` and `server/api` curl-transcript pattern.
**Target Platform**: Local developer machine running colima (the existing Docker host for this
project) — macOS/Linux.
**Project Type**: Infrastructure/orchestration change to an existing two-service backend
(web-service + database); no new services.
**Performance Goals**: N/A — not throughput-sensitive. Bounded only by SC-001/SC-004 (≤30s to
reachable / to reconnect).
**Constraints**: Database MUST NEVER publish a host port (FR-003); API's published port MUST bind
to `127.0.0.1` only, never `0.0.0.0` (FR-007); REST API's existing contract and behavior MUST NOT
change (FR-008); no authentication is added (explicitly out of scope per spec Assumptions).
**Scale/Scope**: Two containers (`db`, `api`) on one Compose-managed bridge network; local/dev
environment only — no production deployment target exists in this repository.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

The project constitution's **Technology Stack** section (Java, Android SDK, XML layouts, Google
Sheets API) governs the Android app under `app/`. This feature touches only `server/db/` and
`server/api/` — the Python/Postgres backend introduced by a prior feature outside the Android
app's scope — so that section does not gate this work, consistent with how the original
`server/db` + `server/api` build was already accepted without conflict.

The three core principles do apply, and all pass:

- **BDD**: `spec.md` already defines Given/When/Then acceptance scenarios for all three user
  stories; they remain the source of truth for completion. ✅ PASS
- **TDD**: The verification script (Phase 1) is written to assert the reachability/unreachability
  guarantees and MUST fail against the current (pre-feature) setup before the compose/Dockerfile
  changes make it pass. ✅ PASS (planned RED→GREEN below)
- **SOLID**: Not meaningfully applicable to declarative Compose/Dockerfile configuration — no new
  classes or modules are introduced. The one new file with actual logic, `server/api/Dockerfile`,
  is a minimal, single-purpose build recipe. ✅ N/A / PASS

No violations. Complexity Tracking is not needed.

## Project Structure

### Documentation (this feature)

```text
specs/079-docker-network-isolation/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/           # Phase 1 output (/speckit.plan command)
│   └── network-contract.md
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

```text
server/
├── docker-compose.yml          # NEW — joins db + api on one network; the "single configuration"
│                                #   from FR-001. DB service defined here publishes no host port.
│                                #   API service publishes 127.0.0.1:8000:8000 only.
├── db/                          # UNCHANGED (owned by the existing DB feature)
│   ├── Dockerfile
│   ├── docker-compose.yml       # kept as-is for standalone DB-only dev use (publishes 5433)
│   ├── migrations/
│   ├── initdb/
│   └── scripts/
│       ├── db-up.sh
│       ├── db-down.sh
│       └── smoke-test.sh
├── api/
│   ├── Dockerfile               # NEW — containerizes the existing FastAPI app
│   ├── .dockerignore             # NEW — excludes .venv, tests, caches from the build context
│   ├── app/                     # UNCHANGED
│   └── pyproject.toml           # UNCHANGED
└── scripts/
    └── verify-network-isolation.sh   # NEW — the Phase 1 verification script (TDD: RED before
                                        #   docker-compose.yml + api Dockerfile exist, GREEN after)
```

**Structure Decision**: A single new `server/docker-compose.yml` is the feature's actual
deliverable — it is the "new configuration" the user asked for, sitting alongside (not inside)
`server/db/` and `server/api/` since it spans both. Each existing per-service directory keeps its
own Dockerfile; `server/api/` gains one for the first time so it can be a Compose service instead
of only running from a host venv. `server/db/docker-compose.yml` is left untouched for the
standalone DB-only workflow already documented in `server/db/README.md` — it is a different,
non-isolated entry point and operators who want the FR-002/FR-003 guarantee use
`server/docker-compose.yml` instead (documented in quickstart.md and the network contract).
