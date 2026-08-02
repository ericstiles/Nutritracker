# Phase 0 Research: REST API and Database Container Network Isolation

No items in Technical Context were marked `NEEDS CLARIFICATION` — both product-level ambiguities
were already resolved in `spec.md` (FR-007: host-local only; FR-008: no auth added). The research
below covers the remaining technical decisions needed to satisfy the spec's requirements.

## 1. How to keep the database unreachable from the host while still reachable by the API

**Decision**: Define the `db` service in the new `server/docker-compose.yml` with no `ports:` key
at all (only `expose: ["5432"]`, which is documentation-only in Compose v2 but makes the intent
explicit). The `api` service reaches it at `db:5432` — the Compose service name resolves via the
network's embedded DNS, and containers on the same user-defined network can reach each other on
any port regardless of `expose`/`ports`, since `ports:` only controls *host* publication.

**Rationale**: This is the standard Compose mechanism for "internal-only" services — omitting
`ports:` is what actually prevents host reachability (FR-003); `expose:` alone never publishes to
the host in any Compose version, so it's the annotation, not the enforcement. Confirmed against
the existing `server/db/docker-compose.yml`, which uses `ports: ["5433:5432"]` for its standalone
(deliberately host-reachable) use — the new file simply omits that line for the same image/service.

**Alternatives considered**:
- *Custom Docker network with no port publishing, verified by firewall rules* — unnecessary; the
  absence of a `ports:` mapping is already sufficient and is what Docker itself uses to decide
  whether to program a host-side iptables/NAT rule. Adding a firewall layer on top would duplicate
  the guarantee without adding one.
- *`internal: true` on the network* — rejected. This would also block the `api` service's other
  outbound traffic (it has none today, but the flag prevents *any* container on that network from
  reaching outside Docker, which is a stronger and unneeded constraint given the isolation only
  needs to be one-directional: host → db blocked, api ↔ db and api ↔ host both required).

## 2. How to bind the API's published port to host-local only

**Decision**: `ports: ["127.0.0.1:8000:8000"]` on the `api` service. Inside the container, uvicorn
still binds `0.0.0.0:8000` (the container's own loopback would make it unreachable even from
Docker's proxy) — the host-local restriction is enforced by the host-side bind address in the
port-mapping syntax, not by the process inside the container.

**Rationale**: This is the standard Docker/Compose idiom for "reachable from this machine only."
Confirmed by inspecting how `server/db/docker-compose.yml` publishes today (`"5433:5432"`, which
implicitly binds `0.0.0.0` and is deliberately broader) — the fix for FR-007 is adding the explicit
host-IP prefix, nothing more exotic.

**Alternatives considered**:
- *Bind `0.0.0.0` and rely on host firewall rules to restrict access* — rejected; adds an
  external, OS-specific dependency (and colima's own VM networking) for something Compose already
  does declaratively and portably.
- *A reverse proxy in front of the API doing IP allow-listing* — rejected as unnecessary
  complexity for a local/dev-only feature (see spec Assumptions) with no production target.

## 3. Startup ordering — API starting before the database is ready

**Decision**: `depends_on: db: condition: service_healthy` on the `api` service, reusing the
`db` service's existing healthcheck (`pg_isready`, already defined in
`server/db/docker-compose.yml` and carried into the new file). No new retry logic is needed in the
API itself: `GET /health` already reports `503 {"status": "degraded", "database": "down"}` when the
database is unreachable (per `plans/AGENT_TEAM_CONTRACTS.md` §3), so a database that becomes
unavailable *after* startup is already handled correctly.

**Rationale**: `depends_on` with a health condition is Compose's built-in mechanism for exactly
this ordering problem, avoiding a hand-rolled wait-for-it script. Combined with the API's existing
degraded-health behavior, this covers both edge cases from the spec (API starting first; database
going away mid-run) without new application code.

**Alternatives considered**:
- *A wait-for-it/wait-for-postgres shell wrapper as the API's entrypoint* — rejected; `depends_on`
  + the existing healthcheck already solves the startup-ordering case, and the existing `/health`
  degraded-status behavior already solves the post-startup case. Adding a wrapper would duplicate
  both without adding coverage.

## 4. Containerizing the API for the first time

**Decision**: A minimal `server/api/Dockerfile` — `python:3.12-slim` base, `pip install .` from
the existing `pyproject.toml` (no new dependencies), `CMD ["uvicorn", "app.main:app", "--host",
"0.0.0.0", "--port", "8000"]`. A `.dockerignore` excludes `.venv/`, `tests/`, `.pytest_cache/`, and
`.coverage` from the build context.

**Rationale**: The API has no native dependencies requiring a heavier base image (psycopg's
`[binary]` extra ships prebuilt wheels). `pip install .` from `pyproject.toml` reuses the exact
dependency set already validated by the API agent's build — no drift between how it runs today
(host venv) and how it runs in the container.

**Alternatives considered**:
- *Multi-stage build with a builder stage* — rejected as unneeded complexity; there's no
  compilation step or large toolchain to discard, so a single stage keeps the Dockerfile as simple
  as `server/db/Dockerfile` already is.
