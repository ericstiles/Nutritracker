from psycopg import Connection
from psycopg.errors import ForeignKeyViolation, UniqueViolation

from app.errors import ConflictError
from app.models import NUTRITION_FIELDS, Food, FoodCreate

WRITABLE = (
    "name",
    "category",
    "serving_size",
    "default_servings",
    "measurement",
    *NUTRITION_FIELDS,
    "is_recipe",
)
SELECTABLE = ("id", *WRITABLE)

_SELECT = ", ".join(SELECTABLE)
_DUPLICATE_NAME = "food with this name already exists"


def list_foods(connection: Connection, is_recipe: bool | None = None) -> list[Food]:
    if is_recipe is None:
        rows = connection.execute(f"SELECT {_SELECT} FROM food_list ORDER BY name").fetchall()
    else:
        rows = connection.execute(
            f"SELECT {_SELECT} FROM food_list WHERE is_recipe = %s ORDER BY name",
            (is_recipe,),
        ).fetchall()
    return [Food(**row) for row in rows]


def get_food(connection: Connection, food_id: int) -> Food | None:
    row = connection.execute(
        f"SELECT {_SELECT} FROM food_list WHERE id = %s", (food_id,)
    ).fetchone()
    return Food(**row) if row else None


def insert_food(connection: Connection, data: FoodCreate) -> Food:
    values = data.model_dump()
    placeholders = ", ".join(["%s"] * len(WRITABLE))
    try:
        row = connection.execute(
            f"INSERT INTO food_list ({', '.join(WRITABLE)}) VALUES ({placeholders}) "
            f"RETURNING {_SELECT}",
            [values[column] for column in WRITABLE],
        ).fetchone()
    except UniqueViolation as exc:
        raise ConflictError(_DUPLICATE_NAME) from exc
    return Food(**row)


def replace_food(connection: Connection, food_id: int, data: FoodCreate) -> Food | None:
    values = data.model_dump()
    assignments = ", ".join(f"{column} = %s" for column in WRITABLE)
    try:
        row = connection.execute(
            f"UPDATE food_list SET {assignments} WHERE id = %s RETURNING {_SELECT}",
            [*(values[column] for column in WRITABLE), food_id],
        ).fetchone()
    except UniqueViolation as exc:
        raise ConflictError(_DUPLICATE_NAME) from exc
    return Food(**row) if row else None


def delete_food(connection: Connection, food_id: int) -> bool:
    try:
        cursor = connection.execute("DELETE FROM food_list WHERE id = %s", (food_id,))
    except ForeignKeyViolation as exc:
        raise ConflictError("food is referenced as a recipe ingredient") from exc
    return cursor.rowcount > 0
