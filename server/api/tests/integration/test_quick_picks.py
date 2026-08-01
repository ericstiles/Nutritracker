PICK = {"food_name": "Oatmeal", "meal_category": "Breakfast"}


def create_pick(client, **overrides):
    response = client.post("/api/v1/quick-picks", json={**PICK, **overrides})
    assert response.status_code == 201, response.text
    return response.json()


def test_post_quick_pick_returns_201(client):
    body = create_pick(client)

    assert body == PICK


def test_post_duplicate_quick_pick_returns_409(client):
    create_pick(client)

    response = client.post("/api/v1/quick-picks", json=PICK)

    assert response.status_code == 409
    assert response.json() == {"detail": "quick pick already exists"}


def test_post_quick_pick_bad_category_returns_422(client):
    response = client.post("/api/v1/quick-picks", json={**PICK, "meal_category": "Brunch"})

    assert response.status_code == 422


def test_post_quick_pick_missing_field_returns_422(client):
    response = client.post("/api/v1/quick-picks", json={"food_name": "Oatmeal"})

    assert response.status_code == 422


def test_get_quick_picks(client):
    create_pick(client)
    create_pick(client, food_name="Salad", meal_category="Lunch")

    response = client.get("/api/v1/quick-picks")

    assert response.status_code == 200
    assert response.json() == [
        {"food_name": "Oatmeal", "meal_category": "Breakfast"},
        {"food_name": "Salad", "meal_category": "Lunch"},
    ]


def test_get_quick_picks_filtered_by_category(client):
    create_pick(client)
    create_pick(client, food_name="Salad", meal_category="Lunch")

    response = client.get("/api/v1/quick-picks?meal_category=Lunch")

    assert response.status_code == 200
    assert response.json() == [{"food_name": "Salad", "meal_category": "Lunch"}]


def test_get_quick_picks_bad_category_filter_returns_422(client):
    response = client.get("/api/v1/quick-picks?meal_category=Brunch")

    assert response.status_code == 422


def test_delete_quick_pick_returns_204(client):
    create_pick(client)

    response = client.delete("/api/v1/quick-picks?food_name=Oatmeal&meal_category=Breakfast")

    assert response.status_code == 204
    assert client.get("/api/v1/quick-picks").json() == []


def test_delete_unknown_quick_pick_returns_404(client):
    response = client.delete("/api/v1/quick-picks?food_name=Ghost&meal_category=Dinner")

    assert response.status_code == 404
    assert response.json() == {"detail": "quick pick not found"}


def test_delete_quick_pick_requires_both_params(client):
    assert client.delete("/api/v1/quick-picks?food_name=Oatmeal").status_code == 422
    assert client.delete("/api/v1/quick-picks?meal_category=Breakfast").status_code == 422


def test_trailing_slash_is_not_redirected(client):
    response = client.get("/api/v1/quick-picks/")

    assert response.status_code == 404
