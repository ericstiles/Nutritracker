---

description: "Task list for REST API and Database Container Network Isolation"
---

# Tasks: REST API and Database Container Network Isolation

**Input**: Design documents from `/specs/079-docker-network-isolation/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/network-contract.md, quickstart.md

**Tests**: Included. The project constitution mandates TDD, and `plan.md`'s Constitution Check
commits to a RED→GREEN verification script (`server/scripts/verify-network-isolation.sh`) that
must fail against the pre-feature setup before the compose/Dockerfile changes make it pass.

**Organization**: Tasks are grouped by user story (US1/US2/US3 from `spec.md`) to enable
independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1, US2, US3)
- Include exact file paths in descriptions

## Path Conventions

All paths are relative to the repository root, under `server/` (per `plan.md`'s Project
Structure) — no `src/`/`tests/` split; this is infrastructure config plus one verification script.

---

## Phase 1: Setup

**Purpose**: Create the new, independent files this feature needs before any wiring happens.

- [X] T001 [P] Create `server/api/.dockerignore` excluding `.venv/`, `tests/`, `__pycache__/`,
  `.pytest_cache/`, `.coverage`, and `*.egg-info/` from the Docker build context.
- [X] T002 [P] Create `server/scripts/verify-network-isolation.sh`: an executable bash harness
  (`#!/usr/bin/env bash`, `set -euo pipefail`, `pass`/`fail` helper functions and a pass/fail
  counter with a final summary + non-zero exit on any failure) matching the style of
  `server/db/scripts/smoke-test.sh`. No assertions yet — this phase only creates the harness.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Get both services running together, unpublished, before any user story's specific
reachability guarantee is added.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete.

- [X] T003 [P] Create `server/api/Dockerfile`: `python:3.12-slim` base; `WORKDIR /app`; copy
  `pyproject.toml` and `app/`; `RUN pip install --no-cache-dir .`; `EXPOSE 8000`; `CMD
  ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]` (per `research.md` §4).
- [X] T004 Verify `server/api/Dockerfile` builds and runs standalone (depends on T003):
  `docker build -t nutritrack-api-devtest server/api`, run it on the same Docker network as an
  already-running `nutritrack-db` container with `DATABASE_URL` pointed at it, confirm
  `curl <container>:8000/health` returns `{"status":"ok","database":"up"}`, then remove the test
  container and image. This proves the Dockerfile itself is correct before it's wired into the
  shared compose file every user story depends on.
- [X] T005 Create `server/docker-compose.yml` (depends on T003/T004): one Compose-managed bridge
  network shared by both services; a `db` service (`build: ./db`, same `container_name:
  nutritrack-db`, environment, volume `nutritrack-db-data`, and `pg_isready` healthcheck as
  `server/db/docker-compose.yml`, `restart: unless-stopped`, and **no `ports:` key** per
  `research.md` §1); an `api` service (`build: ./api`, `environment: DATABASE_URL=postgresql://
  nutritrack:nutritrack@db:5432/nutritrack` and `DATABASE_URL_TEST=postgresql://nutritrack:
  nutritrack@db:5432/nutritrack_test`, `depends_on: db: condition: service_healthy`, `restart:
  unless-stopped`, and **no `ports:` key yet** — publishing the API's port is User Story 1's job).

**Checkpoint**: `cd server && docker compose up -d --build` brings up both containers healthy.
Neither is reachable from the host yet — this is the correct RED starting point for User Story 1,
and already satisfies User Story 2's guarantee for the database (nothing has ever been published).

---

## Phase 3: User Story 1 - Start both services and reach the REST API from outside the container network (Priority: P1) 🎯 MVP

**Goal**: An operator starts both services with one command and can immediately reach the REST API
from the host machine.

**Independent Test**: Start the stack (Phase 2 checkpoint), curl the API's health endpoint from
the host, confirm a successful response reporting the database connection is active.

### Tests for User Story 1 ⚠️

> Write this first, run it, and confirm it FAILS before doing the implementation task below.

