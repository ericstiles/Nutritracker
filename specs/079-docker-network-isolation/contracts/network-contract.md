# Network Contract: REST API and Database Container Network Isolation

This is the interface this feature exposes — not a REST/CLI contract (the REST API's own contract
in `plans/AGENT_TEAM_CONTRACTS.md` §3 is unchanged), but the **network topology and reachability
contract** an operator or any future service can rely on.

## Topology

| Item | Value |
|------|-------|
| Compose file | `server/docker-compose.yml` |
| Network | one Compose-managed bridge network shared by both services |
| Services | `db` (reuses `server/db/Dockerfile`), `api` (reuses `server/api/Dockerfile`, new) |

## Reachability matrix

| From \ To | `db` (container, port 5432) | `api` (container, port 8000) |
|-----------|------------------------------|-------------------------------|
| Host machine (`127.0.0.1`) | **Blocked** — no published port | **Allowed** — `127.0.0.1:8000` |
| Other devices on the LAN | Blocked (always was) | **Blocked** — port is host-local only, not `0.0.0.0` |
| `api` container | **Allowed** — internal network, `db:5432` | n/a |
| `db` container | n/a | Not required, not provided |

## Environment wiring (inside the shared network)

| Variable | Value when run via `server/docker-compose.yml` |
|----------|--------------------------------------------------|
| `DATABASE_URL` | `postgresql://nutritrack:nutritrack@db:5432/nutritrack` |
| `DATABASE_URL_TEST` | `postgresql://nutritrack:nutritrack@db:5432/nutritrack_test` |

This differs from the API's existing host-venv default
(`postgresql://nutritrack:nutritrack@localhost:5433/nutritrack`, per `server/api/README.md`) only
in hostname and port — `db:5432` (the Compose service name and the container's own internal port)
replaces `localhost:5433` (the standalone dev mapping). Credentials, database names, and behavior
are otherwise identical.

## Relationship to the standalone `server/db/docker-compose.yml`

That file is unchanged and remains the supported path for running the database by itself (e.g.
for the API's host-venv development workflow, per `server/api/README.md`) — it still publishes
`5433:5432` on purpose. The isolation guarantee in this contract applies only when the stack is
run via `server/docker-compose.yml`. Running both compose files' `db` service at once is not a
supported configuration (same container name and volume; the second `up` attaches to whichever
started first rather than creating a conflicting duplicate).

## Verified by

`server/scripts/verify-network-isolation.sh` (Phase 1 deliverable) — asserts every cell of the
reachability matrix above against the running stack.
