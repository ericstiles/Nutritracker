from fastapi import HTTPException, Request, status
from fastapi.responses import JSONResponse


class ConflictError(Exception):
    """Raised by repositories when a write violates a uniqueness or reference rule."""

    def __init__(self, detail: str) -> None:
        super().__init__(detail)
        self.detail = detail


class UnprocessableError(Exception):
    """Raised by repositories when a request is well-formed but semantically invalid."""

    def __init__(self, detail: str) -> None:
        super().__init__(detail)
        self.detail = detail


def not_found(resource: str) -> HTTPException:
    return HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail=f"{resource} not found")


def conflict_handler(_: Request, exc: ConflictError) -> JSONResponse:
    return JSONResponse(status_code=status.HTTP_409_CONFLICT, content={"detail": exc.detail})


def unprocessable_handler(_: Request, exc: UnprocessableError) -> JSONResponse:
    return JSONResponse(
        status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
        content={"detail": exc.detail},
    )