- [X] T006 [US1] Add an "API reachable from host" section to
  `server/scripts/verify-network-isolation.sh`: `curl -sf http://127.0.0.1:8000/health` must
  return HTTP 200 with `{"status":"ok","database":"up"}`. Run the script against the Phase 2
  checkpoint stack and confirm this section **fails** (connection refused — the port isn't
  published yet).

### Implementation for User Story 1

- [X] T007 [US1] Add `ports: ["127.0.0.1:8000:8000"]` to the `api` service in
  `server/docker-compose.yml` (per `research.md` §2 — host-local bind, not `0.0.0.0`). Apply with
  `docker compose up -d --build`.
- [X] T008 [US1] Re-run `server/scripts/verify-network-isolation.sh` and confirm the User Story 1
  section now **passes**.

**Checkpoint**: User Story 1 is independently satisfied — the REST API is reachable from the host.

---

## Phase 4: User Story 2 - Database is unreachable from outside the container network (Priority: P1)

**Goal**: The database is reachable only from the REST API over the internal network — never from
the host or any other outside client.

**Independent Test**: With the stack running, attempt to connect to the database from the host and
confirm it's refused; confirm the REST API can still read/write data successfully.

### Tests for User Story 2 ⚠️

> Write these first, run them, and confirm they reflect the already-true state (see note below)
> before adding the guard-rail implementation task.

- [X] T009 [US2] Add two sections to `server/scripts/verify-network-isolation.sh`:
  (a) "database unreachable from host" — `pg_isready -h 127.0.0.1 -p 5433` (or any port) must fail
  to connect; (b) "API reaches database internally" — `curl -s -X POST
  http://127.0.0.1:8000/api/v1/foods -d '{"name":"Isolation Test Food","calories":1}'` must return
  201, then `curl -X DELETE .../api/v1/foods/<id>` to clean up. Run the script: both should already
  **pass** at this point, since Phase 2 never published a database port and already wired the
  internal `api`→`db` connection — this step locks that guarantee in as a regression test rather
  than leaving it as an untested accident of the Foundational config.

### Implementation for User Story 2

- [X] T010 [US2] Add a short comment directly above the `db` service block in
  `server/docker-compose.yml` stating it intentionally has no `ports:` key, referencing FR-003 in
  `specs/079-docker-network-isolation/spec.md`, so a future edit doesn't "fix" the missing
  mapping by accident. (Already written when the file was created in T005 — confirmed present.)

**Checkpoint**: User Story 2 is independently satisfied and durably guarded against regression.

---

## Phase 5: User Story 3 - Restart one service without disrupting the other (Priority: P2)

**Goal**: Restarting either service independently doesn't disrupt the other, and the REST API
recovers gracefully around database restarts.

**Independent Test**: Restart only the REST API and confirm the database is unaffected; restart
only the database and confirm the REST API reports degraded status during the outage and recovers
once the database is back.

### Tests for User Story 3 ⚠️

- [X] T011 [US3] Add an "independent restart" section to
  `server/scripts/verify-network-isolation.sh`: `docker compose restart api`, then confirm `db`
  stayed `Up`/healthy throughout and the API's `/health` returns `ok` again within 30 seconds;
  separately, `docker compose restart db`, then confirm `/health` returns HTTP 503
  `{"status":"degraded","database":"down"}` while the database is restarting and returns to
  `{"status":"ok",...}` within 30 seconds of the database reporting healthy again. Run the script
  and record whether this section passes as-is.

### Implementation for User Story 3

- [X] T012 [US3] No-op confirmation: T011 passed on the first run (8/8 assertions, including both
  restart scenarios) — the existing `depends_on: db: condition: service_healthy` (T005) and the
  API's existing degraded-status reporting in `server/api/app/routers/health.py` already fully
  cover this story. No code changes were needed.

**Checkpoint**: All three user stories are independently functional.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Documentation and final end-to-end confirmation across all three stories.

- [X] T013 [P] Add a "Running the full stack with Docker Compose" section to
  `server/api/README.md` and `server/db/README.md`, each pointing to `server/docker-compose.yml`
  and `specs/079-docker-network-isolation/quickstart.md`, and clarifying when to use this file
  instead of `server/db/docker-compose.yml` (per the "Relationship to the standalone
  `server/db/docker-compose.yml`" section of `contracts/network-contract.md`).
- [X] T014 [P] Walk through `specs/079-docker-network-isolation/quickstart.md` command-by-command
  exactly as written and fix any command that doesn't work verbatim. (One flaky first-curl-after-
  restart race observed, not a quickstart bug — retried and passed; no doc change needed.)
