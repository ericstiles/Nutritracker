from collections.abc import Mapping

from psycopg import Connection

from app.models import DailySnapshot, DailySnapshotUpsert

WRITABLE = (
    "weight_lbs",
    "calorie_goal",
    "protein_goal_g",
    "fat_goal_g",
    "carbs_goal_g",
    "fiber_goal_g",
)
SELECTABLE = ("date", *WRITABLE)

_SELECT = ", ".join(SELECTABLE)


def _to_model(row: Mapping[str, object]) -> DailySnapshot:
    return DailySnapshot(**{**row, "date": row["date"].isoformat()})


def list_range(connection: Connection, start: str, end: str) -> list[DailySnapshot]:
    rows = connection.execute(
        f"SELECT {_SELECT} FROM daily_snapshots WHERE date BETWEEN %s AND %s ORDER BY date",
        (start, end),
    ).fetchall()
    return [_to_model(row) for row in rows]


def get_snapshot(connection: Connection, date: str) -> DailySnapshot | None:
    row = connection.execute(
        f"SELECT {_SELECT} FROM daily_snapshots WHERE date = %s", (date,)
    ).fetchone()
    return _to_model(row) if row else None


def upsert_snapshot(
    connection: Connection, date: str, data: DailySnapshotUpsert
) -> DailySnapshot:
    values = data.model_dump()
    columns = ("date", *WRITABLE)
    placeholders = ", ".join(["%s"] * len(columns))
    assignments = ", ".join(f"{column} = EXCLUDED.{column}" for column in WRITABLE)
    row = connection.execute(
        f"INSERT INTO daily_snapshots ({', '.join(columns)}) VALUES ({placeholders}) "
        f"ON CONFLICT (date) DO UPDATE SET {assignments} RETURNING {_SELECT}",
        [date, *(values[column] for column in WRITABLE)],
    ).fetchone()
    return _to_model(row)


def delete_snapshot(connection: Connection, date: str) -> bool:
    cursor = connection.execute("DELETE FROM daily_snapshots WHERE date = %s", (date,))
    return cursor.rowcount > 0
