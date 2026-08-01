import pytest
from pydantic import ValidationError

from app.models import (
    MEAL_CATEGORIES,
    NUTRITION_FIELDS,
    WORKOUT_TYPES,
    FoodEntryCreate,
    QuickPick,
    WorkoutEntryCreate,
)

ENTRY = {
    "date": "2026-07-31",
    "food_name": "Oatmeal",
    "serving_count": 1.0,
    "meal_category": "Breakfast",
}
WORKOUT = {"date": "2026-07-31", "workout_type": "Walking", "value": "2.5"}


def test_nutrition_field_names_and_order_match_the_contract():
    assert NUTRITION_FIELDS == (
        "calories",
        "fat_calories",
        "protein",
        "total_fat",
        "sat_fat",
        "carbohydrates",
        "net_carbs",
        "fiber",
        "sugar",
        "cholesterol",
        "sodium",
        "potassium",
    )


def test_meal_categories_match_the_database_check_set():
    assert MEAL_CATEGORIES == ("Breakfast", "Snack 1", "Lunch", "Snack 2", "Dinner", "Snack 3")
    for category in MEAL_CATEGORIES:
        assert QuickPick(food_name="x", meal_category=category).meal_category == category


def test_workout_types_match_the_database_check_set():
    assert WORKOUT_TYPES == (
        "Walking",
        "Elliptical",
        "Workout",
        "Pilates",
        "Burpees",
        "Quick Rep Pushup",
        "Quick Rep Light Squat",
    )
    for workout_type in WORKOUT_TYPES:
        assert WorkoutEntryCreate(**WORKOUT | {"workout_type": workout_type})


@pytest.mark.parametrize("value", ["2026-7-31", "31-07-2026", "2026/07/31", "", "2026-13-01"])
def test_invalid_dates_are_rejected(value):
    with pytest.raises(ValidationError):
        FoodEntryCreate(**ENTRY | {"date": value})


@pytest.mark.parametrize("value", ["24:00", "7:30", "07:60", "07:30:00", "0730"])
def test_invalid_times_are_rejected(value):
    with pytest.raises(ValidationError):
        WorkoutEntryCreate(**WORKOUT | {"time": value})


@pytest.mark.parametrize("value", ["00:00", "07:30", "23:59"])
def test_valid_times_are_accepted(value):
    assert WorkoutEntryCreate(**WORKOUT | {"time": value}).time == value


def test_unknown_fields_are_rejected():
    with pytest.raises(ValidationError):
        FoodEntryCreate(**ENTRY | {"kilojoules": 10})


def test_models_are_immutable():
    entry = FoodEntryCreate(**ENTRY)

    with pytest.raises(ValidationError):
        entry.serving_count = 2.0
