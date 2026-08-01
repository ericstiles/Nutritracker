from typing import Annotated

from fastapi import APIRouter, Depends, Response, status
from psycopg import Connection

from app.db import get_connection
from app.errors import UnprocessableError, not_found
from app.models import Food, FoodCreate, RecipeIngredient, RecipeIngredientSet
from app.repositories import foods as repo
from app.repositories import recipe_ingredients as ingredients_repo

router = APIRouter(prefix="/api/v1/foods", tags=["foods"])

Db = Annotated[Connection, Depends(get_connection)]


@router.get("", response_model=list[Food])
def list_foods(db: Db, is_recipe: bool | None = None) -> list[Food]:
    return repo.list_foods(db, is_recipe)


@router.get("/{food_id}", response_model=Food)
def get_food(food_id: int, db: Db) -> Food:
    food = repo.get_food(db, food_id)
    if food is None:
        raise not_found("food")
    return food


@router.post("", response_model=Food, status_code=status.HTTP_201_CREATED)
def create_food(data: FoodCreate, db: Db) -> Food:
    return repo.insert_food(db, data)


@router.put("/{food_id}", response_model=Food)
def replace_food(food_id: int, data: FoodCreate, db: Db) -> Food:
    food = repo.replace_food(db, food_id, data)
    if food is None:
        raise not_found("food")
    return food


@router.delete("/{food_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_food(food_id: int, db: Db) -> Response:
    if not repo.delete_food(db, food_id):
        raise not_found("food")
    return Response(status_code=status.HTTP_204_NO_CONTENT)


@router.get("/{food_id}/ingredients", response_model=list[RecipeIngredient])
def list_ingredients(food_id: int, db: Db) -> list[RecipeIngredient]:
    if repo.get_food(db, food_id) is None:
        raise not_found("food")
    return ingredients_repo.list_for_recipe(db, food_id)


@router.put("/{food_id}/ingredients", response_model=list[RecipeIngredient])
def replace_ingredients(
    food_id: int, items: list[RecipeIngredientSet], db: Db
) -> list[RecipeIngredient]:
    food = repo.get_food(db, food_id)
    if food is None:
        raise not_found("food")
    if not food.is_recipe:
        raise UnprocessableError("food is not a recipe")
    return ingredients_repo.replace_for_recipe(db, food_id, items)
