from collections.abc import AsyncIterator
from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.config import get_settings
from app.db import create_pool
from app.routers import health


def create_app(database_url: str | None = None) -> FastAPI:
    url = database_url or get_settings().database_url

    @asynccontextmanager
    async def lifespan(app: FastAPI) -> AsyncIterator[None]:
        pool = create_pool(url)
        # Non-blocking open so the app still starts (and /health reports degraded)
        # when the database is unreachable.
        pool.open(wait=False)
        app.state.pool = pool
        try:
            yield
        finally:
            pool.close()

    app = FastAPI(
        title="NutriTrack API",
        version="0.1.0",
        redirect_slashes=False,
        lifespan=lifespan,
    )
    app.include_router(health.router)
    return app


app = create_app()
