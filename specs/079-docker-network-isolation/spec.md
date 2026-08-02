# Feature Specification: REST API and Database Container Network Isolation

**Feature Branch**: `079-docker-network-isolation`
**Created**: 2026-08-01
**Status**: Draft
**Input**: User description: "create a new configuration in the database dockerfile for the rest server. Make the rest server publicly accessible outside the dockerfile network but don't make the database connection acessible."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Start both services and reach the REST API from outside the container network (Priority: P1)

An operator running the NutriTrack backend locally starts the database and REST API together and
can immediately send requests to the REST API from their host machine (e.g., from a browser,
`curl`, or the Android app), without needing to join the container network or use any special
tooling.

**Why this priority**: This is the core value of the feature — a single, coherent way to bring up
both backend services so the REST API is usable from outside the container boundary. Without
this, the REST API is unreachable and nothing else in this feature matters.

**Independent Test**: Start the database and REST API together, then send a request to the REST
API's health endpoint from the host machine (outside any container) and confirm a successful
response that reports the database connection is active.

**Acceptance Scenarios**:

1. **Given** the backend stack is not running, **When** the operator starts the database and REST
   API together, **Then** both report healthy and the REST API accepts requests sent from the
   host machine.
2. **Given** the stack is running, **When** the operator requests the REST API's health check from
   the host machine, **Then** the response confirms both the API and its database connection are
   working.

---

### User Story 2 - Database is unreachable from outside the container network (Priority: P1)

An operator (or any other process on the host machine) attempts to connect directly to the
database and is unable to — the only supported path to the data is through the REST API. This
protects the data layer from being queried, modified, or exposed by anything other than the
validated REST API.

**Why this priority**: This is the security boundary the feature exists to create. Reachability of
the REST API (User Story 1) without this guarantee would leave the database exposed exactly as it
was before, defeating the purpose of the change.

**Independent Test**: With the stack running, attempt to open a connection to the database from
the host machine and confirm it is refused, while confirming the REST API — reachable only inside
the shared container network — can still read and write data successfully.

**Acceptance Scenarios**:

1. **Given** the backend stack is running, **When** an operator or process on the host machine
   attempts to connect directly to the database, **Then** the connection attempt fails.
2. **Given** the backend stack is running, **When** the REST API performs a create, read, update,
   or delete operation, **Then** it completes successfully, confirming the API's internal path to
   the database still works.

---

### User Story 3 - Restart one service without disrupting the other (Priority: P2)

An operator restarts or rebuilds just the REST API, or just the database, for routine maintenance
(picking up new code, applying a migration, freeing resources) without having to bring down or
reconfigure the other service.

**Why this priority**: Operational convenience. It's not required for the core security/reachability
guarantee (User Stories 1–2) to hold, but the two services being joined into one network
configuration must not make them harder to operate independently than they are today.

**Independent Test**: With both services running, restart only the REST API and confirm the
database keeps running uninterrupted; separately, restart only the database and confirm the REST
API reconnects once it's available again.

**Acceptance Scenarios**:

1. **Given** both services are running, **When** the operator restarts only the REST API, **Then**
   the database continues running without interruption and the REST API successfully reconnects.
2. **Given** both services are running, **When** the operator restarts only the database, **Then**
   the REST API reports a degraded status while the database is unavailable and resumes normal
   operation once the database is back.

### Edge Cases

- What happens if the REST API starts before the database is ready to accept connections? It
  should not crash outright — it should wait/retry or surface a degraded health status until the
  database becomes available.
- What happens if the host port used to reach the REST API is already occupied by another
  process? Startup should fail with a clear, actionable error rather than silently binding
  somewhere unexpected.
- What happens if an operator needs to inspect the database directly for debugging? There must
  still be a supported way to do this without publishing the database's port externally (e.g.,
  running a client inside the container network).
- What happens to already-open REST API connections/requests if the database becomes temporarily
  unreachable mid-request? The failure must surface as a clear error to the caller, not a hang or
  a silent partial success.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST provide a single configuration that starts the database and REST API
  together on a shared, isolated container network.
- **FR-002**: The REST API MUST be reachable from outside the container network (e.g., from the
  host machine) via a published network port.
- **FR-003**: The database MUST NOT be reachable from outside the container network — the
  configuration MUST NOT publish or otherwise expose a host-reachable port for it.
- **FR-004**: The REST API MUST continue to connect to the database over the shared internal
  container network using its existing connection configuration, unchanged from an operator's
  perspective (same credentials, same logical connection target).
- **FR-005**: Stopping, starting, or restarting either service independently MUST NOT require
  re-exposing the database externally or otherwise weakening the network isolation.
- **FR-006**: The system MUST make it possible to verify, after startup, that the REST API is
  reachable externally and the database is not, without needing implementation-specific knowledge
  beyond what is documented.
- **FR-007**: The REST API's published network port MUST be reachable only from the machine
  running the containers (host-local access) — it MUST NOT be reachable from other devices on the
  same network.
- **FR-008**: Existing REST API behavior (accepted requests, responses, validation, error
  handling) MUST remain unchanged by this feature — only its network reachability and the
  database's network reachability change. This feature intentionally does not add authentication
  or any other access control to the REST API; it remains exactly as open as it is today, now
  reachable from the host machine instead of requiring container-network access.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: An operator can bring up both services with a single action and successfully reach
  the REST API from the host machine within 30 seconds.
- **SC-002**: 100% of attempts to connect directly to the database from outside the container
  network are refused.
- **SC-003**: 100% of REST API requests that read or write data continue to succeed when issued
  from the host machine, with no change in behavior compared to before this feature.
- **SC-004**: Restarting the REST API alone causes zero interruption to the database's
  availability, and restarting the database alone causes the REST API to resume normal operation
  within 30 seconds of the database becoming available again.

## Assumptions

- This feature covers the local/development environment already established for this project
  (containers run via colima), not a separate production deployment target — no such target
  currently exists in this repository.
- "Publicly accessible outside the [container] network" means reachable from the host machine
  running the containers — explicitly host-local, not LAN-visible or internet-facing.
- The REST API's existing request/response contract, validation rules, and error handling are
  unchanged by this feature; only network placement and port exposure change. No authentication or
  other access control is added — that is deliberately out of scope for this feature.
- Debugging access to the database (e.g., running a SQL client against it directly) remains
  possible through means that don't require publishing its port externally, such as running a
  client inside the container network.
