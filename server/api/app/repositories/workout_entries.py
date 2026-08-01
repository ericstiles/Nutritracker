from collections.abc import Mapping

from psycopg import Connection

from app.models import WorkoutEntry, WorkoutEntryCreate

WRITABLE = ("date", "workout_type", "value", "time")
SELECTABLE = ("id", *WRITABLE)

_SELECT = ", ".join(SELECTABLE)


def _to_model(row: Mapping[str, object]) -> WorkoutEntry:
    return WorkoutEntry(**{**row, "date": row["date"].isoformat()})


def list_by_date(connection: Connection, date: str) -> list[WorkoutEntry]:
    rows = connection.execute(
        f"SELECT {_SELECT} FROM workout_entries WHERE date = %s ORDER BY id", (date,)
    ).fetchall()
    return [_to_model(row) for row in rows]


def get_entry(connection: Connection, entry_id: int) -> WorkoutEntry | None:
    row = connection.execute(
        f"SELECT {_SELECT} FROM workout_entries WHERE id = %s", (entry_id,)
    ).fetchone()
    return _to_model(row) if row else None


def insert_entry(connection: Connection, data: WorkoutEntryCreate) -> WorkoutEntry:
    values = data.model_dump()
    placeholders = ", ".join(["%s"] * len(WRITABLE))
    row = connection.execute(
        f"INSERT INTO workout_entries ({', '.join(WRITABLE)}) VALUES ({placeholders}) "
        f"RETURNING {_SELECT}",
        [values[column] for column in WRITABLE],
    ).fetchone()
    return _to_model(row)


def replace_entry(
    connection: Connection, entry_id: int, data: WorkoutEntryCreate
) -> WorkoutEntry | None:
    values = data.model_dump()
    assignments = ", ".join(f"{column} = %s" for column in WRITABLE)
    row = connection.execute(
        f"UPDATE workout_entries SET {assignments} WHERE id = %s RETURNING {_SELECT}",
        [*(values[column] for column in WRITABLE), entry_id],
    ).fetchone()
    return _to_model(row) if row else None


def delete_entry(connection: Connection, entry_id: int) -> bool:
    cursor = connection.execute("DELETE FROM workout_entries WHERE id = %s", (entry_id,))
    return cursor.rowcount > 0
