FROM postgres:16-alpine

# Dev defaults per AGENT_TEAM_CONTRACTS.md §1. POSTGRES_PASSWORD is a dev-only default and
# is meant to be overridden at run time (`docker run -e POSTGRES_PASSWORD=...`).
ENV POSTGRES_DB=nutritrack \
    POSTGRES_USER=nutritrack \
    POSTGRES_PASSWORD=nutritrack \
    POSTGRES_TEST_DB=nutritrack_test

COPY migrations/ /opt/nutritrack/migrations/
COPY scripts/migrate.sh /opt/nutritrack/scripts/migrate.sh
COPY initdb/ /docker-entrypoint-initdb.d/
COPY scripts/docker-entrypoint-migrate.sh /usr/local/bin/docker-entrypoint-migrate.sh

RUN chmod +x /opt/nutritrack/scripts/migrate.sh \
             /usr/local/bin/docker-entrypoint-migrate.sh \
             /docker-entrypoint-initdb.d/*.sh

EXPOSE 5432

ENTRYPOINT ["docker-entrypoint-migrate.sh"]
CMD ["postgres"]
