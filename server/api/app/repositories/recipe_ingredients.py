from collections.abc import Sequence

from psycopg import Connection

from app.errors import UnprocessableError
from app.models import RecipeIngredient, RecipeIngredientSet

_SELECT = "id, recipe_food_list_id, ingredient_food_list_id, serving_count, ingredient_name"


def list_for_recipe(connection: Connection, recipe_id: int) -> list[RecipeIngredient]:
    rows = connection.execute(
        f"SELECT {_SELECT} FROM recipe_ingredients WHERE recipe_food_list_id = %s ORDER BY id",
        (recipe_id,),
    ).fetchall()
    return [RecipeIngredient(**row) for row in rows]


def replace_for_recipe(
    connection: Connection,
    recipe_id: int,
    items: Sequence[RecipeIngredientSet],
) -> list[RecipeIngredient]:
    ingredient_ids = [item.ingredient_food_list_id for item in items]
    if len(set(ingredient_ids)) != len(ingredient_ids):
        raise UnprocessableError("duplicate ingredient_food_list_id in list")

    with connection.transaction():
        connection.execute(
            "DELETE FROM recipe_ingredients WHERE recipe_food_list_id = %s", (recipe_id,)
        )
        for item in items:
            name_row = connection.execute(
                "SELECT name FROM food_list WHERE id = %s", (item.ingredient_food_list_id,)
            ).fetchone()
            if name_row is None:
                raise UnprocessableError(
                    f"ingredient food {item.ingredient_food_list_id} does not exist"
                )
            connection.execute(
                "INSERT INTO recipe_ingredients "
                "(recipe_food_list_id, ingredient_food_list_id, serving_count, ingredient_name) "
                "VALUES (%s, %s, %s, %s)",
                (
                    recipe_id,
                    item.ingredient_food_list_id,
                    item.serving_count,
                    name_row["name"],
                ),
            )
    return list_for_recipe(connection, recipe_id)
