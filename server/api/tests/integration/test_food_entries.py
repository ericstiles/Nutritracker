from app.models import NUTRITION_FIELDS

ENTRY = {
    "date": "2026-07-31",
    "food_name": "Oatmeal",
    "serving_count": 1.5,
    "meal_category": "Breakfast",
}


def create_oatmeal(client):
    response = client.post(
        "/api/v1/foods",
        json={"name": "Oatmeal", "calories": 150.0, "protein": 5.0, "fiber": 4.0},
    )
    assert response.status_code == 201
    return response.json()


def create_entry(client, **overrides):
    response = client.post("/api/v1/food-entries", json={**ENTRY, **overrides})
    assert response.status_code == 201, response.text
    return response.json()


def test_post_entry_returns_201(client):
    body = create_entry(client)

    assert isinstance(body["id"], int)
    assert body["date"] == "2026-07-31"
    assert body["food_name"] == "Oatmeal"
    assert body["serving_count"] == 1.5
    assert body["meal_category"] == "Breakfast"


def test_post_entry_with_no_nutrition_copies_from_food_list(client):
    create_oatmeal(client)

    body = create_entry(client)

    assert body["calories"] == 150.0
    assert body["protein"] == 5.0
    assert body["fiber"] == 4.0
    assert body["sodium"] == 0.0


def test_post_entry_with_no_nutrition_and_no_matching_food_uses_zeros(client):
    body = create_entry(client, food_name="Unknown Food")

    assert all(body[field] == 0.0 for field in NUTRITION_FIELDS)


def test_post_entry_with_partial_nutrition_defaults_missing_to_zero(client):
    create_oatmeal(client)

    body = create_entry(client, calories=999.0)

    assert body["calories"] == 999.0
    assert body["protein"] == 0.0
    assert body["fiber"] == 0.0


def test_post_entry_nutrition_fields_never_null(client):
    body = create_entry(client)

    assert all(body[field] is not None for field in NUTRITION_FIELDS)


def test_post_entry_bad_meal_category_returns_422(client):
    response = client.post("/api/v1/food-entries", json={**ENTRY, "meal_category": "Brunch"})

    assert response.status_code == 422


def test_post_entry_bad_date_returns_422(client):
    response = client.post("/api/v1/food-entries", json={**ENTRY, "date": "07/31/2026"})

    assert response.status_code == 422


def test_post_entry_impossible_date_returns_422(client):
    response = client.post("/api/v1/food-entries", json={**ENTRY, "date": "2026-13-45"})

    assert response.status_code == 422


def test_post_entry_missing_required_field_returns_422(client):
    response = client.post("/api/v1/food-entries", json={"date": "2026-07-31"})

    assert response.status_code == 422


def test_get_entries_by_date(client):
    create_entry(client)
    create_entry(client, date="2026-08-01", food_name="Rice")

    response = client.get("/api/v1/food-entries?date=2026-07-31")

    assert response.status_code == 200
    assert [entry["food_name"] for entry in response.json()] == ["Oatmeal"]


def test_get_entries_without_date_returns_422(client):
    response = client.get("/api/v1/food-entries")

    assert response.status_code == 422


def test_get_entries_bad_date_returns_422(client):
    response = client.get("/api/v1/food-entries?date=nonsense")

    assert response.status_code == 422


def test_get_entry_by_id(client):
    created = create_entry(client)

    response = client.get(f"/api/v1/food-entries/{created['id']}")

    assert response.status_code == 200
    assert response.json() == created


def test_get_unknown_entry_returns_404(client):
    response = client.get("/api/v1/food-entries/9999")

    assert response.status_code == 404
    assert response.json() == {"detail": "food entry not found"}


def test_put_entry_replaces_fields(client):
    created = create_entry(client)

    response = client.put(
        f"/api/v1/food-entries/{created['id']}",
        json={**ENTRY, "serving_count": 3.0, "meal_category": "Dinner", "calories": 42.0},
    )

    assert response.status_code == 200
    body = response.json()
    assert body["id"] == created["id"]
    assert body["serving_count"] == 3.0
    assert body["meal_category"] == "Dinner"
    assert body["calories"] == 42.0
    assert body["protein"] == 0.0


def test_put_entry_applies_snapshot_rule(client):
    create_oatmeal(client)
    created = create_entry(client, food_name="Unknown Food")

    response = client.put(f"/api/v1/food-entries/{created['id']}", json=ENTRY)

    assert response.status_code == 200
    assert response.json()["calories"] == 150.0


def test_put_unknown_entry_returns_404(client):
    response = client.put("/api/v1/food-entries/9999", json=ENTRY)

    assert response.status_code == 404


def test_put_entry_bad_enum_returns_422(client):
    created = create_entry(client)

    response = client.put(
        f"/api/v1/food-entries/{created['id']}", json={**ENTRY, "meal_category": "Brunch"}
    )

    assert response.status_code == 422


def test_delete_entry_returns_204(client):
    created = create_entry(client)

    response = client.delete(f"/api/v1/food-entries/{created['id']}")

    assert response.status_code == 204
    assert client.get(f"/api/v1/food-entries/{created['id']}").status_code == 404


def test_delete_unknown_entry_returns_404(client):
    response = client.delete("/api/v1/food-entries/9999")

    assert response.status_code == 404


def test_trailing_slash_is_not_redirected(client):
    response = client.get("/api/v1/food-entries/?date=2026-07-31")

    assert response.status_code == 404
