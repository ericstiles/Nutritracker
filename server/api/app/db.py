from collections.abc import Iterator
from typing import Annotated

from fastapi import Depends, Request
from psycopg import Connection
from psycopg.rows import dict_row
from psycopg_pool import ConnectionPool


def create_pool(database_url: str) -> ConnectionPool:
    return ConnectionPool(
        database_url,
        min_size=1,
        max_size=10,
        kwargs={"row_factory": dict_row},
        open=False,
    )


def get_connection(request: Request) -> Iterator[Connection]:
    """Yield a pooled connection; the pool commits on success, rolls back on error."""
    with request.app.state.pool.connection() as connection:
        yield connection


Db = Annotated[Connection, Depends(get_connection)]
