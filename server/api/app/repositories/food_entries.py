from collections.abc import Mapping

from psycopg import Connection

from app.models import NUTRITION_FIELDS, FoodEntry, FoodEntryCreate

WRITABLE = ("date", "food_name", "serving_count", "meal_category", *NUTRITION_FIELDS)
SELECTABLE = ("id", *WRITABLE)

_SELECT = ", ".join(SELECTABLE)


def resolve_nutrition(
    data: FoodEntryCreate, food_row: Mapping[str, object] | None
) -> dict[str, float]:
    """Contract §3 snapshot rule.

    All 12 fields omitted -> copy per-serving values from the matching food_list row
    (0 when there is no match or the column is null). Otherwise, provided values win and
    omitted ones become 0 -- food_list is not consulted at all.
    """
    provided = {field: getattr(data, field) for field in NUTRITION_FIELDS}
    if any(value is not None for value in provided.values()):
        return {field: float(value or 0) for field, value in provided.items()}
    if food_row is None:
        return {field: 0.0 for field in NUTRITION_FIELDS}
    return {field: float(food_row[field] or 0) for field in NUTRITION_FIELDS}


def _snapshot_for(connection: Connection, data: FoodEntryCreate) -> dict[str, float]:
    food_row = connection.execute(
        f"SELECT {', '.join(NUTRITION_FIELDS)} FROM food_list WHERE name = %s",
        (data.food_name,),
    ).fetchone()
    return resolve_nutrition(data, food_row)


def _to_model(row: Mapping[str, object]) -> FoodEntry:
    return FoodEntry(**{**row, "date": row["date"].isoformat()})


def list_by_date(connection: Connection, date: str) -> list[FoodEntry]:
    rows = connection.execute(
        f"SELECT {_SELECT} FROM food_entries WHERE date = %s ORDER BY id", (date,)
    ).fetchall()
    return [_to_model(row) for row in rows]


def get_entry(connection: Connection, entry_id: int) -> FoodEntry | None:
    row = connection.execute(
        f"SELECT {_SELECT} FROM food_entries WHERE id = %s", (entry_id,)
    ).fetchone()
    return _to_model(row) if row else None


def insert_entry(connection: Connection, data: FoodEntryCreate) -> FoodEntry:
    values = data.model_dump() | _snapshot_for(connection, data)
    placeholders = ", ".join(["%s"] * len(WRITABLE))
    row = connection.execute(
        f"INSERT INTO food_entries ({', '.join(WRITABLE)}) VALUES ({placeholders}) "
        f"RETURNING {_SELECT}",
        [values[column] for column in WRITABLE],
    ).fetchone()
    return _to_model(row)


def replace_entry(
    connection: Connection, entry_id: int, data: FoodEntryCreate
) -> FoodEntry | None:
    values = data.model_dump() | _snapshot_for(connection, data)
    assignments = ", ".join(f"{column} = %s" for column in WRITABLE)
    row = connection.execute(
        f"UPDATE food_entries SET {assignments} WHERE id = %s RETURNING {_SELECT}",
        [*(values[column] for column in WRITABLE), entry_id],
    ).fetchone()
    return _to_model(row) if row else None


def delete_entry(connection: Connection, entry_id: int) -> bool:
    cursor = connection.execute("DELETE FROM food_entries WHERE id = %s", (entry_id,))
    return cursor.rowcount > 0
