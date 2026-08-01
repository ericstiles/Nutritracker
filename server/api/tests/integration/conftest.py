from pathlib import Path

import psycopg
import pytest
from fastapi.testclient import TestClient

from app.config import get_settings
from app.main import create_app

SCHEMA_SQL = Path(__file__).parents[1] / "schema.sql"
TABLES = (
    "recipe_ingredients",
    "food_entries",
    "workout_entries",
    "daily_snapshots",
    "meal_quick_picks",
    "food_list",
)


@pytest.fixture(scope="session")
def test_database_url() -> str:
    return get_settings().database_url_test


@pytest.fixture(scope="session", autouse=True)
def schema(test_database_url: str) -> None:
    with psycopg.connect(test_database_url, autocommit=True) as conn:
        exists = conn.execute("SELECT to_regclass('public.food_list')").fetchone()[0]
        if exists is None:
            conn.execute(SCHEMA_SQL.read_text())


@pytest.fixture(autouse=True)
def clean_tables(schema, test_database_url: str) -> None:
    with psycopg.connect(test_database_url, autocommit=True) as conn:
        conn.execute(f"TRUNCATE {', '.join(TABLES)} RESTART IDENTITY CASCADE")


@pytest.fixture
def client(test_database_url: str):
    with TestClient(create_app(database_url=test_database_url)) as test_client:
        yield test_client
