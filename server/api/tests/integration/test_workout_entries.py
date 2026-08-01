WORKOUT = {"date": "2026-07-31", "workout_type": "Walking", "value": "2.5", "time": "07:30"}


def create_workout(client, **overrides):
    response = client.post("/api/v1/workout-entries", json={**WORKOUT, **overrides})
    assert response.status_code == 201, response.text
    return response.json()


def test_post_workout_returns_201(client):
    body = create_workout(client)

    assert isinstance(body["id"], int)
    assert {k: v for k, v in body.items() if k != "id"} == WORKOUT


def test_post_workout_without_time(client):
    body = create_workout(client, time=None)

    assert body["time"] is None


def test_post_workout_time_may_be_omitted(client):
    response = client.post(
        "/api/v1/workout-entries",
        json={"date": "2026-07-31", "workout_type": "Pilates", "value": "30"},
    )

    assert response.status_code == 201
    assert response.json()["time"] is None


def test_post_workout_bad_type_returns_422(client):
    response = client.post("/api/v1/workout-entries", json={**WORKOUT, "workout_type": "Swimming"})

    assert response.status_code == 422


def test_post_workout_bad_time_returns_422(client):
    response = client.post("/api/v1/workout-entries", json={**WORKOUT, "time": "7:30 AM"})

    assert response.status_code == 422


def test_post_workout_out_of_range_time_returns_422(client):
    response = client.post("/api/v1/workout-entries", json={**WORKOUT, "time": "25:00"})

    assert response.status_code == 422


def test_post_workout_bad_date_returns_422(client):
    response = client.post("/api/v1/workout-entries", json={**WORKOUT, "date": "31-07-2026"})

    assert response.status_code == 422


def test_all_workout_types_accepted(client):
    types = [
        "Walking",
        "Elliptical",
        "Workout",
        "Pilates",
        "Burpees",
        "Quick Rep Pushup",
        "Quick Rep Light Squat",
    ]

    for workout_type in types:
        assert create_workout(client, workout_type=workout_type)["workout_type"] == workout_type


def test_get_workouts_by_date(client):
    create_workout(client)
    create_workout(client, date="2026-08-01", workout_type="Burpees")

    response = client.get("/api/v1/workout-entries?date=2026-07-31")

    assert response.status_code == 200
    assert [entry["workout_type"] for entry in response.json()] == ["Walking"]


def test_get_workouts_without_date_returns_422(client):
    response = client.get("/api/v1/workout-entries")

    assert response.status_code == 422


def test_get_workout_by_id(client):
    created = create_workout(client)

    response = client.get(f"/api/v1/workout-entries/{created['id']}")

    assert response.status_code == 200
    assert response.json() == created


def test_get_unknown_workout_returns_404(client):
    response = client.get("/api/v1/workout-entries/9999")

    assert response.status_code == 404
    assert response.json() == {"detail": "workout entry not found"}


def test_put_workout_replaces_fields(client):
    created = create_workout(client)

    response = client.put(
        f"/api/v1/workout-entries/{created['id']}",
        json={"date": "2026-08-02", "workout_type": "Elliptical", "value": "45", "time": None},
    )

    assert response.status_code == 200
    body = response.json()
    assert body["id"] == created["id"]
    assert body["date"] == "2026-08-02"
    assert body["workout_type"] == "Elliptical"
    assert body["value"] == "45"
    assert body["time"] is None


def test_put_unknown_workout_returns_404(client):
    response = client.put("/api/v1/workout-entries/9999", json=WORKOUT)

    assert response.status_code == 404


def test_put_workout_bad_type_returns_422(client):
    created = create_workout(client)

    response = client.put(
        f"/api/v1/workout-entries/{created['id']}", json={**WORKOUT, "workout_type": "Swimming"}
    )

    assert response.status_code == 422


def test_delete_workout_returns_204(client):
    created = create_workout(client)

    response = client.delete(f"/api/v1/workout-entries/{created['id']}")

    assert response.status_code == 204
    assert client.get(f"/api/v1/workout-entries/{created['id']}").status_code == 404


def test_delete_unknown_workout_returns_404(client):
    response = client.delete("/api/v1/workout-entries/9999")

    assert response.status_code == 404


def test_trailing_slash_is_not_redirected(client):
    response = client.get("/api/v1/workout-entries/?date=2026-07-31")

    assert response.status_code == 404
