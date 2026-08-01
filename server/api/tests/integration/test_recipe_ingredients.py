def create_food(client, name, is_recipe=False):
    response = client.post("/api/v1/foods", json={"name": name, "is_recipe": is_recipe})
    assert response.status_code == 201, response.text
    return response.json()


def test_get_ingredients_empty_for_new_recipe(client):
    recipe = create_food(client, "Oat Bowl", is_recipe=True)

    response = client.get(f"/api/v1/foods/{recipe['id']}/ingredients")

    assert response.status_code == 200
    assert response.json() == []


def test_get_ingredients_unknown_food_returns_404(client):
    response = client.get("/api/v1/foods/9999/ingredients")

    assert response.status_code == 404
    assert response.json() == {"detail": "food not found"}


def test_put_ingredients_fills_ingredient_name(client):
    oatmeal = create_food(client, "Oatmeal")
    recipe = create_food(client, "Oat Bowl", is_recipe=True)

    response = client.put(
        f"/api/v1/foods/{recipe['id']}/ingredients",
        json=[{"ingredient_food_list_id": oatmeal["id"], "serving_count": 2.0}],
    )

    assert response.status_code == 200
    assert response.json() == [
        {
            "id": response.json()[0]["id"],
            "recipe_food_list_id": recipe["id"],
            "ingredient_food_list_id": oatmeal["id"],
            "serving_count": 2.0,
            "ingredient_name": "Oatmeal",
        }
    ]


def test_put_ingredients_defaults_serving_count_to_one(client):
    oatmeal = create_food(client, "Oatmeal")
    recipe = create_food(client, "Oat Bowl", is_recipe=True)

    response = client.put(
        f"/api/v1/foods/{recipe['id']}/ingredients",
        json=[{"ingredient_food_list_id": oatmeal["id"]}],
    )

    assert response.status_code == 200
    assert response.json()[0]["serving_count"] == 1.0


def test_put_ingredients_replaces_whole_list(client):
    oatmeal = create_food(client, "Oatmeal")
    milk = create_food(client, "Milk")
    recipe = create_food(client, "Oat Bowl", is_recipe=True)
    client.put(
        f"/api/v1/foods/{recipe['id']}/ingredients",
        json=[{"ingredient_food_list_id": oatmeal["id"], "serving_count": 2.0}],
    )

    response = client.put(
        f"/api/v1/foods/{recipe['id']}/ingredients",
        json=[{"ingredient_food_list_id": milk["id"], "serving_count": 0.5}],
    )

    assert response.status_code == 200
    assert [row["ingredient_name"] for row in response.json()] == ["Milk"]
    assert [row["ingredient_name"] for row in client.get(
        f"/api/v1/foods/{recipe['id']}/ingredients"
    ).json()] == ["Milk"]


def test_put_empty_list_clears_ingredients(client):
    oatmeal = create_food(client, "Oatmeal")
    recipe = create_food(client, "Oat Bowl", is_recipe=True)
    client.put(
        f"/api/v1/foods/{recipe['id']}/ingredients",
        json=[{"ingredient_food_list_id": oatmeal["id"]}],
    )

    response = client.put(f"/api/v1/foods/{recipe['id']}/ingredients", json=[])

    assert response.status_code == 200
    assert response.json() == []


def test_put_ingredients_unknown_food_returns_404(client):
    response = client.put(
        "/api/v1/foods/9999/ingredients", json=[{"ingredient_food_list_id": 1}]
    )

    assert response.status_code == 404


def test_put_ingredients_on_non_recipe_returns_422(client):
    oatmeal = create_food(client, "Oatmeal")
    plain = create_food(client, "Rice")

    response = client.put(
        f"/api/v1/foods/{plain['id']}/ingredients",
        json=[{"ingredient_food_list_id": oatmeal["id"]}],
    )

    assert response.status_code == 422
    assert response.json() == {"detail": "food is not a recipe"}


def test_put_ingredients_unknown_ingredient_returns_422(client):
    recipe = create_food(client, "Oat Bowl", is_recipe=True)

    response = client.put(
        f"/api/v1/foods/{recipe['id']}/ingredients",
        json=[{"ingredient_food_list_id": 9999}],
    )

    assert response.status_code == 422
    assert response.json() == {"detail": "ingredient food 9999 does not exist"}


def test_failed_put_leaves_previous_ingredients_intact(client):
    oatmeal = create_food(client, "Oatmeal")
    recipe = create_food(client, "Oat Bowl", is_recipe=True)
    client.put(
        f"/api/v1/foods/{recipe['id']}/ingredients",
        json=[{"ingredient_food_list_id": oatmeal["id"], "serving_count": 2.0}],
    )

    failed = client.put(
        f"/api/v1/foods/{recipe['id']}/ingredients",
        json=[{"ingredient_food_list_id": 9999}],
    )

    assert failed.status_code == 422
    remaining = client.get(f"/api/v1/foods/{recipe['id']}/ingredients").json()
    assert [row["ingredient_name"] for row in remaining] == ["Oatmeal"]


def test_deleting_recipe_cascades_ingredients(client):
    oatmeal = create_food(client, "Oatmeal")
    recipe = create_food(client, "Oat Bowl", is_recipe=True)
    client.put(
        f"/api/v1/foods/{recipe['id']}/ingredients",
        json=[{"ingredient_food_list_id": oatmeal["id"]}],
    )

    assert client.delete(f"/api/v1/foods/{recipe['id']}").status_code == 204
    assert client.get(f"/api/v1/foods/{oatmeal['id']}").status_code == 200


def test_put_duplicate_ingredient_ids_returns_422(client):
    oatmeal = create_food(client, "Oatmeal")
    recipe = create_food(client, "Oat Bowl", is_recipe=True)

    response = client.put(
        f"/api/v1/foods/{recipe['id']}/ingredients",
        json=[
            {"ingredient_food_list_id": oatmeal["id"], "serving_count": 1.0},
            {"ingredient_food_list_id": oatmeal["id"], "serving_count": 2.0},
        ],
    )

    assert response.status_code == 422
    assert response.json() == {"detail": "duplicate ingredient_food_list_id in list"}
