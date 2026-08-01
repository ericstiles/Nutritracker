import os
from dataclasses import dataclass
from functools import lru_cache

DEFAULT_DATABASE_URL = "postgresql://nutritrack:nutritrack@localhost:5433/nutritrack"
DEFAULT_DATABASE_URL_TEST = "postgresql://nutritrack:nutritrack@localhost:5433/nutritrack_test"


@dataclass(frozen=True)
class Settings:
    database_url: str
    database_url_test: str


@lru_cache
def get_settings() -> Settings:
    return Settings(
        database_url=os.environ.get("DATABASE_URL", DEFAULT_DATABASE_URL),
        database_url_test=os.environ.get("DATABASE_URL_TEST", DEFAULT_DATABASE_URL_TEST),
    )
