SNAPSHOT = {
    "weight_lbs": 185.2,
    "calorie_goal": 2000,
    "protein_goal_g": 150.0,
    "fat_goal_g": 70.0,
    "carbs_goal_g": 200.0,
    "fiber_goal_g": 30.0,
}


def put_snapshot(client, date="2026-07-31", **overrides):
    response = client.put(f"/api/v1/daily-snapshots/{date}", json={**SNAPSHOT, **overrides})
    assert response.status_code == 200, response.text
    return response.json()


def test_put_creates_snapshot(client):
    body = put_snapshot(client)

    assert body == {"date": "2026-07-31", **SNAPSHOT}


def test_put_replaces_existing_snapshot(client):
    put_snapshot(client)

    body = put_snapshot(client, weight_lbs=180.0)

    assert body["weight_lbs"] == 180.0
    assert body["calorie_goal"] == 2000


def test_put_with_partial_body_nulls_omitted_fields(client):
    put_snapshot(client)

    response = client.put("/api/v1/daily-snapshots/2026-07-31", json={"weight_lbs": 170.0})

    assert response.status_code == 200
    body = response.json()
    assert body["weight_lbs"] == 170.0
    assert body["calorie_goal"] is None


def test_put_with_empty_body_is_allowed(client):
    response = client.put("/api/v1/daily-snapshots/2026-07-31", json={})

    assert response.status_code == 200
    assert response.json() == {
        "date": "2026-07-31",
        "weight_lbs": None,
        "calorie_goal": None,
        "protein_goal_g": None,
        "fat_goal_g": None,
        "carbs_goal_g": None,
        "fiber_goal_g": None,
    }


def test_put_bad_date_returns_422(client):
    response = client.put("/api/v1/daily-snapshots/07-31-2026", json=SNAPSHOT)

    assert response.status_code == 422


def test_put_unknown_field_returns_422(client):
    response = client.put("/api/v1/daily-snapshots/2026-07-31", json={"weight_kg": 80})

    assert response.status_code == 422


def test_get_snapshot_by_date(client):
    created = put_snapshot(client)

    response = client.get("/api/v1/daily-snapshots/2026-07-31")

    assert response.status_code == 200
    assert response.json() == created


def test_get_unknown_snapshot_returns_404(client):
    response = client.get("/api/v1/daily-snapshots/2026-01-01")

    assert response.status_code == 404
    assert response.json() == {"detail": "daily snapshot not found"}


def test_get_range_is_ascending_and_inclusive(client):
    put_snapshot(client, date="2026-07-30")
    put_snapshot(client, date="2026-07-31")
    put_snapshot(client, date="2026-08-01")
    put_snapshot(client, date="2026-08-05")

    response = client.get("/api/v1/daily-snapshots?start=2026-07-30&end=2026-08-01")

    assert response.status_code == 200
    assert [row["date"] for row in response.json()] == ["2026-07-30", "2026-07-31", "2026-08-01"]


def test_get_range_without_params_returns_422(client):
    assert client.get("/api/v1/daily-snapshots").status_code == 422
    assert client.get("/api/v1/daily-snapshots?start=2026-07-30").status_code == 422
    assert client.get("/api/v1/daily-snapshots?end=2026-07-30").status_code == 422


def test_get_range_bad_date_returns_422(client):
    response = client.get("/api/v1/daily-snapshots?start=nope&end=2026-08-01")

    assert response.status_code == 422


def test_delete_snapshot_returns_204(client):
    put_snapshot(client)

    response = client.delete("/api/v1/daily-snapshots/2026-07-31")

    assert response.status_code == 204
    assert client.get("/api/v1/daily-snapshots/2026-07-31").status_code == 404


def test_delete_unknown_snapshot_returns_404(client):
    response = client.delete("/api/v1/daily-snapshots/2026-01-01")

    assert response.status_code == 404


def test_trailing_slash_is_not_redirected(client):
    response = client.get("/api/v1/daily-snapshots/?start=2026-07-30&end=2026-08-01")

    assert response.status_code == 404
