from typing import Annotated

from fastapi import APIRouter, Depends, Query, Response, status
from psycopg import Connection

from app.db import get_connection
from app.errors import not_found
from app.models import DateStr, WorkoutEntry, WorkoutEntryCreate
from app.repositories import workout_entries as repo

router = APIRouter(prefix="/api/v1/workout-entries", tags=["workout-entries"])

Db = Annotated[Connection, Depends(get_connection)]


@router.get("", response_model=list[WorkoutEntry])
def list_entries(db: Db, date: Annotated[DateStr, Query()]) -> list[WorkoutEntry]:
    return repo.list_by_date(db, date)


@router.get("/{entry_id}", response_model=WorkoutEntry)
def get_entry(entry_id: int, db: Db) -> WorkoutEntry:
    entry = repo.get_entry(db, entry_id)
    if entry is None:
        raise not_found("workout entry")
    return entry


@router.post("", response_model=WorkoutEntry, status_code=status.HTTP_201_CREATED)
def create_entry(data: WorkoutEntryCreate, db: Db) -> WorkoutEntry:
    return repo.insert_entry(db, data)


@router.put("/{entry_id}", response_model=WorkoutEntry)
def replace_entry(entry_id: int, data: WorkoutEntryCreate, db: Db) -> WorkoutEntry:
    entry = repo.replace_entry(db, entry_id, data)
    if entry is None:
        raise not_found("workout entry")
    return entry


@router.delete("/{entry_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_entry(entry_id: int, db: Db) -> Response:
    if not repo.delete_entry(db, entry_id):
        raise not_found("workout entry")
    return Response(status_code=status.HTTP_204_NO_CONTENT)
