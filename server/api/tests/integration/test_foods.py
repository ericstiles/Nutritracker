OATMEAL = {
    "name": "Oatmeal",
    "category": "Grains",
    "serving_size": 0.5,
    "default_servings": 1.0,
    "measurement": "cup",
    "calories": 150.0,
    "fat_calories": 25.0,
    "protein": 5.0,
    "total_fat": 3.0,
    "sat_fat": 0.5,
    "carbohydrates": 27.0,
    "net_carbs": 23.0,
    "fiber": 4.0,
    "sugar": 1.0,
    "cholesterol": 0.0,
    "sodium": 0.0,
    "potassium": 150.0,
    "is_recipe": False,
}


def create_food(client, **overrides):
    payload = {**OATMEAL, **overrides}
    response = client.post("/api/v1/foods", json=payload)
    assert response.status_code == 201, response.text
    return response.json()


def test_post_food_returns_201_with_full_body(client):
    response = client.post("/api/v1/foods", json=OATMEAL)

    assert response.status_code == 201
    body = response.json()
    assert isinstance(body["id"], int)
    assert {k: v for k, v in body.items() if k != "id"} == OATMEAL


def test_post_food_only_name_required(client):
    response = client.post("/api/v1/foods", json={"name": "Water"})

    assert response.status_code == 201
    body = response.json()
    assert body["name"] == "Water"
    assert body["calories"] is None
    assert body["is_recipe"] is False


def test_post_duplicate_name_returns_409(client):
    create_food(client)

    response = client.post("/api/v1/foods", json={"name": "Oatmeal"})

    assert response.status_code == 409
    assert response.json() == {"detail": "food with this name already exists"}


def test_post_food_without_name_returns_422(client):
    response = client.post("/api/v1/foods", json={"category": "Grains"})

    assert response.status_code == 422


def test_get_foods_returns_list(client):
    create_food(client)
    create_food(client, name="Chicken", is_recipe=True)

    response = client.get("/api/v1/foods")

    assert response.status_code == 200
    assert [food["name"] for food in response.json()] == ["Chicken", "Oatmeal"]


def test_get_foods_filtered_by_is_recipe(client):
    create_food(client)
    create_food(client, name="Stew", is_recipe=True)

    recipes = client.get("/api/v1/foods?is_recipe=true").json()
    plain = client.get("/api/v1/foods?is_recipe=false").json()

    assert [food["name"] for food in recipes] == ["Stew"]
    assert [food["name"] for food in plain] == ["Oatmeal"]


def test_get_food_by_id(client):
    created = create_food(client)

    response = client.get(f"/api/v1/foods/{created['id']}")

    assert response.status_code == 200
    assert response.json() == created


def test_get_unknown_food_returns_404(client):
    response = client.get("/api/v1/foods/9999")

    assert response.status_code == 404
    assert response.json() == {"detail": "food not found"}


def test_put_food_replaces_all_fields(client):
    created = create_food(client)

    response = client.put(
        f"/api/v1/foods/{created['id']}",
        json={"name": "Steel Cut Oats", "calories": 180.0},
    )

    assert response.status_code == 200
    body = response.json()
    assert body["id"] == created["id"]
    assert body["name"] == "Steel Cut Oats"
    assert body["calories"] == 180.0
    assert body["category"] is None
    assert body["protein"] is None


def test_put_unknown_food_returns_404(client):
    response = client.put("/api/v1/foods/9999", json={"name": "Ghost"})

    assert response.status_code == 404
    assert response.json() == {"detail": "food not found"}


def test_put_food_to_duplicate_name_returns_409(client):
    create_food(client)
    other = create_food(client, name="Rice")

    response = client.put(f"/api/v1/foods/{other['id']}", json={"name": "Oatmeal"})

    assert response.status_code == 409


def test_put_food_invalid_body_returns_422(client):
    created = create_food(client)

    response = client.put(f"/api/v1/foods/{created['id']}", json={"calories": 10})

    assert response.status_code == 422


def test_delete_food_returns_204(client):
    created = create_food(client)

    response = client.delete(f"/api/v1/foods/{created['id']}")

    assert response.status_code == 204
    assert client.get(f"/api/v1/foods/{created['id']}").status_code == 404


def test_delete_unknown_food_returns_404(client):
    response = client.delete("/api/v1/foods/9999")

    assert response.status_code == 404
    assert response.json() == {"detail": "food not found"}


def test_delete_food_used_as_ingredient_returns_409(client):
    ingredient = create_food(client)
    recipe = create_food(client, name="Oat Bowl", is_recipe=True)
    client.put(
        f"/api/v1/foods/{recipe['id']}/ingredients",
        json=[{"ingredient_food_list_id": ingredient["id"], "serving_count": 2.0}],
    )

    response = client.delete(f"/api/v1/foods/{ingredient['id']}")

    assert response.status_code == 409
    assert response.json() == {"detail": "food is referenced as a recipe ingredient"}


def test_trailing_slash_is_not_redirected(client):
    response = client.get("/api/v1/foods/")

    assert response.status_code == 404
