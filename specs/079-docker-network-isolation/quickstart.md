# Quickstart: REST API and Database Container Network Isolation

## Start the full, network-isolated stack

```bash
colima status || colima start
cd server
docker compose up -d --build
```

This builds the API image (first run only, or after code changes), starts both containers on the
shared network, and waits for the database's healthcheck before starting the API.

## Verify the API is reachable from the host

```bash
curl -s http://127.0.0.1:8000/health
# {"status":"ok","database":"up"}
```

## Verify the database is NOT reachable from the host

```bash
pg_isready -h 127.0.0.1 -p 5433
# expected: connection refused / no response — port 5433 is not published by server/docker-compose.yml
```

(5433 is only ever published by the separate, standalone `server/db/docker-compose.yml` — not by
this feature's compose file. If something answers on 5433, it's that other compose file running
concurrently, not this stack.)

## Verify the API can still reach the database internally

```bash
curl -s -X POST http://127.0.0.1:8000/api/v1/foods \
  -H 'Content-Type: application/json' \
  -d '{"name":"Quickstart Test Food","calories":100}'
# 201, and the row is visible via GET /api/v1/foods

# clean up
curl -s -X DELETE http://127.0.0.1:8000/api/v1/foods/<id-from-above>
```

## Run the automated verification script

```bash
server/scripts/verify-network-isolation.sh
```

Exits non-zero on any failure; asserts the full reachability matrix in
[`contracts/network-contract.md`](./contracts/network-contract.md).

## Stop the stack

```bash
cd server
docker compose down       # keeps the data volume
docker compose down -v    # also destroys the data volume
```
