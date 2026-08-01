from fastapi.testclient import TestClient

from app.main import create_app

UNREACHABLE = "postgresql://nutritrack:nutritrack@localhost:59999/nutritrack"


def test_health_reports_degraded_when_database_is_down():
    with TestClient(create_app(database_url=UNREACHABLE)) as client:
        response = client.get("/health")

    assert response.status_code == 503
    assert response.json() == {"status": "degraded", "database": "down"}
