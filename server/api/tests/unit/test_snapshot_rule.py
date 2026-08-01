from app.models import NUTRITION_FIELDS, FoodEntryCreate
from app.repositories.food_entries import resolve_nutrition

BASE = {
    "date": "2026-07-31",
    "food_name": "Oatmeal",
    "serving_count": 1.0,
    "meal_category": "Breakfast",
}
FOOD_ROW = {field: 10.0 for field in NUTRITION_FIELDS} | {"calories": 150.0, "protein": None}


def test_all_omitted_copies_from_food_list():
    resolved = resolve_nutrition(FoodEntryCreate(**BASE), FOOD_ROW)

    assert resolved["calories"] == 150.0
    assert resolved["fiber"] == 10.0
    assert resolved["protein"] == 0.0, "null columns in food_list become 0"


def test_all_omitted_without_matching_food_uses_zeros():
    resolved = resolve_nutrition(FoodEntryCreate(**BASE), None)

    assert resolved == {field: 0.0 for field in NUTRITION_FIELDS}


def test_all_provided_uses_request_values():
    provided = {field: 3.0 for field in NUTRITION_FIELDS}

    resolved = resolve_nutrition(FoodEntryCreate(**BASE, **provided), FOOD_ROW)

    assert resolved == provided


def test_partially_provided_defaults_missing_to_zero():
    resolved = resolve_nutrition(FoodEntryCreate(**BASE, calories=99.0), FOOD_ROW)

    assert resolved["calories"] == 99.0
    assert resolved["fiber"] == 0.0, "food_list is not consulted once any field is provided"
    assert set(resolved) == set(NUTRITION_FIELDS)