- [X] T015 Run `server/scripts/verify-network-isolation.sh` one final time end-to-end after all
  prior tasks and confirm every section passes. (8/8 passed.)
- [X] T016 Clean up: remove any leftover test image/container from T004, then
  `docker compose -f server/docker-compose.yml down` to leave a clean state for the next person.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — can start immediately.
- **Foundational (Phase 2)**: Depends on Setup (T003 benefits from T001's `.dockerignore`
  existing, though not strictly blocking) — BLOCKS all user stories.
- **User Stories (Phase 3–5)**: All depend on Foundational (Phase 2) completion.
  - US1 and US2 are both P1 and can be worked in either order once Phase 2 is done, but both are
    verified against the same running stack, so avoid running them concurrently on one machine.
  - US3 depends only on Phase 2 (the `depends_on: service_healthy` wiring), not on US1 or US2 —
    it could be verified even before T007/T010, but is sequenced last here since it's P2.
- **Polish (Phase 6)**: Depends on all three user stories being complete.

### User Story Dependencies

- **User Story 1 (P1)**: Can start after Phase 2. No dependency on US2 or US3.
- **User Story 2 (P1)**: Can start after Phase 2. No dependency on US1 or US3 (its guarantee
  already holds at the Phase 2 checkpoint; T009–T010 lock it in).
- **User Story 3 (P2)**: Can start after Phase 2. No dependency on US1 or US2.

### Within Each User Story

- Tests are written and run FIRST; implementation (if any) follows to make them pass.
- Story is complete and independently verifiable before moving to the next.

### Parallel Opportunities

- T001 and T002 (Phase 1) can run in parallel — different files, no interdependency.
- T003 (Phase 2) can start in parallel with Phase 1, since it doesn't depend on T001/T002's
  content — only listed after them for readability.
- T013 and T014 (Phase 6) can run in parallel — different files.
- US1, US2, and US3 test-writing tasks (T006, T009, T011) all edit the same file
  (`server/scripts/verify-network-isolation.sh`) and so must be done sequentially, not in
  parallel, regardless of their story independence.

---

## Parallel Example: Phase 1

```bash
Task: "Create server/api/.dockerignore excluding .venv/, tests/, __pycache__/, .pytest_cache/, .coverage, *.egg-info/"
Task: "Create server/scripts/verify-network-isolation.sh harness skeleton with pass/fail helpers, no assertions yet"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup.
2. Complete Phase 2: Foundational (both containers up, unpublished).
3. Complete Phase 3: User Story 1 — the REST API is now reachable from the host.
4. **STOP and VALIDATE**: run `server/scripts/verify-network-isolation.sh`'s US1 section.

### Incremental Delivery

1. Setup + Foundational → both services running, network-isolated by default.
2. Add User Story 1 → API reachable from host → validate → this is the MVP.
3. Add User Story 2 → lock in and document the database's isolation → validate.
4. Add User Story 3 → restart resilience confirmed → validate.
5. Polish → documentation + final full verification run.

### Parallel Team Strategy

With multiple people: one person can own Phase 1 + Phase 2 (the shared compose/Dockerfile), then
US1, US2, and US3 can be picked up by different people once Phase 2 lands — but since all three
stories' tests live in the one shared verification script, coordinate who edits it and in what
order to avoid clobbering each other's sections.

---

## Notes

- [P] tasks = different files, no dependencies.
- [Story] label maps task to specific user story for traceability.
- This feature's stories are unusually tightly coupled to one shared file
  (`server/docker-compose.yml`) — independence here means independently *verifiable*, not
  independently *edited*; sequence story implementation tasks to avoid clobbering each other's
  changes to that file.
- Commit after each task or logical group, using the conventional-commit wrapper scripts per
  project convention.
- Stop at any checkpoint to validate a story independently before continuing.
