from typing import Annotated

from fastapi import APIRouter, Depends, Path, Query, Response, status
from psycopg import Connection

from app.db import get_connection
from app.errors import not_found
from app.models import DailySnapshot, DailySnapshotUpsert, DateStr
from app.repositories import daily_snapshots as repo

router = APIRouter(prefix="/api/v1/daily-snapshots", tags=["daily-snapshots"])

Db = Annotated[Connection, Depends(get_connection)]
DatePath = Annotated[DateStr, Path()]


@router.get("", response_model=list[DailySnapshot])
def list_snapshots(
    db: Db,
    start: Annotated[DateStr, Query()],
    end: Annotated[DateStr, Query()],
) -> list[DailySnapshot]:
    return repo.list_range(db, start, end)


@router.get("/{date}", response_model=DailySnapshot)
def get_snapshot(date: DatePath, db: Db) -> DailySnapshot:
    snapshot = repo.get_snapshot(db, date)
    if snapshot is None:
        raise not_found("daily snapshot")
    return snapshot


@router.put("/{date}", response_model=DailySnapshot)
def upsert_snapshot(date: DatePath, data: DailySnapshotUpsert, db: Db) -> DailySnapshot:
    return repo.upsert_snapshot(db, date, data)


@router.delete("/{date}", status_code=status.HTTP_204_NO_CONTENT)
def delete_snapshot(date: DatePath, db: Db) -> Response:
    if not repo.delete_snapshot(db, date):
        raise not_found("daily snapshot")
    return Response(status_code=status.HTTP_204_NO_CONTENT)
