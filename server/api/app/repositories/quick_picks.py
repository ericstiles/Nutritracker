from psycopg import Connection
from psycopg.errors import UniqueViolation

from app.errors import ConflictError
from app.models import QuickPick

_SELECT = "food_name, meal_category"


def list_quick_picks(connection: Connection, meal_category: str | None = None) -> list[QuickPick]:
    if meal_category is None:
        rows = connection.execute(
            f"SELECT {_SELECT} FROM meal_quick_picks ORDER BY food_name, meal_category"
        ).fetchall()
    else:
        rows = connection.execute(
            f"SELECT {_SELECT} FROM meal_quick_picks WHERE meal_category = %s "
            "ORDER BY food_name",
            (meal_category,),
        ).fetchall()
    return [QuickPick(**row) for row in rows]


def insert_quick_pick(connection: Connection, data: QuickPick) -> QuickPick:
    try:
        row = connection.execute(
            f"INSERT INTO meal_quick_picks (food_name, meal_category) VALUES (%s, %s) "
            f"RETURNING {_SELECT}",
            (data.food_name, data.meal_category),
        ).fetchone()
    except UniqueViolation as exc:
        raise ConflictError("quick pick already exists") from exc
    return QuickPick(**row)


def delete_quick_pick(connection: Connection, food_name: str, meal_category: str) -> bool:
    cursor = connection.execute(
        "DELETE FROM meal_quick_picks WHERE food_name = %s AND meal_category = %s",
        (food_name, meal_category),
    )
    return cursor.rowcount > 0
