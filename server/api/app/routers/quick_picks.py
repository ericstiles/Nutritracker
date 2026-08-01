from typing import Annotated

from fastapi import APIRouter, Depends, Query, Response, status
from psycopg import Connection

from app.db import get_connection
from app.errors import not_found
from app.models import MealCategory, QuickPick
from app.repositories import quick_picks as repo

router = APIRouter(prefix="/api/v1/quick-picks", tags=["quick-picks"])

Db = Annotated[Connection, Depends(get_connection)]


@router.get("", response_model=list[QuickPick])
def list_quick_picks(
    db: Db, meal_category: Annotated[MealCategory | None, Query()] = None
) -> list[QuickPick]:
    return repo.list_quick_picks(db, meal_category)


@router.post("", response_model=QuickPick, status_code=status.HTTP_201_CREATED)
def create_quick_pick(data: QuickPick, db: Db) -> QuickPick:
    return repo.insert_quick_pick(db, data)


@router.delete("", status_code=status.HTTP_204_NO_CONTENT)
def delete_quick_pick(
    db: Db,
    food_name: Annotated[str, Query(min_length=1)],
    meal_category: Annotated[MealCategory, Query()],
) -> Response:
    if not repo.delete_quick_pick(db, food_name, meal_category):
        raise not_found("quick pick")
    return Response(status_code=status.HTTP_204_NO_CONTENT)
