from typing import Annotated

from fastapi import APIRouter, Depends, Query, Response, status
from psycopg import Connection

from app.db import get_connection
from app.errors import not_found
from app.models import DateStr, FoodEntry, FoodEntryCreate
from app.repositories import food_entries as repo

router = APIRouter(prefix="/api/v1/food-entries", tags=["food-entries"])

Db = Annotated[Connection, Depends(get_connection)]


@router.get("", response_model=list[FoodEntry])
def list_entries(db: Db, date: Annotated[DateStr, Query()]) -> list[FoodEntry]:
    return repo.list_by_date(db, date)


@router.get("/{entry_id}", response_model=FoodEntry)
def get_entry(entry_id: int, db: Db) -> FoodEntry:
    entry = repo.get_entry(db, entry_id)
    if entry is None:
        raise not_found("food entry")
    return entry


@router.post("", response_model=FoodEntry, status_code=status.HTTP_201_CREATED)
def create_entry(data: FoodEntryCreate, db: Db) -> FoodEntry:
    return repo.insert_entry(db, data)


@router.put("/{entry_id}", response_model=FoodEntry)
def replace_entry(entry_id: int, data: FoodEntryCreate, db: Db) -> FoodEntry:
    entry = repo.replace_entry(db, entry_id, data)
    if entry is None:
        raise not_found("food entry")
    return entry


@router.delete("/{entry_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_entry(entry_id: int, db: Db) -> Response:
    if not repo.delete_entry(db, entry_id):
        raise not_found("food entry")
    return Response(status_code=status.HTTP_204_NO_CONTENT)
