from datetime import date as date_type
from typing import Annotated, Literal

from pydantic import AfterValidator, BaseModel, ConfigDict, StringConstraints

MEAL_CATEGORIES = ("Breakfast", "Snack 1", "Lunch", "Snack 2", "Dinner", "Snack 3")
WORKOUT_TYPES = (
    "Walking",
    "Elliptical",
    "Workout",
    "Pilates",
    "Burpees",
    "Quick Rep Pushup",
    "Quick Rep Light Squat",
)
NUTRITION_FIELDS = (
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

MealCategory = Literal["Breakfast", "Snack 1", "Lunch", "Snack 2", "Dinner", "Snack 3"]
WorkoutType = Literal[
    "Walking",
    "Elliptical",
    "Workout",
    "Pilates",
    "Burpees",
    "Quick Rep Pushup",
    "Quick Rep Light Squat",
]


def _is_real_date(value: str) -> str:
    date_type.fromisoformat(value)
    return value


DateStr = Annotated[
    str,
    StringConstraints(pattern=r"^\d{4}-\d{2}-\d{2}$"),
    AfterValidator(_is_real_date),
]
TimeStr = Annotated[str, StringConstraints(pattern=r"^([01]\d|2[0-3]):[0-5]\d$")]
NonEmptyStr = Annotated[str, StringConstraints(min_length=1)]


class ApiModel(BaseModel):
    model_config = ConfigDict(extra="forbid", frozen=True)


class FoodCreate(ApiModel):
    name: NonEmptyStr
    category: str | None = None
    serving_size: float | None = None
    default_servings: float | None = None
    measurement: str | None = None
    calories: float | None = None
    fat_calories: float | None = None
    protein: float | None = None
    total_fat: float | None = None
    sat_fat: float | None = None
    carbohydrates: float | None = None
    net_carbs: float | None = None
    fiber: float | None = None
    sugar: float | None = None
    cholesterol: float | None = None
    sodium: float | None = None
    potassium: float | None = None
    is_recipe: bool = False


class Food(ApiModel):
    id: int
    name: str
    category: str | None = None
    serving_size: float | None = None
    default_servings: float | None = None
    measurement: str | None = None
    calories: float | None = None
    fat_calories: float | None = None
    protein: float | None = None
    total_fat: float | None = None
    sat_fat: float | None = None
    carbohydrates: float | None = None
    net_carbs: float | None = None
    fiber: float | None = None
    sugar: float | None = None
    cholesterol: float | None = None
    sodium: float | None = None
    potassium: float | None = None
    is_recipe: bool = False


class FoodEntryCreate(ApiModel):
    date: DateStr
    food_name: NonEmptyStr
    serving_count: float
    meal_category: MealCategory
    calories: float | None = None
    fat_calories: float | None = None
    protein: float | None = None
    total_fat: float | None = None
    sat_fat: float | None = None
    carbohydrates: float | None = None
    net_carbs: float | None = None
    fiber: float | None = None
    sugar: float | None = None
    cholesterol: float | None = None
    sodium: float | None = None
    potassium: float | None = None


class FoodEntry(ApiModel):
    id: int
    date: DateStr
    food_name: str
    serving_count: float
    meal_category: MealCategory
    calories: float
    fat_calories: float
    protein: float
    total_fat: float
    sat_fat: float
    carbohydrates: float
    net_carbs: float
    fiber: float
    sugar: float
    cholesterol: float
    sodium: float
    potassium: float


class WorkoutEntryCreate(ApiModel):
    date: DateStr
    workout_type: WorkoutType
    value: NonEmptyStr
    time: TimeStr | None = None


class WorkoutEntry(ApiModel):
    id: int
    date: DateStr
    workout_type: WorkoutType
    value: str
    time: TimeStr | None = None


class DailySnapshotUpsert(ApiModel):
    weight_lbs: float | None = None
    calorie_goal: int | None = None
    protein_goal_g: float | None = None
    fat_goal_g: float | None = None
    carbs_goal_g: float | None = None
    fiber_goal_g: float | None = None


class DailySnapshot(ApiModel):
    date: DateStr
    weight_lbs: float | None = None
    calorie_goal: int | None = None
    protein_goal_g: float | None = None
    fat_goal_g: float | None = None
    carbs_goal_g: float | None = None
    fiber_goal_g: float | None = None


class RecipeIngredientSet(ApiModel):
    ingredient_food_list_id: int
    serving_count: float = 1.0


class RecipeIngredient(ApiModel):
    id: int
    recipe_food_list_id: int
    ingredient_food_list_id: int
    serving_count: float
    ingredient_name: str | None = None


class QuickPick(ApiModel):
    food_name: NonEmptyStr
    meal_category: MealCategory
